package com.example.editor

data class BackgroundSwatch(val name: String, val argb: Long)

/** Original offline palette; stable names double as accessible selection labels. */
object EditorBackgroundPalette {
    val swatches = listOf(
        "Paper" to 0xFFF2F4F8, "Ink" to 0xFF10141D, "Deep blue" to 0xFF143A66,
        "Aubergine" to 0xFF4A2D67, "Mist" to 0xFFD8E7F5,
        "White" to 0xFFFFFFFF, "Black" to 0xFF000000, "Graphite" to 0xFF343A40,
        "Stone" to 0xFF8C939B, "Silver" to 0xFFCFD4D9,
        "Ivory" to 0xFFFFF8E7, "Oat" to 0xFFE8DCC5, "Sand" to 0xFFC8AC85,
        "Clay" to 0xFF96765C, "Espresso" to 0xFF49352C,
        "Blush" to 0xFFFFE0E8, "Rose" to 0xFFF2A6BD, "Berry" to 0xFFC95B81,
        "Burgundy" to 0xFF862E51, "Wine" to 0xFF4C2038,
        "Peach" to 0xFFFFD4B8, "Apricot" to 0xFFF6A76A, "Coral" to 0xFFED7456,
        "Terracotta" to 0xFFB95137, "Rust" to 0xFF813B29,
        "Lemon" to 0xFFFFF3AC, "Honey" to 0xFFFFD66D, "Amber" to 0xFFE8AD38,
        "Ochre" to 0xFFB58125, "Olive" to 0xFF66613B,
        "Mint" to 0xFFD4F3DF, "Sage" to 0xFFA5C9B2, "Jade" to 0xFF4AA984,
        "Forest" to 0xFF28604A, "Pine" to 0xFF173C32,
        "Ice" to 0xFFD9F6F7, "Aqua" to 0xFF9BDDE0, "Teal" to 0xFF40ADB6,
        "Lagoon" to 0xFF207586, "Ocean" to 0xFF164352,
        "Sky" to 0xFFD6E6FF, "Cornflower" to 0xFF91B5F3, "Cobalt" to 0xFF3973D9,
        "Sapphire" to 0xFF24529E, "Midnight" to 0xFF172745,
        "Lilac" to 0xFFE9DFFA, "Lavender" to 0xFFBCA4E0, "Iris" to 0xFF8D6BB8,
        "Violet" to 0xFF684794, "Plum" to 0xFF3D2C51
    ).map { (name, argb) -> BackgroundSwatch(name, argb) }
}
