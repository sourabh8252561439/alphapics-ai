package com.example.discovery

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.example.R

/** Planned AI samples and genuine color looks have explicitly separate execution contracts. */
@Immutable
data class DiscoveryCard(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    @DrawableRes val imageRes: Int,
    val imageDescription: String,
    val executionMode: TemplateExecutionMode,
    val outcome: String,
    val photoGuidance: String = "Choose a clear photo of one person.",
    val requiredPhotoCount: Int = 1,
    val presetId: String? = null,
) {
    init {
        require((executionMode == TemplateExecutionMode.LOCAL_COLOR_LOOK) == !presetId.isNullOrBlank()) {
            "Only a genuine local color look may carry a filter preset"
        }
        require(executionMode == TemplateExecutionMode.LOCAL_COLOR_LOOK || presetId == null)
        require(requiredPhotoCount in 1..2)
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
        description: String) = DiscoveryCard(
        id, title, "AI template · Coming soon", category, image, description,
        executionMode = TemplateExecutionMode.CLOUD_AI_IMAGE,
        outcome = when (category) {
            "professional" -> "Create a polished professional portrait."
            "fashion" -> "Transform your photo into an editorial fashion style."
            "wedding" -> "Reimagine your portrait in an elegant wedding style."
            "couples" -> "Bring two portraits together in a romantic scene."
            "pets" -> "Reimagine your pet in a warm, storybook portrait."
            "travel" -> "Reimagine your photo in a memorable travel setting."
            "celebrations" -> "Create a portrait with a celebratory glow."
            "graduation" -> "Celebrate your next chapter with a graduation portrait."
            "fitness" -> "Create an energetic fitness portrait."
            "creative" -> "Reimagine your portrait in a creative scene."
            else -> "Create a relaxed, beautifully styled everyday portrait."
        },
        photoGuidance = when (category) {
            "couples" -> "Choose two clear photos, one for each person."
            "pets" -> "Choose a clear photo of your pet."
            else -> "Choose a clear photo of one person."
        },
        requiredPhotoCount = if (category == "couples") 2 else 1
    )

    /** Exactly the 29 supplied photos. Historical mapping recipes are not AI execution routes. */
    val cards: List<DiscoveryCard> = listOf(
        card("founder_frame", "Founder", "professional", R.drawable.curated_founder_frame, "Smiling man in a navy blazer in a bright office"),
        card("executive_poise", "Poise", "professional", R.drawable.curated_executive_poise, "Woman in a navy suit against a soft studio background"),
        card("london_edit", "London Edit", "fashion", R.drawable.curated_london_edit, "Woman in a camel coat on a London street"),
        card("city_arrival", "Arrival", "fashion", R.drawable.curated_city_arrival, "Man in a blue blazer outside a grand hotel"),
        card("emerald_evening", "Emerald", "fashion", R.drawable.curated_emerald_evening, "Woman in an emerald evening dress in a bright lounge"),
        card("candlelight_celebration", "Make a Wish", "celebrations", R.drawable.curated_candlelight_celebration, "Man holding a candlelit birthday cake beneath balloons"),
        card("golden_together", "Golden Together", "couples", R.drawable.curated_golden_together, "Couple embracing outdoors in warm sunlight"),
        card("little_world", "Little World", "creative", R.drawable.curated_little_world, "Woman in pink standing among miniature town buildings"),
        card("midnight_lounge", "Midnight", "fashion", R.drawable.curated_midnight_lounge, "Woman in a navy embroidered dress in a warmly lit lounge"),
        card("birthday_glow", "Birthday Glow", "celebrations", R.drawable.curated_birthday_glow, "Woman holding a birthday cake with pink and gold balloons"),
        card("garden_romance", "Garden Romance", "couples", R.drawable.curated_garden_romance, "Couple embracing under garden lights at sunset"),
        card("fitness_focus", "In Motion", "fitness", R.drawable.curated_fitness_focus, "Woman in blue activewear beside gym equipment"),
        card("crimson_vows", "Crimson Vows", "wedding", R.drawable.curated_crimson_vows, "Bride in a red and gold outfit beneath wedding flowers"),
        card("care_confidence", "Care & Confidence", "professional", R.drawable.curated_care_confidence, "Doctor in a white coat with a stethoscope in a bright corridor"),
        card("royal_promise", "Royal Promise", "wedding", R.drawable.curated_royal_promise, "Groom in blue and gold ceremonial attire"),
        card("sea_breeze", "Sea Breeze", "travel", R.drawable.curated_sea_breeze, "Woman in a white dress walking by a palm-lined beach"),
        card("golden_paws", "Golden Paws", "pets", R.drawable.curated_golden_paws, "Golden puppy sitting on a soft blanket in a garden"),
        card("next_chapter", "Next Chapter", "graduation", R.drawable.curated_next_chapter, "Graduate holding a diploma outside a college building"),
        card("festival_glow", "Festival Glow", "celebrations", R.drawable.curated_festival_glow, "Woman in blue and gold holding a lamp among festive flowers"),
        card("departures", "Departures", "travel", R.drawable.curated_departures, "Woman with a suitcase in an airport terminal"),
        card("little_joy", "Little Joy", "lifestyle", R.drawable.curated_little_joy, "Smiling child in a cream cardigan seated at home"),
        card("quiet_authority", "Quiet Authority", "professional", R.drawable.curated_quiet_authority, "Woman holding a book and glasses in a library"),
        card("studio_soul", "Studio Soul", "creative", R.drawable.curated_studio_soul, "Recording artist beside a studio microphone"),
        card("off_duty", "Off Duty", "lifestyle", R.drawable.curated_off_duty, "Young man in an olive overshirt at a cafe"),
        card("after_dark", "After Dark", "fashion", R.drawable.curated_after_dark, "Woman in a beaded emerald dress at an evening reception"),
        card("slow_sunday", "Slow Sunday", "lifestyle", R.drawable.curated_slow_sunday, "Person in a green sweater holding a warm drink at home"),
        card("chefs_table", "Chef's Table", "professional", R.drawable.curated_chefs_table, "Chef in a white jacket and navy apron in a kitchen"),
        card("on_duty", "On Duty", "professional", R.drawable.curated_on_duty, "Uniformed man in a glass-fronted lobby"),
        card("the_executive", "The Executive", "professional", R.drawable.curated_the_executive, "Man in a navy suit holding a portfolio against a grey backdrop")
    )
    private val cardsById = cards.associateBy(DiscoveryCard::id)

    val sections: List<DiscoverySection> = listOf(
        Triple("professional", "Professional", "Make your first impression count."),
        Triple("fashion", "Fashion Elite", "Statement style. Considered color."),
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

    val trending = DiscoverySection("trending", "Trending", "AI styles to explore · Generation coming soon.",
        listOf("emerald_evening", "city_arrival", "crimson_vows", "sea_breeze", "golden_paws",
            "studio_soul", "garden_romance", "next_chapter").map { cardsById.getValue(it) })
    val portraitSections = listOf("professional", "fashion", "wedding", "couples", "celebrations", "graduation")
        .map { id -> sections.first { it.id == id } }

    val localColorLook = DiscoveryCard(
        "natural_color", "Natural color", "Color & tone only", "color-looks",
        R.drawable.alphapics_studio_portrait, "Portrait used to preview a color look",
        executionMode = TemplateExecutionMode.LOCAL_COLOR_LOOK,
        outcome = "Refine color and tone on your own photo.", presetId = "natural"
    )

    fun findCard(id: String): DiscoveryCard? = cardsById[id] ?: localColorLook.takeIf { it.id == id }
    fun findSection(id: String): DiscoverySection? =
        if (id == trending.id) trending else sections.firstOrNull { it.id == id }
}
