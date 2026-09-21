package com.example.discovery

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.example.R
import com.example.ui.alphapics.navigation.AlphaPicsFeature

/** Curated inspiration, not a generated result or a promise to recreate people or scenes. */
@Immutable
data class DiscoveryCard(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    @DrawableRes val imageRes: Int,
    val imageDescription: String,
    val presetId: String? = null,
    val feature: AlphaPicsFeature? = null
) {
    init {
        require((presetId != null) xor (feature != null)) {
            "A discovery card must point to one preset or one working feature"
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

object DiscoveryCatalog {
    private fun card(id: String, title: String, category: String, @DrawableRes image: Int,
        preset: String, description: String) = DiscoveryCard(
        id, title, "Photo inspiration", category, image, description, presetId = preset
    )

    /** Exactly the 29 supplied photos; recipe IDs retain the existing engine/history contract. */
    val cards: List<DiscoveryCard> = listOf(
        card("founder_frame", "Founder", "professional", R.drawable.curated_founder_frame, "p-film-1", "Smiling man in a navy blazer in a bright office"),
        card("executive_poise", "Poise", "professional", R.drawable.curated_executive_poise, "p-selfie-1", "Woman in a navy suit against a soft studio background"),
        card("london_edit", "London Edit", "fashion", R.drawable.curated_london_edit, "p-film-2", "Woman in a camel coat on a London street"),
        card("city_arrival", "Arrival", "fashion", R.drawable.curated_city_arrival, "p-film-3", "Man in a blue blazer outside a grand hotel"),
        card("emerald_evening", "Emerald", "fashion", R.drawable.curated_emerald_evening, "p-selfie-2", "Woman in an emerald evening dress in a bright lounge"),
        card("candlelight_celebration", "Make a Wish", "celebrations", R.drawable.curated_candlelight_celebration, "p-film-4", "Man holding a candlelit birthday cake beneath balloons"),
        card("golden_together", "Golden Together", "couples", R.drawable.curated_golden_together, "p-spring-1", "Couple embracing outdoors in warm sunlight"),
        card("little_world", "Little World", "creative", R.drawable.curated_little_world, "p-artistic-1", "Woman in pink standing among miniature town buildings"),
        card("midnight_lounge", "Midnight", "fashion", R.drawable.curated_midnight_lounge, "p-film-5", "Woman in a navy embroidered dress in a warmly lit lounge"),
        card("birthday_glow", "Birthday Glow", "celebrations", R.drawable.curated_birthday_glow, "p-spring-2", "Woman holding a birthday cake with pink and gold balloons"),
        card("garden_romance", "Garden Romance", "couples", R.drawable.curated_garden_romance, "p-spring-3", "Couple embracing under garden lights at sunset"),
        card("fitness_focus", "In Motion", "fitness", R.drawable.curated_fitness_focus, "p-film-6", "Woman in blue activewear beside gym equipment"),
        card("crimson_vows", "Crimson Vows", "wedding", R.drawable.curated_crimson_vows, "p-selfie-3", "Bride in a red and gold outfit beneath wedding flowers"),
        card("care_confidence", "Care & Confidence", "professional", R.drawable.curated_care_confidence, "p-selfie-4", "Doctor in a white coat with a stethoscope in a bright corridor"),
        card("royal_promise", "Royal Promise", "wedding", R.drawable.curated_royal_promise, "p-film-7", "Groom in blue and gold ceremonial attire"),
        card("sea_breeze", "Sea Breeze", "travel", R.drawable.curated_sea_breeze, "p-trip-1", "Woman in a white dress walking by a palm-lined beach"),
        card("golden_paws", "Golden Paws", "pets", R.drawable.curated_golden_paws, "p-spring-4", "Golden puppy sitting on a soft blanket in a garden"),
        card("next_chapter", "Next Chapter", "graduation", R.drawable.curated_next_chapter, "p-film-8", "Graduate holding a diploma outside a college building"),
        card("festival_glow", "Festival Glow", "celebrations", R.drawable.curated_festival_glow, "p-spring-5", "Woman in blue and gold holding a lamp among festive flowers"),
        card("departures", "Departures", "travel", R.drawable.curated_departures, "p-trip-2", "Woman with a suitcase in an airport terminal"),
        card("little_joy", "Little Joy", "lifestyle", R.drawable.curated_little_joy, "p-spring-6", "Smiling child in a cream cardigan seated at home"),
        card("quiet_authority", "Quiet Authority", "professional", R.drawable.curated_quiet_authority, "p-film-9", "Woman holding a book and glasses in a library"),
        card("studio_soul", "Studio Soul", "creative", R.drawable.curated_studio_soul, "p-artistic-2", "Recording artist beside a studio microphone"),
        card("off_duty", "Off Duty", "lifestyle", R.drawable.curated_off_duty, "p-film-10", "Young man in an olive overshirt at a cafe"),
        card("after_dark", "After Dark", "fashion", R.drawable.curated_after_dark, "p-selfie-5", "Woman in a beaded emerald dress at an evening reception"),
        card("slow_sunday", "Slow Sunday", "lifestyle", R.drawable.curated_slow_sunday, "p-spring-7", "Person in a green sweater holding a warm drink at home"),
        card("chefs_table", "Chef's Table", "professional", R.drawable.curated_chefs_table, "p-selfie-6", "Chef in a white jacket and navy apron in a kitchen"),
        card("on_duty", "On Duty", "professional", R.drawable.curated_on_duty, "p-selfie-7", "Uniformed man in a glass-fronted lobby"),
        card("the_executive", "The Executive", "professional", R.drawable.curated_the_executive, "p-selfie-8", "Man in a navy suit holding a portfolio against a grey backdrop")
    )
    private val cardsById = cards.associateBy(DiscoveryCard::id)

    val sections: List<DiscoverySection> = listOf(
        Triple("fashion", "Fashion Elite", "Statement style. Considered color."),
        Triple("professional", "Professional", "Make your first impression count."),
        Triple("wedding", "Wedding", "Every detail, every promise."),
        Triple("celebrations", "Celebrations", "Keep the feeling of the moment."),
        Triple("couples", "Couples", "Better together."),
        Triple("travel", "Travel", "Bring the journey home."),
        Triple("lifestyle", "Lifestyle", "Find beauty in the everyday."),
        Triple("fitness", "Fitness", "Energy in every frame."),
        Triple("pets", "Pets", "Small moments. Big personality."),
        Triple("creative", "Creative", "A different point of view."),
        Triple("graduation", "Graduation", "Here's to what's next.")
    ).map { (id, title, description) ->
        DiscoverySection(id, title, description, cards.filter { it.category == id })
    }

    val trending = DiscoverySection("trending", "Trending", "Our current edit of photo inspiration.",
        listOf("emerald_evening", "city_arrival", "crimson_vows", "sea_breeze", "golden_paws",
            "studio_soul", "garden_romance", "next_chapter").map { cardsById.getValue(it) })
    val portraitSections = listOf("professional", "fashion", "wedding", "couples", "celebrations", "graduation")
        .map { id -> sections.first { it.id == id } }

    fun findCard(id: String): DiscoveryCard? = cardsById[id]
    fun findSection(id: String): DiscoverySection? =
        if (id == trending.id) trending else sections.firstOrNull { it.id == id }
}
