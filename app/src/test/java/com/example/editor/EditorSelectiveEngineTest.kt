package com.example.editor

import android.graphics.Bitmap
import android.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.LEGACY)
@Config(sdk = [36])
class EditorSelectiveEngineTest {

    // region geometry coverage

    @Test
    fun `brush mask changes only the painted region`() {
        val bitmap = solidBitmap(41, 41, 0xFF303030.toInt())

        EditorSelectiveEngine.applyInPlace(
            bitmap,
            selectiveOf(
                brushLayer(
                    strokes = listOf(brushStroke()),
                    adjustments = SelectiveAdjustmentValues(exposure = 100f)
                )
            )
        )

        assertTrue(Color.red(bitmap.getPixel(20, 20)) > 0x30)
        assertEquals(0xFF303030.toInt(), bitmap.getPixel(0, 0))
        bitmap.recycle()
    }

    @Test
    fun `radial mask feathers within its ellipse and leaves the corners untouched`() {
        val bitmap = solidBitmap(41, 41, 0xFF303030.toInt())

        EditorSelectiveEngine.applyInPlace(
            bitmap,
            selectiveOf(
                SelectiveAdjustmentLayer(
                    id = 1L,
                    type = SelectiveMaskType.RADIAL,
                    radial = RadialMaskShape(radiusX = 0.3f, radiusY = 0.3f, feather = 0f),
                    adjustments = SelectiveAdjustmentValues(exposure = 100f)
                )
            )
        )

        assertTrue(Color.red(bitmap.getPixel(20, 20)) > 0x30)
        assertEquals(0xFF303030.toInt(), bitmap.getPixel(0, 0))
        bitmap.recycle()
    }

    @Test
    fun `linear mask ramps from the start edge to the end edge`() {
        val bitmap = solidBitmap(41, 41, 0xFF303030.toInt())

        EditorSelectiveEngine.applyInPlace(
            bitmap,
            selectiveOf(
                SelectiveAdjustmentLayer(
                    id = 1L,
                    type = SelectiveMaskType.LINEAR,
                    linear = LinearMaskShape(startX = 0.5f, startY = 0.25f, endX = 0.5f, endY = 0.75f),
                    adjustments = SelectiveAdjustmentValues(exposure = 100f)
                )
            )
        )

        assertTrue(Color.red(bitmap.getPixel(20, 2)) > 0x30)
        assertEquals(0xFF303030.toInt(), bitmap.getPixel(20, 40))
        bitmap.recycle()
    }

    @Test
    fun `invert flips the covered region`() {
        val bitmap = solidBitmap(41, 41, 0xFF303030.toInt())

        EditorSelectiveEngine.applyInPlace(
            bitmap,
            selectiveOf(
                brushLayer(
                    strokes = listOf(brushStroke()),
                    invert = true,
                    adjustments = SelectiveAdjustmentValues(exposure = 100f)
                )
            )
        )

        assertEquals(0xFF303030.toInt(), bitmap.getPixel(20, 20))
        assertTrue(Color.red(bitmap.getPixel(0, 0)) > 0x30)
        bitmap.recycle()
    }

    // endregion

    // region subject / background reuse of the shared person mask

    @Test
    fun `subject mask applies inside the person confidence and background is its inverse`() {
        val subjectImage = solidBitmap(4, 1, 0xFF303030.toInt())
        val backgroundImage = solidBitmap(4, 1, 0xFF303030.toInt())
        val mask = PersonSegmentationMask(4, 1, floatArrayOf(1f, 1f, 0f, 0f))

        EditorSelectiveEngine.applyInPlace(
            subjectImage,
            selectiveOf(
                SelectiveAdjustmentLayer(
                    id = 1L,
                    type = SelectiveMaskType.SUBJECT,
                    adjustments = SelectiveAdjustmentValues(exposure = 100f)
                )
            ),
            personMask = mask
        )
        EditorSelectiveEngine.applyInPlace(
            backgroundImage,
            selectiveOf(
                SelectiveAdjustmentLayer(
                    id = 1L,
                    type = SelectiveMaskType.BACKGROUND,
                    adjustments = SelectiveAdjustmentValues(exposure = 100f)
                )
            ),
            personMask = mask
        )

        assertTrue(Color.red(subjectImage.getPixel(0, 0)) > 0x30)
        assertEquals(0xFF303030.toInt(), subjectImage.getPixel(3, 0))
        assertEquals(0xFF303030.toInt(), backgroundImage.getPixel(0, 0))
        assertTrue(Color.red(backgroundImage.getPixel(3, 0)) > 0x30)
        subjectImage.recycle()
        backgroundImage.recycle()
    }

