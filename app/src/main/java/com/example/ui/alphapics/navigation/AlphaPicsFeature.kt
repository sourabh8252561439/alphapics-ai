package com.example.ui.alphapics.navigation

import androidx.compose.runtime.Immutable

enum class AlphaPicsAccent {
    BLUE,
    VIOLET,
    CYAN,
    PURPLE
}

enum class AlphaPicsIcon {
    ENHANCE,
    FACE,
    RESTORE,
    UPSCALE,
    BACKGROUND,
    EDIT,
    ERASER,
    RELIGHT,
    RETOUCH,
    RESIZE,
    CONVERT,
    COMPRESS,
    BATCH,
    HISTORY
}

@Immutable
data class AlphaPicsFeature(
    val id: String,
    val title: String,
    val description: String,
    val icon: AlphaPicsIcon,
    val accent: AlphaPicsAccent,
    val badge: String = "AI"
)

/** Stable compatibility facade; consumer semantics live only in AlphaPicsCapabilities. */
object AlphaPicsFeatureCatalog {
    private fun feature(id: String) = requireNotNull(AlphaPicsCapabilities.forLegacyId(id)).asFeature(id)
    val AiEnhance = feature("ai-enhance")
    val FaceEnhance = feature("face-enhance")
    val RestorePhoto = feature("restore-photo")
    val AiRetouch = feature("ai-retouch")
    val Unblur = feature("unblur")
    val Upscale = feature("upscale")
    val RemoveBackground = feature("remove-background")
    val MagicEraser = feature("magic-eraser")
    val LowLightFix = feature("low-light-fix")
    val Colorize = feature("colorize")
    val Relight = feature("relight")
    val BackgroundReplace = feature("background-replace")
    val Retouch = feature("retouch")
    val EditPhoto = feature("edit-photo")
    val Resize = feature("resize")
    val Convert = feature("convert")
    val Filters = feature("filters")
    val Crop = feature("crop")
    val Collage = feature("collage")
    val ProductStudio = feature("product-studio")

    /** Compatibility lookup, not a consumer surface-placement list. */
    val PhotoEnhancement = listOf(AiEnhance, FaceEnhance, RestorePhoto, AiRetouch, Unblur,
        Upscale, RemoveBackground, MagicEraser, LowLightFix, Colorize, Relight, BackgroundReplace,
        Retouch, EditPhoto, Resize, Convert, Filters, Crop, Collage, ProductStudio)
    val HomeFeatures = AlphaPicsCapabilities.capabilitiesFor(AlphaPicsSurface.HOME_QUICK_ACTION).map { capability ->
        PhotoEnhancement.first { AlphaPicsCapabilities.forLegacyId(it.id) === capability }
    }
    fun find(id: String?): AlphaPicsFeature? = PhotoEnhancement.firstOrNull { it.id == id }
        ?: id?.let { AlphaPicsCapabilities.forLegacyId(it)?.asFeature(it) }
}
