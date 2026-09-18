package com.example.discovery

import androidx.compose.runtime.Immutable
import com.example.editor.FilterPresetCatalog
import com.example.ui.alphapics.navigation.AlphaPicsFeature

/**
 * A local, deterministic discovery card. Exactly one of [presetId] or [feature] is set so every
 * card has a real action and can never silently become a decorative placeholder.
 */
@Immutable
data class DiscoveryCard(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val presetId: String? = null,
    val feature: AlphaPicsFeature? = null
) {
    init {
        require((presetId != null) xor (feature != null)) {
            "A discovery card must point to one local preset or one working feature"
        }
    }
}

@Immutable
data class DiscoverySection(
    val id: String,
    val title: String,
    val description: String,
    val cards: List<DiscoveryCard>
)

/**
 * Original AlphaPics editorial entry points backed by the existing local filter recipes. The
 * catalog is deliberately data-driven: adding a look does not require another bespoke screen.
 */
object DiscoveryCatalog {
    private fun presetCards(
        sectionId: String,
        familyId: String,
        categoryLabel: String
    ): List<DiscoveryCard> = (1..10).map { index ->
        val presetId = "p-$familyId-$index"
        val preset = FilterPresetCatalog.find(presetId)
        DiscoveryCard(
            id = "${sectionId}_$index",
            title = "$categoryLabel ${index.toString().padStart(2, '0')}",
            subtitle = "${preset.label} · local look",
            category = sectionId,
            presetId = preset.id
        )
    }

    val sections: List<DiscoverySection> = listOf(
        DiscoverySection(
            id = "editorial",
            title = "Editorial looks",
            description = "Quietly cinematic grades for everyday photos.",
            cards = presetCards("editorial", "film", "Editorial")
        ),
        DiscoverySection(
            id = "portrait",
            title = "Portrait finish",
            description = "Natural light and skin-friendly color for people photos.",
            cards = presetCards("portrait", "selfie", "People")
        ),
        DiscoverySection(
            id = "travel",
            title = "Travel light",
            description = "Clear skies, warm streets and balanced landscape color.",
            cards = presetCards("travel", "trip", "Travel")
        ),
        DiscoverySection(
            id = "seasonal",
            title = "Seasonal color",
            description = "Fresh spring light through deep autumn warmth.",
            cards = presetCards("seasonal", "spring", "Season")
        ),
        DiscoverySection(
            id = "monochrome",
            title = "Monochrome",
            description = "Intentional black-and-white contrast with room to tune.",
            cards = presetCards("monochrome", "bw", "Mono")
        ),
        DiscoverySection(
            id = "artistic",
            title = "Artistic color",
            description = "Expressive local grades for a more authored frame.",
            cards = presetCards("artistic", "artistic", "Art")
        )
    )

    private val cardsById = sections.flatMap { it.cards }.associateBy(DiscoveryCard::id)

    fun findCard(id: String): DiscoveryCard? = cardsById[id]
}
