package com.example.editor

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class EditorExportPerformanceTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test fun `actual original source exports at 3 12 and 24 megapixels are measured`() = runBlocking {
        for ((width,height) in listOf(2000 to 1500,4000 to 3000,6000 to 4000)) {
            val source=File(context.cacheDir,"p0_export_${width}.jpg")
            val bitmap=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888).apply { setHasAlpha(false) }
            val row = IntArray(width)
            for (y in 0 until height) {
                for (x in row.indices) {
                    val noise = ((x * 73 xor y * 179) and 31)
                    val r = (x*223/width+noise).coerceAtMost(255)
                    val g = (y*223/height+noise).coerceAtMost(255)
                    row[x] = (0xff shl 24) or (r shl 16) or (g shl 8) or ((r+g)/2)
                }
                bitmap.setPixels(row,0,width,0,y,width,1)
            }
            try { source.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.JPEG,95,it)) } }
            finally { bitmap.recycle() }
            try {
                val progress=mutableListOf<Float>()
                val start=System.nanoTime()
                val result=EditorExportManager.exportImage(context,Uri.fromFile(source),
                    EditorState(light=LightAdjustments(exposure=15f,contrast=12f),color=ColorAdjustments(saturation=20f)),
                    onProgress={progress.add(it)}).getOrThrow()
                val elapsed=(System.nanoTime()-start)/1_000_000
                try {
                    val options=BitmapFactory.Options().apply{inJustDecodeBounds=true}
                    context.contentResolver.openInputStream(result.uri).use { BitmapFactory.decodeStream(it,null,options) }
                    assertEquals(width,options.outWidth);assertEquals(height,options.outHeight)
                    assertTrue(progress.zipWithNext().all{(a,b)->b>=a})
                    println("P0_REAL_EXPORT width=$width height=$height ms=$elapsed encoded_bytes=${result.sizeBytes}")
                } finally { context.contentResolver.delete(result.uri,null,null) }
            } finally { source.delete() }
        }
    }

    @Test fun `cancelled original render exits cooperatively and leaves source readable`() = runBlocking {
        val source=File(context.cacheDir,"p0_cancel.png")
        val bitmap=Bitmap.createBitmap(256,256,Bitmap.Config.ARGB_8888)
        source.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) };bitmap.recycle()
        try {
            val job=launch {
                val active=currentCoroutineContext()
                EditorExportManager.exportImage(context,Uri.fromFile(source),EditorState(light=LightAdjustments(exposure=20f)),
                    onProgress={if(it>=.5f) active.cancel()})
            }
            job.join()
            assertTrue(job.isCancelled)
            val decoded=BitmapFactory.decodeFile(source.absolutePath)
            assertNotNull(decoded);decoded.recycle()
        } finally {source.delete()}
    }
}
