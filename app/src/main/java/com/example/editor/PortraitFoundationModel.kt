package com.example.editor

import androidx.compose.runtime.Immutable

enum class FaceReshapeControl(val label: String) {
    SLIM("Slim"), JAW("Jaw"), CHIN("Chin"), PLUMP("Plump"), EYES("Eye size"),
    NOSE("Nose width"), MOUTH("Mouth width"), VERTICAL("Vertical"), HORIZONTAL("Horizontal"), ROTATE("Rotate")
}

/** Bounded manual 2D displacement, never described as 3D face reconstruction. */
@Immutable
data class FaceReshape(
    val slim: Float = 0f, val jaw: Float = 0f, val chin: Float = 0f, val plump: Float = 0f,
    val eyes: Float = 0f, val nose: Float = 0f, val mouth: Float = 0f,
    val vertical: Float = 0f, val horizontal: Float = 0f, val rotate: Float = 0f
) {
    val isNeutral get() = this == FaceReshape()
    operator fun get(control: FaceReshapeControl): Float = when (control) {
        FaceReshapeControl.SLIM -> slim; FaceReshapeControl.JAW -> jaw; FaceReshapeControl.CHIN -> chin
        FaceReshapeControl.PLUMP -> plump; FaceReshapeControl.EYES -> eyes; FaceReshapeControl.NOSE -> nose
        FaceReshapeControl.MOUTH -> mouth; FaceReshapeControl.VERTICAL -> vertical
        FaceReshapeControl.HORIZONTAL -> horizontal; FaceReshapeControl.ROTATE -> rotate
    }
    fun update(control: FaceReshapeControl, value: Float): FaceReshape {
        val v = if (value.isFinite()) value.coerceIn(-100f, 100f) else 0f
        return when (control) {
            FaceReshapeControl.SLIM -> copy(slim = v); FaceReshapeControl.JAW -> copy(jaw = v)
            FaceReshapeControl.CHIN -> copy(chin = v); FaceReshapeControl.PLUMP -> copy(plump = v)
            FaceReshapeControl.EYES -> copy(eyes = v); FaceReshapeControl.NOSE -> copy(nose = v)
            FaceReshapeControl.MOUTH -> copy(mouth = v); FaceReshapeControl.VERTICAL -> copy(vertical = v)
            FaceReshapeControl.HORIZONTAL -> copy(horizontal = v); FaceReshapeControl.ROTATE -> copy(rotate = v)
        }
    }
    fun sanitized() = FaceReshapeControl.entries.fold(this) { result, control -> result.update(control, this[control]) }
}

enum class BeautyControl(val label: String) { MATTE("Matte"), TEXTURE("Texture"), GLOW("Glow"), VIBRANCE("Vibrance"), CONCEAL("Conceal") }
@Immutable
data class BeautyAdjustments(
    val matte: Float = 0f, val texture: Float = 0f, val glow: Float = 0f,
    val vibrance: Float = 0f, val conceal: Float = 0f
) {
    val isNeutral get() = this == BeautyAdjustments()
    operator fun get(control: BeautyControl) = when (control) {
        BeautyControl.MATTE -> matte; BeautyControl.TEXTURE -> texture; BeautyControl.GLOW -> glow
        BeautyControl.VIBRANCE -> vibrance; BeautyControl.CONCEAL -> conceal
    }
    fun update(control: BeautyControl, value: Float): BeautyAdjustments {
        val v = if (value.isFinite()) value.coerceIn(0f, 100f) else 0f
        return when (control) {
            BeautyControl.MATTE -> copy(matte = v); BeautyControl.TEXTURE -> copy(texture = v)
            BeautyControl.GLOW -> copy(glow = v); BeautyControl.VIBRANCE -> copy(vibrance = v)
            BeautyControl.CONCEAL -> copy(conceal = v)
        }
    }
    fun sanitized() = BeautyControl.entries.fold(this) { result, control -> result.update(control, this[control]) }
}

