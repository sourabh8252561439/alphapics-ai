package com.example.editor

data class FilterFamily(val id: String, val label: String, val recipe: FilterPreset)

/** Original editorial recipes. Stable IDs, shared production math, no network/LUT downloads. */
object PremiumFilterCatalog {
    private fun recipe(
        exposure: Float = 0f, contrast: Float = 0f, saturation: Float = 0f,
        warmth: Float = 0f, tint: Float = 0f, shadows: Float = 0f,
        highlights: Float = 0f, gamma: Float = 0f, fade: Float = 0f,
        grain: Float = 0f, vignette: Float = 0f, blur: Float = 0f,
        shadowHue: Float = 220f, shadowTint: Float = 0f,
        highlightHue: Float = 42f, highlightTint: Float = 0f
    ) = FilterPreset("", "", exposure, contrast, saturation, warmth, tint,
        highlights = highlights, shadows = shadows, gamma = gamma,
        toning = SplitToneAdjustments(shadowHue, shadowTint, highlightHue, highlightTint),
        effects = EffectAdjustments(fade = fade, grain = grain, vignette = vignette, gaussianBlur = blur))

    val families = listOf(
        FilterFamily("pure", "Pure", recipe(exposure=2f, contrast=5f, highlights=-15f)),
        FilterFamily("lovely", "Lovely", recipe(exposure=7f, contrast=-12f, tint=9f, warmth=6f, gamma=8f)),
        FilterFamily("digital", "Digital", recipe(contrast=32f, saturation=12f, warmth=-16f, shadows=-10f)),
        FilterFamily("winter", "New Winter", recipe(exposure=8f, saturation=-25f, warmth=-35f, shadowTint=24f)),
        FilterFamily("hot", "Hot", recipe(contrast=20f, saturation=22f, warmth=32f, tint=6f, shadows=-14f)),
        FilterFamily("phone", "Phone", recipe(exposure=5f, contrast=16f, saturation=18f, highlights=-30f, shadows=20f)),
        FilterFamily("trend", "Trend", recipe(contrast=15f, saturation=-18f, shadowHue=190f, shadowTint=45f, highlightTint=25f)),
        FilterFamily("daily", "Daily", recipe(exposure=3f, saturation=7f, shadows=14f, highlights=-12f)),
        FilterFamily("film", "Film", recipe(contrast=-4f, saturation=-18f, warmth=14f, fade=17f, grain=18f)),
        FilterFamily("natural", "Natural", recipe(contrast=3f, saturation=-7f, warmth=3f, highlights=-22f)),
        FilterFamily("personal", "Personal Color", recipe(tint=12f, saturation=18f, shadowHue=280f, shadowTint=16f)),
        FilterFamily("nineties", "90’s", recipe(contrast=20f, saturation=-20f, warmth=14f, tint=-12f, grain=30f)),
        FilterFamily("retro", "Retro", recipe(contrast=-15f, saturation=-32f, warmth=30f, fade=25f, grain=12f)),
        FilterFamily("35mm", "35mm", recipe(contrast=12f, warmth=10f, grain=28f, vignette=24f, highlights=-20f)),
        FilterFamily("vivid", "Vivid", recipe(contrast=24f, saturation=45f, highlights=-12f)),
        FilterFamily("soft", "Soft", recipe(contrast=-28f, gamma=10f, highlights=-18f, saturation=-12f)),
        FilterFamily("calm", "Calm", recipe(contrast=-16f, saturation=-42f, warmth=-9f, gamma=6f)),
        FilterFamily("artistic", "Artistic", recipe(contrast=30f, shadowHue=290f, shadowTint=65f, highlightHue=85f, highlightTint=48f)),
        FilterFamily("dreamy", "Dreamy", recipe(exposure=8f, contrast=-20f, tint=15f, fade=12f, highlightHue=300f, highlightTint=24f)),
        FilterFamily("trip", "Trip", recipe(exposure=4f, contrast=15f, saturation=26f, warmth=8f, shadows=16f)),
        FilterFamily("food", "Food", recipe(exposure=6f, contrast=14f, saturation=28f, warmth=18f, tint=3f)),
        FilterFamily("bw", "B&W", recipe(contrast=18f, saturation=-100f, highlights=-10f)),
        FilterFamily("bright", "Bright", recipe(exposure=14f, shadows=20f, highlights=-28f, gamma=9f)),
        FilterFamily("selfie", "Selfie", recipe(exposure=7f, contrast=-9f, warmth=7f, tint=4f, highlights=-18f)),
        FilterFamily("spring", "Spring", recipe(exposure=6f, saturation=18f, tint=6f, highlightHue=95f, highlightTint=20f)),
        FilterFamily("simple", "Simple", recipe(contrast=6f, saturation=-12f, shadows=8f)),
        FilterFamily("fx", "FX", recipe(contrast=35f, saturation=-22f, shadowHue=180f, shadowTint=75f, highlightHue=325f, highlightTint=60f)),
        FilterFamily("blur", "Blur", recipe(contrast=-6f, blur=18f)),
        FilterFamily("colors", "Colors", recipe(saturation=38f, shadowHue=260f, shadowTint=40f, highlightHue=20f, highlightTint=30f)),
        FilterFamily("digicam", "Digicam", recipe(contrast=28f, warmth=-12f, tint=-5f, grain=15f, highlights=15f)),
        FilterFamily("magic", "Magic", recipe(contrast=8f, shadowHue=270f, shadowTint=65f, highlightHue=175f, highlightTint=45f)),
        FilterFamily("paper", "Paper", recipe(contrast=-20f, saturation=-65f, warmth=18f, fade=32f, grain=24f)),
        FilterFamily("summer", "Summer", recipe(exposure=8f, warmth=26f, saturation=18f, highlightTint=28f)),
        FilterFamily("autumn", "Autumn", recipe(exposure=-3f, contrast=13f, warmth=34f, saturation=-18f, shadowHue=25f, shadowTint=25f))
    )

