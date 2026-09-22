package com.example.ui.alphapics.navigation

import com.example.discovery.DiscoveryAction
import com.example.discovery.DiscoveryCatalog
import com.example.discovery.DiscoverySection
import com.example.discovery.actionForDiscoveryCard

enum class AlphaPicsSurface(val title: String) {
    HOME_PHOTO_ENTRY("Edit Photo"), HOME_QUICK_ACTION("Quick actions"), HOME_DISCOVERY("Discover"),
    AI_FILTERS("AI Filters"), AI_PORTRAITS("AI Portraits"), AI_STUDIO("AI Studio"),
    LOCAL_UTILITIES("Tools"), EDITOR_TOOL_RAIL("Edit"), EDITOR_SECONDARY_ACTION("More"),
    EDITOR_LOOK_CONTENT("Color looks"), HOME_TOOLS_GATEWAY("Browse tools")
}

enum class CapabilityKind { LOCAL_EDITOR, LOCAL_UTILITY, CLOUD_AI_IMAGE, CLOUD_AI_VIDEO, WORKFLOW, COMING_SOON }
enum class CapabilityAvailability { AVAILABLE, COMING_SOON }
@JvmInline value class AlphaPicsCapabilityId(val value: String)

sealed interface CapabilityRoute {
    data class Navigate(val destination: AlphaPicsDestination) : CapabilityRoute
    data object Unavailable : CapabilityRoute
}

data class AlphaPicsCapability(
    val id: AlphaPicsCapabilityId,
    val title: String,
    val shortDescription: String,
    val icon: AlphaPicsIcon,
    val kind: CapabilityKind,
    val availability: CapabilityAvailability,
    val route: CapabilityRoute,
    val primarySurface: AlphaPicsSurface,
    val secondarySurfaces: Set<AlphaPicsSurface> = emptySet(),
    val legacyIds: Set<String> = emptySet()
) {
    val surfaces: Set<AlphaPicsSurface> get() = secondarySurfaces + primarySurface
    fun asFeature(legacyId: String = id.value) = AlphaPicsFeature(legacyId, title, shortDescription,
        icon, AlphaPicsAccent.BLUE, if (availability == CapabilityAvailability.COMING_SOON) "COMING SOON" else "OFFLINE")
    fun destination(): AlphaPicsDestination = when (val target = route) {
        is CapabilityRoute.Navigate -> target.destination
        CapabilityRoute.Unavailable -> AlphaPicsDestination.Placeholder(asFeature())
    }
}

/** Consumer semantics and allowed placement, not a second processing/navigation engine. */
object AlphaPicsCapabilities {
    private fun editor(id: String, title: String, description: String, icon: AlphaPicsIcon,
        toolId: String = id, secondary: Set<AlphaPicsSurface> = emptySet(), legacy: Set<String> = emptySet(),
        primary: AlphaPicsSurface = AlphaPicsSurface.EDITOR_TOOL_RAIL,
        available: CapabilityAvailability = CapabilityAvailability.AVAILABLE) = AlphaPicsCapability(
        AlphaPicsCapabilityId(id), title, description, icon, CapabilityKind.LOCAL_EDITOR, available,
        CapabilityRoute.Navigate(AlphaPicsDestination.Editor(toolId)), primary, secondary, legacy)

    private fun utility(id: String, title: String, description: String, icon: AlphaPicsIcon,
        destination: AlphaPicsDestination, secondary: Set<AlphaPicsSurface> = emptySet(),
        legacy: Set<String> = emptySet()) = AlphaPicsCapability(AlphaPicsCapabilityId(id), title, description,
        icon, CapabilityKind.LOCAL_UTILITY, CapabilityAvailability.AVAILABLE,
        CapabilityRoute.Navigate(destination), AlphaPicsSurface.LOCAL_UTILITIES, secondary, legacy)

    private fun planned(id: String, title: String, description: String, icon: AlphaPicsIcon = AlphaPicsIcon.ENHANCE,
        route: CapabilityRoute = CapabilityRoute.Unavailable, video: Boolean = false) = AlphaPicsCapability(
        AlphaPicsCapabilityId(id), title, description, icon,
        if (video) CapabilityKind.CLOUD_AI_VIDEO else CapabilityKind.CLOUD_AI_IMAGE,
        CapabilityAvailability.COMING_SOON, route, AlphaPicsSurface.AI_STUDIO)

