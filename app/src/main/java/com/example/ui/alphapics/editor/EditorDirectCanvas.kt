package com.example.ui.alphapics.editor

import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.editor.*
import kotlin.math.abs
import kotlin.math.min

internal fun photoRect(size: Size, aspect: Float, viewport: EditorViewportState = EditorViewportState()): RectF {
    val w = min(size.width, size.height * aspect) * viewport.scale
    val h = w / aspect
    return RectF((size.width-w)/2f + viewport.offsetX, (size.height-h)/2f + viewport.offsetY,
        (size.width+w)/2f + viewport.offsetX, (size.height+h)/2f + viewport.offsetY)
}

private fun objectBounds(selection: EditorObjectSelection, overlays: OverlayAdjustments, w: Float, h: Float): RectF? =
    when (selection.kind) {
        EditorObjectKind.WATERMARK -> if (overlays.watermark.isNeutral) null else EditorOverlayEngine.watermarkBounds(overlays.watermark,w,h)
        EditorObjectKind.TEXT -> overlays.texts.getOrNull(selection.index)?.let { EditorOverlayEngine.textBounds(it, w, h) }
        EditorObjectKind.SHAPE -> overlays.shapes.getOrNull(selection.index)?.let {
            RectF((it.x-it.width/2)*w,(it.y-it.height/2)*h,(it.x+it.width/2)*w,(it.y+it.height/2)*h)
        }
        EditorObjectKind.STICKER -> overlays.stickers.getOrNull(selection.index)?.let {
            val r=it.scale/200f*min(w,h); RectF(it.x*w-r,it.y*h-r,it.x*w+r,it.y*h+r)
        }
    }

private fun objectHit(overlays: OverlayAdjustments, point: Offset, w: Float, h: Float, padding: Float): EditorObjectSelection? {
    fun hits(selection: EditorObjectSelection, x: Float, y: Float, angle: Float): Boolean {
        val bounds = objectBounds(selection, overlays, w,h) ?: return false
        val unrotated = EditorObjectInteraction.unrotate(point.x,point.y,x*w,y*h,angle)
        bounds.inset(-padding,-padding)
        return bounds.contains(unrotated.first,unrotated.second)
    }
    if (!overlays.watermark.isNeutral) {
        val selection = EditorObjectSelection(EditorObjectKind.WATERMARK, 0)
        val b = EditorOverlayEngine.watermarkBounds(overlays.watermark,w,h)
        if (hits(selection,b.centerX()/w,b.centerY()/h,overlays.watermark.rotation)) return selection
    }
    overlays.texts.indices.reversed().forEach { i -> val t=overlays.texts[i]; val s=EditorObjectSelection(EditorObjectKind.TEXT,i)
        if(hits(s,t.x,t.y,t.rotation)) return s }
    overlays.stickers.indices.reversed().forEach { i -> val t=overlays.stickers[i]; val s=EditorObjectSelection(EditorObjectKind.STICKER,i)
        if(hits(s,t.x,t.y,t.rotation)) return s }
    overlays.shapes.indices.reversed().forEach { i -> val t=overlays.shapes[i]; val s=EditorObjectSelection(EditorObjectKind.SHAPE,i)
        if(hits(s,t.x,t.y,t.rotation)) return s }
    return null
}