    @Test
    fun `subject mask is a no-op without a person mask`() {
        val bitmap = solidBitmap(8, 8, 0xFF303030.toInt())

        EditorSelectiveEngine.applyInPlace(
            bitmap,
            selectiveOf(
                SelectiveAdjustmentLayer(
                    id = 1L,
                    type = SelectiveMaskType.SUBJECT,
                    adjustments = SelectiveAdjustmentValues(exposure = 100f)
                )
            ),
            personMask = null
        )

        assertEquals(0xFF303030.toInt(), bitmap.getPixel(4, 4))
        bitmap.recycle()
    }

    @Test
    fun `subject mask is a no-op when segmentation finds no usable person`() {
        val bitmap = solidBitmap(8, 8, 0xFF303030.toInt())
        val emptyMask = PersonSegmentationMask(4, 4, FloatArray(16) { 0f })

        EditorSelectiveEngine.applyInPlace(
            bitmap,
            selectiveOf(
                SelectiveAdjustmentLayer(
                    id = 1L,
                    type = SelectiveMaskType.SUBJECT,
                    adjustments = SelectiveAdjustmentValues(exposure = 100f)
                )
            ),
            personMask = emptyMask
        )

        assertEquals(0xFF303030.toInt(), bitmap.getPixel(4, 4))
        bitmap.recycle()
    }

    // endregion

    // region adjustment bundle math

    @Test
    fun `saturation reduction pushes the region toward gray`() {
        val bitmap = solidBitmap(3, 3, 0xFFC02040.toInt())

        EditorSelectiveEngine.applyInPlace(
            bitmap,
            selectiveOf(fullFrameLayer(SelectiveAdjustmentValues(saturation = -100f)))
        )

        val pixel = bitmap.getPixel(1, 1)
        assertTrue(abs(Color.red(pixel) - Color.green(pixel)) <= 3)
        assertTrue(abs(Color.green(pixel) - Color.blue(pixel)) <= 3)
        bitmap.recycle()
    }

    @Test
    fun `warming temperature raises red and lowers blue`() {
        val bitmap = solidBitmap(3, 3, 0xFF808080.toInt())

        EditorSelectiveEngine.applyInPlace(
            bitmap,
            selectiveOf(fullFrameLayer(SelectiveAdjustmentValues(temperature = 100f)))
        )

        val pixel = bitmap.getPixel(1, 1)
        assertTrue(Color.red(pixel) > 0x80)
        assertTrue(Color.blue(pixel) < 0x80)
        bitmap.recycle()
    }

    @Test
    fun `blur softens a bright point and sharpen preserves alpha`() {
        val blurred = pointBitmap()
        val sharpened = pointBitmap()

        EditorSelectiveEngine.applyInPlace(
            blurred,
            selectiveOf(fullFrameLayer(SelectiveAdjustmentValues(blur = 100f)))
        )
        EditorSelectiveEngine.applyInPlace(
            sharpened,
            selectiveOf(fullFrameLayer(SelectiveAdjustmentValues(sharpen = 100f)))
        )

        assertTrue(Color.red(blurred.getPixel(8, 8)) < 255)
        assertEquals(255, Color.alpha(sharpened.getPixel(8, 8)))
        blurred.recycle()
        sharpened.recycle()
    }

    @Test
    fun `selective adjustments preserve source alpha`() {
        val bitmap = solidBitmap(3, 3, 0x40305070)

        EditorSelectiveEngine.applyInPlace(
            bitmap,
            selectiveOf(fullFrameLayer(SelectiveAdjustmentValues(exposure = 60f, temperature = 40f)))
        )

        assertEquals(0x40, Color.alpha(bitmap.getPixel(1, 1)))
        bitmap.recycle()
    }

    // endregion

    // region no-op / progress