    private val staticCapabilities = listOf(
        AlphaPicsCapability(AlphaPicsCapabilityId("edit-photo"), "Edit Photo", "Edit one photo with on-device tools.",
            AlphaPicsIcon.EDIT, CapabilityKind.WORKFLOW, CapabilityAvailability.AVAILABLE,
            CapabilityRoute.Navigate(AlphaPicsDestination.Editor()), AlphaPicsSurface.HOME_PHOTO_ENTRY),
        editor("adjust", "Adjust", "Light, color, HSL and grading.", AlphaPicsIcon.EDIT),
        editor("filters", "Looks", "Adjustable color presets for your photo.", AlphaPicsIcon.CONVERT),
        editor("crop", "Crop", "Crop, rotate and straighten.", AlphaPicsIcon.RESIZE),
        editor("retouch", "Heal", "Brush healing, cloning and selective repair.", AlphaPicsIcon.RETOUCH),
        editor("portrait", "Portrait Retouch", "Face, skin, reshape and makeup.", AlphaPicsIcon.FACE,
            secondary = setOf(AlphaPicsSurface.HOME_QUICK_ACTION), legacy = setOf("ai-retouch")),
        editor("background", "Background", "Person cutout, color and photo replacement.", AlphaPicsIcon.BACKGROUND,
            secondary = setOf(AlphaPicsSurface.HOME_QUICK_ACTION), legacy = setOf("remove-background", "background-replace")),
        editor("detail", "Detail", "Sharpening, noise reduction and finishing effects.", AlphaPicsIcon.ENHANCE),
        editor("text", "Create", "Text, drawing, shapes, stickers, frames and watermarks.", AlphaPicsIcon.EDIT),
        editor("selective", "Selective", "Mask-based adjustments for specific areas.", AlphaPicsIcon.EDIT),
        editor("history", "Edit History", "Review and restore operations in this editing session.", AlphaPicsIcon.HISTORY,
            primary = AlphaPicsSurface.EDITOR_SECONDARY_ACTION),
        editor("magic-eraser", "Magic Eraser", "Object removal is not available yet.", AlphaPicsIcon.ERASER,
            toolId = "remove", primary = AlphaPicsSurface.EDITOR_SECONDARY_ACTION,
            available = CapabilityAvailability.COMING_SOON),
        utility("compress-image", "Compress Photo", "Reduce file size with target-size or quality control.",
            AlphaPicsIcon.COMPRESS, AlphaPicsDestination.Compressor),
        utility("batch-compress", "Batch Compress", "Compress up to 20 photos.", AlphaPicsIcon.BATCH, AlphaPicsDestination.Batch),
        utility("photo-utilities", "Resize / Convert / Info", "Dimensions, formats and photo metadata.",
            AlphaPicsIcon.RESIZE, AlphaPicsDestination.PhotoUtilities(), legacy = setOf("resize", "convert")),
        utility("collage", "Collage", "Arrange 2–6 photos into one composition.", AlphaPicsIcon.BATCH,
            AlphaPicsDestination.Collage, secondary = setOf(AlphaPicsSurface.HOME_QUICK_ACTION)),
        utility("product-studio", "Product Studio", "Frame, brand and batch-format your photos.", AlphaPicsIcon.EDIT,
            AlphaPicsDestination.ProductStudio),
        utility("compression-history", "Compression History", "Review saved compression outputs.", AlphaPicsIcon.HISTORY,
            AlphaPicsDestination.History),
        utility("batch-studio", "Batch Studio", "Resize, convert and watermark multiple photos.", AlphaPicsIcon.BATCH,
            AlphaPicsDestination.BatchStudio),
        AlphaPicsCapability(AlphaPicsCapabilityId("browse-tools"), "Browse tools", "Open the utilities catalog.",
            AlphaPicsIcon.RESIZE, CapabilityKind.WORKFLOW, CapabilityAvailability.AVAILABLE,
            CapabilityRoute.Navigate(AlphaPicsDestination.LocalUtilities), AlphaPicsSurface.HOME_TOOLS_GATEWAY),
        planned("ai-enhance", "Enhance", "AI clarity enhancement is coming soon.", route =
            CapabilityRoute.Navigate(AlphaPicsDestination.Enhance("ai-enhance", "auto"))),
        planned("restore-photo", "Restore", "AI restoration is coming soon.", AlphaPicsIcon.RESTORE,
            CapabilityRoute.Navigate(AlphaPicsDestination.Enhance("restore-photo", "restore"))),
        planned("upscale", "Upscale", "AI resolution enhancement is coming soon.", AlphaPicsIcon.UPSCALE,
            CapabilityRoute.Navigate(AlphaPicsDestination.Enhance("upscale", "upscale"))),
        planned("face-enhance", "Face Enhance", "AI facial-detail recovery is coming soon.", AlphaPicsIcon.FACE),
        planned("unblur", "Unblur", "AI focus recovery is coming soon."),
        planned("low-light-fix", "Low-Light Fix", "AI low-light recovery is coming soon.", AlphaPicsIcon.RELIGHT),
        planned("colorize", "Colorize", "AI photo colorization is coming soon.", AlphaPicsIcon.RESTORE),
        planned("relight", "Relight", "AI scene relighting is coming soon.", AlphaPicsIcon.RELIGHT),
        planned("ai-avatars", "AI Avatars", "Avatar creation is coming soon."),
        planned("ai-photoshoot", "AI Photoshoot", "AI photoshoots are coming soon."),
        planned("product-photoshoot", "Product Photoshoot", "AI product scenes are coming soon."),
        planned("product-ad", "Product Ad", "AI product advertising is coming soon."),
        planned("hair", "Hair", "AI hairstyle changes are coming soon."),
        planned("outfit", "Outfit", "AI outfit changes are coming soon."),
        planned("photo-video", "Photo to Video", "Photo animation is coming soon.", video = true),
        planned("product-video", "Product to Video", "Product animation is coming soon.", video = true),
        planned("cinematic-motion", "Cinematic Motion", "AI cinematic motion is coming soon.", video = true),
        planned("video-restyle", "Video Restyle", "AI video restyling is coming soon.", video = true)
    )

