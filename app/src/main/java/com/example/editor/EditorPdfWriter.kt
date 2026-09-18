package com.example.editor

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.OutputStream

/** One original-size image page; PDF is a document, never an image-gallery entry. */
internal object EditorPdfWriter {
    fun write(bitmap: Bitmap, output: OutputStream, checkpoint: () -> Unit) {
        // Single RGB image XObject, lossless Flate stream. Row-wise encoding bounds auxiliary
        // memory and provides cancellation during encoding (PdfDocument's native draw is opaque).
        var count = 0L
        val counted = object : OutputStream() {
            override fun write(bytes: ByteArray, offset: Int, length: Int) {
                checkpoint(); output.write(bytes, offset, length); count += length
            }
            override fun write(value: Int) { checkpoint(); output.write(value); count++ }
        }
        fun ascii(value: String) { counted.write(value.toByteArray(Charsets.US_ASCII)) }
        val offsets = LongArray(7)
        fun objectStart(id: Int) { offsets[id] = count; ascii("$id 0 obj\n") }
        ascii("%PDF-1.4\n")
        objectStart(1); ascii("<< /Type /Catalog /Pages 2 0 R >>\nendobj\n")
        objectStart(2); ascii("<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n")
        val width = bitmap.width
        val height = bitmap.height
        // PDF page units are points. Large panoramas keep their pixels, with a bounded page size.
        val pageScale = minOf(1.0, 14400.0 / maxOf(width, height))
        val pageWidth = width * pageScale
        val pageHeight = height * pageScale
        objectStart(3)
        ascii("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 $pageWidth $pageHeight] " +
            "/Resources << /XObject << /Im0 4 0 R >> >> /Contents 6 0 R >>\nendobj\n")
        objectStart(4)
        ascii("<< /Type /XObject /Subtype /Image /Width $width /Height $height " +
            "/ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /FlateDecode /Length 5 0 R >>\nstream\n")
        val imageStart = count
        val deflater = java.util.zip.Deflater(java.util.zip.Deflater.BEST_SPEED)
        try {
            val stream = java.util.zip.DeflaterOutputStream(counted, deflater, 65_536)
            val pixels = IntArray(width)
            val row = ByteArray(width * 3)
            repeat(height) { y ->
                checkpoint()
                bitmap.getPixels(pixels, 0, width, 0, y, width, 1)
                pixels.forEachIndexed { x, pixel ->
                    val alpha = pixel ushr 24
                    for (channel in 0..2) {
                        val color = (pixel ushr (16 - channel * 8)) and 255
                        row[x * 3 + channel] = ((color * alpha + 255 * (255 - alpha) + 127) / 255).toByte()
                    }
                }
                stream.write(row)
            }
            stream.finish()
        } finally { deflater.end() }
        val imageLength = count - imageStart
        ascii("\nendstream\nendobj\n")
        objectStart(5); ascii("$imageLength\nendobj\n")
        val commands = "q\n$pageWidth 0 0 $pageHeight 0 0 cm\n/Im0 Do\nQ\n"
        objectStart(6); ascii("<< /Length ${commands.length} >>\nstream\n${commands}endstream\nendobj\n")
        val xref = count
        ascii("xref\n0 7\n0000000000 65535 f \n")
        (1..6).forEach { id -> ascii("${offsets[id].toString().padStart(10, '0')} 00000 n \n") }
        ascii("trailer\n<< /Size 7 /Root 1 0 R >>\nstartxref\n$xref\n%%EOF\n")
        checkpoint()
    }

    fun save(context: Context, bitmap: Bitmap, filename: String, checkpoint: () -> Unit): Pair<Uri, Long> {
        val resolver = context.contentResolver
        var legacyFile: File? = null
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
            if (Build.VERSION.SDK_INT >= 29) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/AlphaPics AI")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            } else {
                val directory = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "AlphaPics AI")
                check(directory.isDirectory || directory.mkdirs()) { "Cannot create document folder" }
                legacyFile = File(directory, filename)
                @Suppress("DEPRECATION")
                put(MediaStore.MediaColumns.DATA, requireNotNull(legacyFile).absolutePath)
            }
        }
        val collection = if (Build.VERSION.SDK_INT >= 29) MediaStore.Downloads.EXTERNAL_CONTENT_URI
            else MediaStore.Files.getContentUri("external")
        checkpoint()
        val uri = resolver.insert(collection, values) ?: error("Cannot create PDF document")
        try {
            resolver.openOutputStream(uri)?.use { write(bitmap, it, checkpoint) }
                ?: error("Cannot open PDF output")
            val length = resolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: 0L
            check(length > 0) { "PDF output is empty" }
            checkpoint()
            if (Build.VERSION.SDK_INT >= 29) check(resolver.update(uri, ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }, null, null) > 0) { "Cannot publish PDF document" }
            return uri to length
        } catch (failure: Throwable) {
            try { resolver.delete(uri, null, null) } catch (cleanup: Exception) {
                failure.addSuppressed(cleanup)
            }
            try { legacyFile?.delete() } catch (cleanup: Exception) {
                failure.addSuppressed(cleanup)
            }
            throw failure
        }
    }
}