@Immutable
data class MakeupAdjustments(
    val strength: Float = 100f, val foundationTone: Int = 0, val foundation: Float = 0f,
    val blushStyle: Int = 0, val blush: Float = 0f, val lipColor: Int = 0, val lip: Float = 0f,
    val contour: Float = 0f, val highlight: Float = 0f
) {
    val isNeutral get() = strength == 0f || (foundation == 0f && blush == 0f && lip == 0f && contour == 0f && highlight == 0f)

    /** Keep the visible result when leaving a look's master gain for individual controls. */
    fun forIndividualEditing(): MakeupAdjustments {
        val safe = sanitized()
        val gain = safe.strength / 100f
        return safe.copy(strength = 100f, foundation = safe.foundation * gain,
            blush = safe.blush * gain, lip = safe.lip * gain,
            contour = safe.contour * gain, highlight = safe.highlight * gain)
    }

    fun sanitized(): MakeupAdjustments {
        fun safe(v: Float) = if (v.isFinite()) v.coerceIn(0f, 100f) else 0f
        return copy(strength = safe(strength), foundation = safe(foundation), blush = safe(blush), lip = safe(lip),
            contour = safe(contour), highlight = safe(highlight), foundationTone = foundationTone.coerceIn(0, 4),
            blushStyle = blushStyle.coerceIn(0, 11), lipColor = lipColor.coerceIn(0, 52))
    }
}

data class MakeupSwatch(val name: String, val argb: Int)
data class MakeupLook(val id: String, val label: String, val adjustments: MakeupAdjustments)

/** Original color recipes and normalized local masks. No downloaded cosmetics, assets or models. */
object PortraitMakeupCatalog {
    val foundations = listOf(MakeupSwatch("Light", 0xFFF4D8BE.toInt()), MakeupSwatch("Pink", 0xFFEAC2B5.toInt()),
        MakeupSwatch("Warm", 0xFFD3A581.toInt()), MakeupSwatch("Camel", 0xFFAC7954.toInt()), MakeupSwatch("Dark", 0xFF6C4535.toInt()))
    val blushStyles = listOf("Dewy", "Glowing", "Corner", "Sculpt", "Igari", "Bunny", "Nose natural", "Lovely",
        "Angled", "Lifted", "Sun kissed", "Basic")
    private val lipNames = listOf("Daily", "Idol", "Roselle", "Ballerina", "Truffle", "Midnight", "Melt", "Twilight",
        "Misty", "Clean Girl", "Vampire", "Maple", "Lilac Glow", "Pure Dew", "Nude Liner", "Icy Pink", "Deep Wine",
        "Upper Glow", "Dusty Jelly", "Peony", "Peach", "Soft", "Apricot", "Gerbera", "Mauve", "Coral", "Vanilla",
        "Nude Pink", "Plum", "Brick", "Brick Red", "Red", "Red 2", "Berry", "Ruby", "Chili", "Nude", "Nude 2",
        "Cocoa", "Pink", "Orange", "Pink 2", "Flower", "Mellow", "Fig", "Brick 2", "Dusty Rose", "Wine",
        "Rose Nude", "Toast", "Rose", "Orange 2", "Pink 3")
    private val lipRgb = listOf(0xB15E68,0xE43668,0xB92E56,0xD878A0,0x784C43,0x452333,0xC95E51,0x804E70,
        0xAE7C8B,0xB98075,0x630F27,0x9D3C22,0xBA74AC,0xDD938E,0x93685C,0xEF99BE,0x621932,
        0xEF897C,0xAE5F77,0xD45C7C,0xEA956F,0xC99090,0xECA278,0xED6C72,0x99576F,0xEB796A,0xDBB194,
        0xC47F89,0x723353,0xAC4939,0xBC382E,0xD21D34,0xB92723,0x9F2857,0xB91249,0xBC372A,
        0xAE7C68,0xCB947B,0x765243,0xDC618F,0xE86739,0xE04588,0xCB4281,0xC57E66,0x93455B,
        0x954732,0xB57683,0x70233F,0xB8847B,0xA3664D,0xC7516C,0xCF662C,0xC44E82)
    val lips = lipNames.zip(lipRgb) { name, rgb -> MakeupSwatch(name, rgb or (0xff shl 24)) }
    val looks = listOf("Everyday", "Rose", "Bronze", "Evening", "Editorial").flatMapIndexed { family, title ->
        (0 until 10).map { i -> MakeupLook("makeup-$family-$i", "$title ${i+1}", MakeupAdjustments(
            foundationTone = family, foundation = 12f + i * 2f, blushStyle = (family * 2 + i) % 12,
            blush = 15f + i * 3f, lipColor = family * 10 + i, lip = 28f + i * 5f,
            contour = family * 5f + i * 2f, highlight = 8f + i * 3f)) }
    }
}