/** One pointer owner for the photo: bitmap publication is deliberately not a pointer-input key. */
@Composable
internal fun directEditorGestures(
    sourceKey: Any?, aspect: Float?, viewport: EditorViewportState,
    crop: TransformAdjustments, overlays: OverlayAdjustments,
    cropEnabled: Boolean, objectsEnabled: Boolean, retouchEnabled: Boolean,
    drawingEnabled: Boolean, selectiveEnabled: Boolean,
    retouch: RetouchAdjustments, selective: SelectiveAdjustments,
    onViewport: (EditorViewportState)->Unit, onCrop: (TransformAdjustments)->Unit,
    onObjects: (OverlayAdjustments)->Unit, onSelection: (EditorObjectSelection?)->Unit,
    onRetouchPreview: (RetouchStroke?)->Unit, onDrawPreview: (DrawOverlayStroke?)->Unit,
    onSelectivePreview: (SelectiveMaskStroke?)->Unit,
    onRetouch: (RetouchStroke)->Unit, onDraw: (DrawOverlayStroke)->Unit,
    onSelective: (SelectiveMaskStroke)->Unit, onStart: ()->Unit, onFinish: ()->Unit
): Modifier {
    val latestViewport by rememberUpdatedState(viewport)
    val latestCrop by rememberUpdatedState(crop)
    val latestObjects by rememberUpdatedState(overlays)
    val latestRetouch by rememberUpdatedState(retouch)
    val latestSelective by rememberUpdatedState(selective)
    val latestAspect by rememberUpdatedState(aspect)
    val callbacks by rememberUpdatedState(object {
        fun viewport(v: EditorViewportState)=onViewport(v)
        fun crop(v: TransformAdjustments)=onCrop(v)
        fun objects(v: OverlayAdjustments)=onObjects(v)
        fun select(v: EditorObjectSelection?)=onSelection(v)
        fun retouchPreview(v: RetouchStroke?)=onRetouchPreview(v)
        fun drawPreview(v: DrawOverlayStroke?)=onDrawPreview(v)
        fun selectivePreview(v: SelectiveMaskStroke?)=onSelectivePreview(v)
        fun retouch(v: RetouchStroke)=onRetouch(v)
        fun draw(v: DrawOverlayStroke)=onDraw(v)
        fun selective(v: SelectiveMaskStroke)=onSelective(v)
        fun start()=onStart()
        fun finish()=onFinish()
    })
    return Modifier.pointerInput(sourceKey, cropEnabled, objectsEnabled, retouchEnabled, drawingEnabled, selectiveEnabled) {
        var lastTapTime=0L
        var lastTap=Offset.Zero
        awaitEachGesture {
            val down=awaitFirstDown()
            val ratio=latestAspect ?: return@awaitEachGesture
            val canvasSize=Size(size.width.toFloat(),size.height.toFloat())
            var gestureViewport = latestViewport
            var gestureObjects = latestObjects
            var gestureCrop = latestCrop
            val rect=photoRect(canvasSize,ratio,gestureViewport)
            fun point(p:Offset)=RetouchPoint(((p.x-rect.left)/rect.width()).coerceIn(0f,1f),
                ((p.y-rect.top)/rect.height()).coerceIn(0f,1f))
            val cropStart=EditorCropInteraction.visibleRect(latestCrop,ratio)
            val startPoint=point(down.position)
            val handle=if(cropEnabled) EditorCropInteraction.hit(cropStart,startPoint.x,startPoint.y,
                24.dp.toPx()/rect.width(),24.dp.toPx()/rect.height()) else CropHandle.NONE
            val selected=if(objectsEnabled) objectHit(latestObjects,down.position-Offset(rect.left,rect.top),
                rect.width(),rect.height(),16.dp.toPx()) else null
            if (selected?.kind == EditorObjectKind.WATERMARK) {
                val b = EditorOverlayEngine.watermarkBounds(gestureObjects.watermark,rect.width(),rect.height())
                gestureObjects = gestureObjects.copy(watermark = gestureObjects.watermark.copy(
                    centerX = b.centerX()/rect.width(), centerY = b.centerY()/rect.height()))
            }
            if(objectsEnabled) callbacks.select(selected)
            val brush=(retouchEnabled || drawingEnabled || selectiveEnabled) && rect.contains(down.position.x,down.position.y)
            val points=ArrayList<RetouchPoint>(128)
            val brushSettings=latestRetouch
            val maskSettings=latestSelective
            val drawSettings=latestObjects
            fun retouchStroke()=RetouchStroke(brushSettings.activeMode,points.toList(),brushSettings.brushSize,
                brushSettings.brushFeather,brushSettings.brushStrength,brushSettings.cloneSourceOffsetX,brushSettings.cloneSourceOffsetY)
            fun drawStroke()=DrawOverlayStroke(points.toList(),drawSettings.drawColorArgb,drawSettings.drawOpacity,
                drawSettings.drawSize,drawSettings.drawEraser)
            fun maskStroke()=SelectiveMaskStroke(points.toList(),maskSettings.brushSize,maskSettings.brushFeather,maskSettings.brushErase)
            fun preview() {
                if(retouchEnabled) callbacks.retouchPreview(retouchStroke())
                if(drawingEnabled) callbacks.drawPreview(drawStroke())
                if(selectiveEnabled) callbacks.selectivePreview(maskStroke())
            }
            var changed=false
            var multi=false
            var started=false
            var cancelled = false
            fun begin() { if(!started){callbacks.start();started=true} }
            fun moveCropPhoto(pan: Offset, zoom: Float, focus: Offset) {
                begin()
                val fitted = photoRect(canvasSize, ratio)
                val moved = EditorCropInteraction.moveImage(gestureViewport,
                    EditorCropInteraction.visibleRect(gestureCrop, ratio), zoom, pan.x, pan.y,
                    focus.x, focus.y, canvasSize.width, canvasSize.height, fitted.width(), fitted.height())
                gestureViewport = moved.first
                gestureCrop = gestureCrop.copy(cropRect = moved.second)
                callbacks.viewport(gestureViewport)
                callbacks.crop(gestureCrop)
            }
            try {
            if(brush){begin();points.add(startPoint);preview()}
            do {
                val event=awaitPointerEvent()
                val eventStarted = System.nanoTime()
                EditorPerformanceTelemetry.input()
                val pressed=event.changes.count { it.pressed }
                // Compose represents Android ACTION_CANCEL as consumed releases.
                if (pressed == 0 && event.changes.any { it.isConsumed }) cancelled = true
                if(pressed>=2) {
                    multi=true
                    points.clear();callbacks.retouchPreview(null);callbacks.drawPreview(null);callbacks.selectivePreview(null)
                    val pan=event.calculatePan(); val zoom=event.calculateZoom(); val center=event.calculateCentroid(useCurrent=false)
                    val rotation=event.calculateRotation()
                    if(selected!=null){
                        begin();gestureObjects = EditorObjectInteraction.transform(gestureObjects,selected,
                            pan.x/rect.width(),pan.y/rect.height(),zoom,rotation)
                        callbacks.objects(gestureObjects)
                    } else if(cropEnabled) {
                        moveCropPhoto(pan, zoom, center)
                    } else {
                        val fitted=photoRect(canvasSize,ratio)
                        gestureViewport = gestureViewport.transformBy(zoom,pan.x,pan.y,canvasSize.width,canvasSize.height,
                            fitted.width(),fitted.height(),center.x,center.y)
                        callbacks.viewport(gestureViewport)
                    }
                    changed=true
                    event.changes.forEach{it.consume()}
                } else if(pressed==1 && !multi) {
                    val change=event.changes.first{it.pressed}
                    val delta=change.position-change.previousPosition
                    if(delta.getDistance()>0f) {
                        when {
                            selected!=null -> {
                                begin();gestureObjects = EditorObjectInteraction.transform(gestureObjects,selected,
                                    delta.x/rect.width(),delta.y/rect.height(),1f,0f)
                                callbacks.objects(gestureObjects)
                            }
                            cropEnabled && handle==CropHandle.MOVE -> moveCropPhoto(delta, 1f, change.position)
                            cropEnabled && handle!=CropHandle.NONE -> {
                                begin();val p=point(change.position)
                                callbacks.crop(latestCrop.copy(cropRect=EditorCropInteraction.drag(cropStart,handle,
                                    p.x-startPoint.x,p.y-startPoint.y,latestCrop.targetAspectRatio?.div(ratio))))
                            }
                            brush -> {
                                val p=point(change.position)
                                if(points.lastOrNull()!=p){
                                    // Bound memory while retaining the moving tail of a long stroke.
                                    if(points.size >= 512) {
                                        var i = points.lastIndex - 1
                                        while(i > 0) { points.removeAt(i); i -= 2 }
                                    }
                                    points.add(p);preview()
                                }
                            }
                            else -> {
                                val fitted=photoRect(canvasSize,ratio)
                                gestureViewport = gestureViewport.transformBy(1f,delta.x,delta.y,canvasSize.width,canvasSize.height,
                                    fitted.width(),fitted.height())
                                callbacks.viewport(gestureViewport)
                            }
                        }
                        changed=changed || (change.position-down.position).getDistance()>3.dp.toPx()
                        change.consume()
                    }
                }
                EditorPerformanceTelemetry.sample("canvas_callback", System.nanoTime() - eventStarted)
            } while(event.changes.any{it.pressed})
            if(brush && !multi && !cancelled && points.isNotEmpty()) {
                if(retouchEnabled)callbacks.retouch(retouchStroke())
                if(drawingEnabled)callbacks.draw(drawStroke())
                if(selectiveEnabled)callbacks.selective(maskStroke())
            }
            } finally {
                callbacks.retouchPreview(null);callbacks.drawPreview(null);callbacks.selectivePreview(null)
                if(started)callbacks.finish()
            }
            if(!changed && !brush && !cropEnabled && selected==null){
                if(down.uptimeMillis-lastTapTime in 40..350 && (down.position-lastTap).getDistance()<32.dp.toPx()){
                    val fitted=photoRect(canvasSize,ratio)
                    callbacks.viewport(latestViewport.toggleZoom(down.position.x,down.position.y,canvasSize.width,canvasSize.height,
                        fitted.width(),fitted.height()));lastTapTime=0L
                } else {lastTapTime=down.uptimeMillis;lastTap=down.position}
            }
        }
    }
}