    @Test
    fun `neutral bundle leaves the bitmap untouched and reports full progress`() {
        val bitmap = solidBitmap(6, 6, 0xFF204080.toInt())
        var progress = -1f

        EditorSelectiveEngine.applyInPlace(
            bitmap,
            selectiveOf(brushLayer(strokes = listOf(brushStroke()), adjustments = SelectiveAdjustmentValues())),
            onProgress = { progress = it }
        )

        assertEquals(0xFF204080.toInt(), bitmap.getPixel(3, 3))
        assertEquals(1f, progress, 0.001f)
        bitmap.recycle()
    }

    @Test
    fun `brush layer with only an erase stroke defines no region`() {
        val bitmap = solidBitmap(41, 41, 0xFF303030.toInt())

        EditorSelectiveEngine.applyInPlace(
            bitmap,
            selectiveOf(
                brushLayer(
                    strokes = listOf(brushStroke(erase = true)),
                    adjustments = SelectiveAdjustmentValues(exposure = 100f)
                )
            )
        )

        assertEquals(0xFF303030.toInt(), bitmap.getPixel(20, 20))
        bitmap.recycle()
    }

    @Test
    fun `renderer reports progress and cancellation checkpoints across layers`() {
        val bitmap = solidBitmap(20, 20, 0xFF606060.toInt())
        var progress = -1f
        var checkpoints = 0

        EditorSelectiveEngine.applyInPlace(
            bitmap = bitmap,
            selective = SelectiveAdjustments(
                layers = listOf(
                    fullFrameLayer(SelectiveAdjustmentValues(exposure = 40f)).copy(id = 1L),
                    fullFrameLayer(SelectiveAdjustmentValues(saturation = 40f)).copy(id = 2L)
                )
            ),
            onProgress = { progress = it },
            checkpoint = { checkpoints++ }
        )

        assertEquals(1f, progress, 0.001f)
        assertTrue(checkpoints >= 2)
        bitmap.recycle()
    }

    // endregion

    // region model + parity contracts

    @Test
    fun `state model wires selective into isDefault and render parameters strip only chrome`() {
        val layer = brushLayer(
            strokes = listOf(brushStroke()),
            adjustments = SelectiveAdjustmentValues(exposure = 50f)
        )
        val selective = SelectiveAdjustments(
            layers = listOf(layer),
            activeLayerId = layer.id,
            activeMaskTool = SelectiveMaskType.RADIAL,
            brushSize = 30f,
            brushFeather = 20f,
            brushErase = true,
            showMask = true
        )
        val state = EditorState(selective = selective)

        assertFalse(state.isDefault)
        assertTrue(EditorState().isDefault)

        val stripped = EditorRenderParameters.from(state).state.selective
        assertEquals(selective.layers, stripped.layers)
        assertNull(stripped.activeLayerId)
        assertEquals(SelectiveMaskType.BRUSH, stripped.activeMaskTool)
        assertEquals(12f, stripped.brushSize, 0.001f)
        assertEquals(60f, stripped.brushFeather, 0.001f)
        assertFalse(stripped.brushErase)
        assertFalse(stripped.showMask)
    }

    @Test
    fun `adjustments model caps layers and manages active selection`() {
        var selective = SelectiveAdjustments()
        repeat(SelectiveAdjustments.MAX_LAYERS + 4) { index ->
            selective = selective.addLayer(
                SelectiveAdjustmentLayer(id = index.toLong(), type = SelectiveMaskType.BRUSH)
            )
        }
        assertEquals(SelectiveAdjustments.MAX_LAYERS, selective.layers.size)

        val activeId = requireNotNull(selective.activeLayerId)
        val duplicated = selective.duplicateLayer(activeId, newId = 999L)
        // Duplicate is rejected once the layer cap is reached.
        assertEquals(SelectiveAdjustments.MAX_LAYERS, duplicated.layers.size)

        val removed = selective.removeLayer(activeId)
        assertEquals(SelectiveAdjustments.MAX_LAYERS - 1, removed.layers.size)
        assertEquals(removed.layers.last().id, removed.activeLayerId)
    }

