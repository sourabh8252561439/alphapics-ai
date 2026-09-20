package com.example.discovery

import android.content.Context
import android.graphics.Bitmap
import com.example.R
import com.example.editor.EditorBitmapRenderer
import com.example.editor.EditorPreviewRenderer
import com.example.editor.EditorState
import com.example.editor.FilterAdjustment
import com.example.editor.FilterPresetCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Screen-scoped, bounded local previews using the SAME recipe processor as export.
 * Published bitmaps are GC-owned: eviction must not recycle an image still drawn by Compose.
 * Only unpublished, exclusively owned working bitmaps are explicitly recycled.
 */
internal class DiscoveryThumbnailStore(
    context: Context,
    private val sourceModel: Any = R.drawable.alphapics_studio_portrait,
    private val capacity: Int = 24
) {
    private val appContext = context.applicationContext
    private val mutex = Mutex()
    private var source: Bitmap? = null
    private val cache = LinkedHashMap<String, Bitmap>(capacity, .75f, true)

    init { require(capacity > 0) }

    suspend fun thumbnail(presetId: String): Bitmap = withContext(Dispatchers.Default) {
        mutex.withLock {
            coroutineContext.ensureActive()
            require(FilterPresetCatalog.find(presetId).id == presetId)
            cache[presetId]?.let { return@withLock it }
            val original = source ?: EditorPreviewRenderer.loadSource(appContext, sourceModel, 240)
                .getOrThrow().also { source = it }
            val output = checkNotNull(original.copy(Bitmap.Config.ARGB_8888, true))
            var published = false
            try {
                EditorBitmapRenderer.applyAllInPlace(output,
                    EditorState(filter = FilterAdjustment(presetId, 100f)),
                    checkpoint = { coroutineContext.ensureActive() })
                coroutineContext.ensureActive()
                cache[presetId] = output
                published = true
                while (cache.size > capacity) cache.remove(cache.keys.first())
                output
            } finally {
                if (!published) output.recycle()
            }
        }
    }

    internal suspend fun cachedCount(): Int = mutex.withLock { cache.size }
}