@Composable
internal fun DirectOverlayCanvas(overlays: OverlayAdjustments, aspect: Float, selected: EditorObjectSelection?, modifier: Modifier, drawObjects: Boolean = true) {
    Canvas(modifier.testTag("editor_direct_objects")) {
        val rect=photoRect(size,aspect)
        drawIntoCanvas { wrapper ->
            val canvas=wrapper.nativeCanvas
            val save=canvas.save()
            canvas.translate(rect.left,rect.top)
            canvas.clipRect(0f,0f,rect.width(),rect.height())
            if (drawObjects) EditorOverlayEngine.drawCanvas(canvas,overlays,rect.width().toInt(),rect.height().toInt())
            canvas.restoreToCount(save)
        }
        selected?.let {
            objectBounds(it,overlays,rect.width(),rect.height())?.let { b ->
                val outline=Color(0xFF64D8FF)
                val (angle, pivot) = when(it.kind) {
                    EditorObjectKind.TEXT -> overlays.texts[it.index].let { t -> t.rotation to Offset(t.x*rect.width(),t.y*rect.height()) }
                    EditorObjectKind.SHAPE -> overlays.shapes[it.index].let { t -> t.rotation to Offset(t.x*rect.width(),t.y*rect.height()) }
                    EditorObjectKind.STICKER -> overlays.stickers[it.index].let { t -> t.rotation to Offset(t.x*rect.width(),t.y*rect.height()) }
                    EditorObjectKind.WATERMARK -> overlays.watermark.rotation to Offset(b.centerX(),b.centerY())
                }
                rotate(angle,pivot+Offset(rect.left,rect.top)) {
                drawRect(outline,Offset(rect.left+b.left,rect.top+b.top),Size(b.width(),b.height()),style=Stroke(1.5.dp.toPx()))
                listOf(Offset(b.left,b.top),Offset(b.right,b.top),Offset(b.left,b.bottom),Offset(b.right,b.bottom)).forEach { p ->
                    drawCircle(outline,4.dp.toPx(),p+Offset(rect.left,rect.top))
                }
                }
            }
        }
    }
}