    @Test
    fun `duplicate copies geometry and adjustments below the cap`() {
        val source = brushLayer(
            strokes = listOf(brushStroke()),
            adjustments = SelectiveAdjustmentValues(contrast = 25f)
        ).copy(id = 5L, name = "Sky")
        val selective = SelectiveAdjustments(layers = listOf(source), activeLayerId = 5L)

        val duplicated = selective.duplicateLayer(5L, newId = 6L)

        assertEquals(2, duplicated.layers.size)
        assertEquals(6L, duplicated.activeLayerId)
        assertEquals("Sky copy", duplicated.layers[1].name)
        assertEquals(source.brushStrokes, duplicated.layers[1].brushStrokes)
        assertEquals(source.adjustments, duplicated.layers[1].adjustments)
    }

    @Test
    fun `layer sanitize clamps controls and bounds stroke history`() {
        val unsafe = SelectiveAdjustmentLayer(
            id = 1L,
            type = SelectiveMaskType.BRUSH,
            name = "   ",
            brushStrokes = List(SelectiveAdjustmentLayer.MAX_STROKES_PER_LAYER + 20) {
                brushStroke()
            } + SelectiveMaskStroke(points = emptyList()),
            adjustments = SelectiveAdjustmentValues(exposure = 900f, blur = -30f)
        ).sanitized()

        assertEquals("Brush", unsafe.name)
        assertEquals(SelectiveAdjustmentLayer.MAX_STROKES_PER_LAYER, unsafe.brushStrokes.size)
        assertEquals(100f, unsafe.adjustments.exposure, 0.001f)
        assertEquals(0f, unsafe.adjustments.blur, 0.001f)
        assertTrue(SelectiveMaskType.SUBJECT == subjectRequires().type)
    }

    @Test
    fun `renderable and person-mask predicates gate work correctly`() {
        val neutralBrush = brushLayer(
            strokes = listOf(brushStroke()),
            adjustments = SelectiveAdjustmentValues()
        )
        val activeBrush = neutralBrush.copy(adjustments = SelectiveAdjustmentValues(exposure = 10f))
        val eraseOnly = brushLayer(
            strokes = listOf(brushStroke(erase = true)),
            adjustments = SelectiveAdjustmentValues(exposure = 10f)
        )

        assertFalse(neutralBrush.isRenderable)
        assertTrue(activeBrush.isRenderable)
        assertFalse(eraseOnly.definesGeometry)
        assertTrue(subjectRequires().requiresPersonMask)
        assertFalse(activeBrush.requiresPersonMask)
    }

    // endregion

    private fun subjectRequires(): SelectiveAdjustmentLayer =
        SelectiveAdjustmentLayer(id = 1L, type = SelectiveMaskType.SUBJECT)

    private fun selectiveOf(layer: SelectiveAdjustmentLayer): SelectiveAdjustments =
        SelectiveAdjustments(layers = listOf(layer), activeLayerId = layer.id)

    private fun brushLayer(
        strokes: List<SelectiveMaskStroke>,
        adjustments: SelectiveAdjustmentValues,
        invert: Boolean = false
    ): SelectiveAdjustmentLayer = SelectiveAdjustmentLayer(
        id = 1L,
        type = SelectiveMaskType.BRUSH,
        invert = invert,
        brushStrokes = strokes,
        adjustments = adjustments
    )

    private fun fullFrameLayer(adjustments: SelectiveAdjustmentValues): SelectiveAdjustmentLayer =
        SelectiveAdjustmentLayer(
            id = 1L,
            type = SelectiveMaskType.RADIAL,
            radial = RadialMaskShape(radiusX = 1f, radiusY = 1f, feather = 0f),
            adjustments = adjustments
        )

    private fun brushStroke(
        x: Float = 0.5f,
        y: Float = 0.5f,
        size: Float = 40f,
        feather: Float = 0f,
        erase: Boolean = false
    ): SelectiveMaskStroke = SelectiveMaskStroke(
        points = listOf(RetouchPoint(x, y)),
        size = size,
        feather = feather,
        erase = erase
    )

    private fun pointBitmap(): Bitmap =
        Bitmap.createBitmap(17, 17, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.BLACK)
            setPixel(8, 8, Color.WHITE)
        }

    private fun solidBitmap(width: Int, height: Int, color: Int): Bitmap =
        Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply { eraseColor(color) }
}
