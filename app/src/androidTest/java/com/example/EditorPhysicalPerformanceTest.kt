package com.example

import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.editor.EditorPerformanceTelemetry
import com.example.ui.alphapics.editor.AlphaPicsEditorScreen
import org.junit.Rule
import org.junit.Test
import java.io.File

/** Runs the real Compose screen/GPU on Android. Compilation is not a recorded device result. */
class EditorPhysicalPerformanceTest {
    @get:Rule val compose = createComposeRule()

    @Test fun twelveMegapixelContinuousSliderAndZoomJourney() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val source = File(context.cacheDir, "alphapics_p0_device_12mp.jpg")
        val bitmap = Bitmap.createBitmap(4000,3000,Bitmap.Config.ARGB_8888)
        val row = IntArray(4000)
        for (y in 0 until 3000) {
            for (x in row.indices) row[x] = (0xff shl 24) or (x*255/3999 shl 16) or (y*255/2999 shl 8) or ((x+y)%256)
            bitmap.setPixels(row,0,4000,0,y,4000,1)
        }
        source.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.JPEG,95,it)) };bitmap.recycle()
        try {
            compose.setContent {
                AlphaPicsEditorScreen(imageModel=Uri.fromFile(source),initialToolId="adjust",
                    onBack={},onChoosePhoto={},onOpenCamera={})
            }
            compose.waitUntil(15_000) { compose.onAllNodesWithTag("editor_bitmap_preview").fetchSemanticsNodes().isNotEmpty() }
            val exposure = compose.onNodeWithContentDescription("Exposure")
            exposure.performTouchInput {
                down(Offset(width*.2f,height/2f))
                repeat(300) { sample ->
                    val x = .5f + .3f*kotlin.math.sin(sample/20f)
                    moveTo(Offset(width*x,height/2f),delayMillis=17)
                }
                up()
            }
            val canvas=compose.onNodeWithTag("editor_canvas")
            repeat(3) {
                canvas.performTouchInput { pinch(center-Offset(30f,0f),center-Offset(120f,0f),center+Offset(30f,0f),center+Offset(120f,0f)) }
                canvas.performTouchInput { swipe(center,center+Offset(55f,35f),400);doubleClick(center) }
            }
            compose.waitForIdle()
            Log.i("AlphaPicsPerformance", "DEVICE_JOURNEY " + EditorPerformanceTelemetry.report())
            // No fabricated latency threshold: telemetry is reviewed alongside visible device behavior.
            canvas.assertIsDisplayed()
        } finally { source.delete() }
    }
}