@Composable
internal fun DirectCropGuide(transform: TransformAdjustments, aspect: Float, modifier: Modifier) {
    Canvas(modifier.testTag("crop_preview_frame")) {
        val image=photoRect(size,aspect)
        val crop=EditorCropInteraction.visibleRect(transform,aspect)
        val topLeft=Offset(image.left+crop.left*image.width(),image.top+crop.top*image.height())
        val bottomRight=Offset(image.left+crop.right*image.width(),image.top+crop.bottom*image.height())
        val dim=Color.Black.copy(alpha=0.52f)
        drawRect(dim,Offset(image.left,image.top),Size(image.width(),topLeft.y-image.top))
        drawRect(dim,Offset(image.left,bottomRight.y),Size(image.width(),image.bottom-bottomRight.y))
        drawRect(dim,Offset(image.left,topLeft.y),Size(topLeft.x-image.left,bottomRight.y-topLeft.y))
        drawRect(dim,Offset(bottomRight.x,topLeft.y),Size(image.right-bottomRight.x,bottomRight.y-topLeft.y))
        val area=Size(bottomRight.x-topLeft.x,bottomRight.y-topLeft.y)
        drawRect(Color.White,topLeft,area,style=Stroke(1.5.dp.toPx()))
        val divisions = when (transform.grid) {
            CropGrid.OFF -> 1
            CropGrid.THIRDS -> 3
            CropGrid.SQUARE -> 6
        }
        for(i in 1 until divisions){ val f=i.toFloat()/divisions
            drawLine(Color.White.copy(alpha=0.5f),Offset(topLeft.x+area.width*f,topLeft.y),Offset(topLeft.x+area.width*f,bottomRight.y),1.dp.toPx())
            drawLine(Color.White.copy(alpha=0.5f),Offset(topLeft.x,topLeft.y+area.height*f),Offset(bottomRight.x,topLeft.y+area.height*f),1.dp.toPx())
        }
        listOf(topLeft,Offset(bottomRight.x,topLeft.y),Offset(topLeft.x,bottomRight.y),bottomRight,
            Offset((topLeft.x+bottomRight.x)/2,topLeft.y),Offset((topLeft.x+bottomRight.x)/2,bottomRight.y),
            Offset(topLeft.x,(topLeft.y+bottomRight.y)/2),Offset(bottomRight.x,(topLeft.y+bottomRight.y)/2)).forEach {
            drawCircle(Color.White,4.dp.toPx(),it)
        }
    }
}