    // Derive template metadata from the protected catalog; never copy or reinterpret its recipes.
    private val portraitTemplateIds = DiscoveryCatalog.portraitSections.flatMap { it.cards }.map { it.id }.toSet()
    private val templates = DiscoveryCatalog.cards.map { card ->
        val action = actionForDiscoveryCard(card) as DiscoveryAction.OpenAiTemplate
        AlphaPicsCapability(AlphaPicsCapabilityId("template:${card.id}"), card.title, card.outcome,
            AlphaPicsIcon.ENHANCE, CapabilityKind.CLOUD_AI_IMAGE, CapabilityAvailability.COMING_SOON,
            CapabilityRoute.Navigate(AlphaPicsDestination.AiTemplateDetail(action.templateId)), AlphaPicsSurface.AI_FILTERS,
            setOf(AlphaPicsSurface.HOME_DISCOVERY) +
                if (card.id in portraitTemplateIds) setOf(AlphaPicsSurface.AI_PORTRAITS) else emptySet())
    }
    val all: List<AlphaPicsCapability> = staticCapabilities + templates
    private val byId = all.associateBy { it.id }
    private val byLegacyId = staticCapabilities.flatMap { capability ->
        (capability.legacyIds + capability.id.value).map { it to capability }
    }.toMap()
    private val bySurface = AlphaPicsSurface.entries.associateWith { surface -> all.filter { surface in it.surfaces } }
    private val sectionsBySurface = listOf(AlphaPicsSurface.HOME_DISCOVERY, AlphaPicsSurface.AI_FILTERS,
        AlphaPicsSurface.AI_PORTRAITS).associateWith { surface ->
        val allowed = bySurface.getValue(surface).map { it.id.value.removePrefix("template:") }.toSet()
        val sections = if (surface == AlphaPicsSurface.AI_PORTRAITS) DiscoveryCatalog.portraitSections
            else listOf(DiscoveryCatalog.trending) + DiscoveryCatalog.sections
        sections.map { it.copy(cards = it.cards.filter { card -> card.id in allowed }) }.filter { it.cards.isNotEmpty() }
    }
    fun capabilitiesFor(surface: AlphaPicsSurface): List<AlphaPicsCapability> = bySurface.getValue(surface)
    fun sectionsFor(surface: AlphaPicsSurface): List<DiscoverySection> = sectionsBySurface[surface].orEmpty()
    fun find(id: AlphaPicsCapabilityId): AlphaPicsCapability? = byId[id]
    fun forLegacyId(id: String): AlphaPicsCapability? = byLegacyId[id]
    fun forEditorTool(id: String): AlphaPicsCapability = staticCapabilities.first {
        it.kind == CapabilityKind.LOCAL_EDITOR && it.route == CapabilityRoute.Navigate(AlphaPicsDestination.Editor(id))
    }
}