    private val variants = listOf(
        "First" to recipe(exposure=6f, contrast=4f, saturation=3f, warmth=-6f),
        "Velvet" to recipe(exposure=-10f, contrast=-20f, saturation=-15f, gamma=12f),
        "Quartz" to recipe(exposure=3f, contrast=24f, saturation=8f, warmth=-18f),
        "Amber" to recipe(exposure=8f, contrast=8f, saturation=18f, warmth=30f, highlightTint=28f),
        "Midnight" to recipe(exposure=-24f, contrast=26f, saturation=-35f, warmth=-22f, shadowTint=30f),
        "Lift" to recipe(exposure=16f, contrast=-12f, saturation=-20f, highlights=-20f, gamma=18f),
        "Pop" to recipe(exposure=4f, contrast=20f, saturation=48f, tint=4f),
        "Muted" to recipe(exposure=-4f, contrast=-8f, saturation=-65f, warmth=10f),
        "Silver" to recipe(contrast=36f, saturation=-90f, warmth=-4f, gamma=-8f),
        "Glow" to recipe(exposure=12f, contrast=-24f, saturation=16f, warmth=16f, gamma=22f)
    )

    val presets: List<FilterPreset> = families.flatMap { family ->
        variants.mapIndexed { index, (name, variant) ->
            val base = family.recipe
            fun add(a: Float, b: Float) = (a+b).coerceIn(-100f,100f)
            base.copy(id="p-${family.id}-${index+1}", label=name, familyId=family.id,
                exposure=add(base.exposure,variant.exposure), contrast=add(base.contrast,variant.contrast),
                saturation=if(family.id=="bw") -100f else add(base.saturation,variant.saturation),
                warmth=add(base.warmth,variant.warmth), tint=add(base.tint,variant.tint),
                highlights=add(base.highlights,variant.highlights), shadows=add(base.shadows,variant.shadows),
                gamma=add(base.gamma,variant.gamma),
                toning=if(family.id=="bw") SplitToneAdjustments() else base.toning.copy(
                    shadowSaturation=add(base.toning.shadowSaturation,variant.toning.shadowSaturation),
                    highlightSaturation=add(base.toning.highlightSaturation,variant.toning.highlightSaturation)),
                effects=if(family.id=="blur") base.effects.copy(gaussianBlur=10f+index*8f) else base.effects)
        }
    }

    fun effects(state: EditorState): EffectAdjustments {
        val preset = FilterPresetCatalog.find(state.filter.presetId).effects
        val weight = state.filter.intensity.coerceIn(0f,100f)/100f
        val own = state.effects
        return own.copy(vignette=own.vignette+preset.vignette*weight, grain=own.grain+preset.grain*weight,
            fade=own.fade+preset.fade*weight, gaussianBlur=own.gaussianBlur+preset.gaussianBlur*weight,
            focusBlur=own.focusBlur+preset.focusBlur*weight, radialBlur=own.radialBlur+preset.radialBlur*weight)
    }
}
