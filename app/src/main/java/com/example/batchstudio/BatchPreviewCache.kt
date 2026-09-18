package com.example.batchstudio

import android.graphics.Bitmap
import android.net.Uri
import com.example.editor.PersonSegmentationMask

/** One screen/source, one render consumer. No global photo retention or exported bitmap reuse. */
class BatchPreviewCache {
    private val images = LinkedHashMap<Uri, Bitmap>()
    private val masks = LinkedHashMap<Pair<ProductRatio, BatchPlacement>, PersonSegmentationMask>()

    fun image(uri: Uri, load: () -> Bitmap): Bitmap = images[uri] ?: load().also {
        if (images.size >= 3) images.remove(images.keys.first())
        images[uri] = it
    }

    suspend fun mask(settings: BatchStudioSettings, load: suspend () -> PersonSegmentationMask): PersonSegmentationMask {
        val key = settings.cropRatio to settings.cropPlacement
        return masks[key] ?: load().also {
            if (masks.size >= 2) masks.remove(masks.keys.first())
            masks[key] = it
        }
    }
}
