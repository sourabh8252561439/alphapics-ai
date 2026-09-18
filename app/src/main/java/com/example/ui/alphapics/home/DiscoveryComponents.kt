package com.example.ui.alphapics.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.discovery.DiscoveryCard
import com.example.discovery.DiscoverySection
import com.example.editor.FilterPresetCatalog
import com.example.ui.alphapics.components.AlphaPicsGlyph
import com.example.ui.alphapics.navigation.AlphaPicsFeature
import com.example.ui.alphapics.navigation.AlphaPicsIcon
import kotlinx.coroutines.delay

@Immutable
internal enum class HomeDiscoveryTab(val id: String, val label: String, val icon: AlphaPicsIcon) {
    HOME("home", "Home", AlphaPicsIcon.EDIT),
    LOOKS("looks", "Looks", AlphaPicsIcon.ENHANCE),
    PORTRAIT("portrait", "Portrait", AlphaPicsIcon.FACE),
    TOOLS("tools", "Tools", AlphaPicsIcon.RESIZE)
}

@Composable
internal fun HomeDiscoveryNavigation(
    selected: HomeDiscoveryTab,
    onSelected: (HomeDiscoveryTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xFF080A0F),
        tonalElevation = 0.dp,
        shadowElevation = 8.dp
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            HomeDiscoveryTab.entries.forEach { tab ->
                val active = tab == selected
                Column(
                    Modifier.width(76.dp).clip(RoundedCornerShape(14.dp))
                        .clickable(role = Role.Tab, onClick = { onSelected(tab) })
                        .testTag("discovery_nav_${tab.id}")
                        .padding(vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    AlphaPicsGlyph(
                        icon = tab.icon,
                        accent = if (active) Color(0xFF76A9FF) else Color(0xFF748096),
                        size = 22.dp
                    )
                    Text(
                        tab.label,
                        color = if (active) Color.White else Color(0xFF8792A7),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
internal fun DiscoverySectionRail(
    section: DiscoverySection,
    onTry: (DiscoveryCard) -> Unit,
    onSeeMore: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(section.title, color = Color.White, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold)
                Text(section.description, color = Color(0xFF8995AA), style = MaterialTheme.typography.bodySmall,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            TextButton(
                onClick = { onSeeMore(section.id) },
                modifier = Modifier.testTag("see_more_${section.id}"),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) { Text("See more", color = Color(0xFF78A8FF), fontSize = 12.sp) }
        }
        LazyRow(
            contentPadding = PaddingValues(end = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth().testTag("discovery_rail_${section.id}")
        ) {
            items(section.cards.take(10), key = DiscoveryCard::id) { card ->
                DiscoveryTemplateCard(card, onClick = { onTry(card) })
            }
        }
    }
}

@Composable
internal fun DiscoveryTemplateCard(card: DiscoveryCard, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.width(154.dp).testTag("discovery_preview_${card.id}")) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF10151F))
                .clickable(role = Role.Button, onClick = onClick)
                .testTag("template_${card.id}")
                .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            DiscoveryPreview(card)
            Text(card.title, color = Color.White, style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(card.subtitle, color = Color(0xFF8F9BAF), style = MaterialTheme.typography.labelSmall,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun DiscoveryPreview(card: DiscoveryCard) {
    val preset = card.presetId?.let(FilterPresetCatalog::find)
    val colorFilter = preset?.let(::discoveryColorFilter)
    Box(
        Modifier.fillMaxWidth().height(104.dp).clip(RoundedCornerShape(12.dp))
            .testTag("discovery_preview_${card.id}")
    ) {
        AsyncImage(
            model = R.drawable.alphapics_studio_portrait,
            contentDescription = "${card.title} local preview",
            contentScale = ContentScale.Crop,
            colorFilter = colorFilter,
            modifier = Modifier.fillMaxSize()
        )
        // A small recipe-derived wash keeps warmth/grade differences visible before the full
        // editor opens, while the selected card still hands the canonical preset to the renderer.
        val warmth = preset?.warmth ?: 0f
        if (warmth != 0f) {
            val wash = if (warmth > 0f) Color(0xFFFFB15C) else Color(0xFF67B8FF)
            Box(Modifier.fillMaxSize().background(wash.copy(alpha = (kotlin.math.abs(warmth) / 220f).coerceIn(.04f, .16f))))
        }
        Surface(
            Modifier.align(Alignment.BottomStart).padding(6.dp),
            color = Color.Black.copy(alpha = .66f),
            shape = RoundedCornerShape(7.dp)
        ) {
            Text("LOCAL LOOK", color = Color(0xFFD4E3FF), fontSize = 8.sp, letterSpacing = .8.sp,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
        }
    }
}

private fun discoveryColorFilter(preset: com.example.editor.FilterPreset): ColorFilter {
    val saturation = (1f + preset.saturation / 100f * .72f).coerceIn(0f, 2.4f)
    val contrast = (1f + preset.contrast / 100f * .45f).coerceIn(.35f, 1.65f)
    val translate = 128f * (1f - contrast) + preset.exposure * 1.15f
    val red = .213f * (1f - saturation)
    val green = .715f * (1f - saturation)
    val blue = .072f * (1f - saturation)
    val matrix = ColorMatrix(floatArrayOf(
        (red + saturation) * contrast, green * contrast, blue * contrast, 0f, translate,
        red * contrast, (green + saturation) * contrast, blue * contrast, 0f, translate,
        red * contrast, green * contrast, (blue + saturation) * contrast, 0f, translate,
        0f, 0f, 0f, 1f, 0f
    ))
    return ColorFilter.colorMatrix(matrix)
}

@Composable
internal fun DiscoveryCategoryGrid(
    section: DiscoverySection,
    onTry: (DiscoveryCard) -> Unit,
    onBack: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack, contentPadding = PaddingValues(horizontal = 4.dp)) {
                Text("Back", color = Color(0xFF78A8FF))
            }
            Text(section.title, color = Color.White, style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 8.dp))
        }
        Text(section.description, color = Color(0xFF8995AA), style = MaterialTheme.typography.bodySmall)
        Column(Modifier.fillMaxWidth().testTag("discovery_category_${section.id}"), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            section.cards.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { card ->
                        DiscoveryTemplateCard(card, onClick = { onTry(card) }, Modifier.weight(1f))
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
internal fun DiscoveryToolLibrary(onOpenFeature: (AlphaPicsFeature) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Tools", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Text("Local workflows for a more considered finish.", color = Color(0xFF8995AA), style = MaterialTheme.typography.bodyMedium)
        val features = listOf(
            com.example.ui.alphapics.navigation.AlphaPicsFeatureCatalog.Filters,
            com.example.ui.alphapics.navigation.AlphaPicsFeatureCatalog.Crop,
            com.example.ui.alphapics.navigation.AlphaPicsFeatureCatalog.Collage,
            com.example.ui.alphapics.navigation.AlphaPicsFeatureCatalog.Resize,
            com.example.ui.alphapics.navigation.AlphaPicsFeatureCatalog.Convert,
            com.example.ui.alphapics.navigation.AlphaPicsFeatureCatalog.ProductStudio
        )
        features.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { feature -> HomeStudioAction(feature, { onOpenFeature(feature) }, Modifier.weight(1f)) }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** Short, branded launch transition. It never performs work or promises remote processing. */
@Composable
fun AlphaPicsLaunchHost(content: @Composable () -> Unit) {
    var visible by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(560)
        visible = false
    }
    Box(Modifier.fillMaxSize()) {
        content()
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn() + scaleIn(initialScale = .97f),
            exit = fadeOut() + scaleOut(targetScale = 1.02f)
        ) {
            Surface(Modifier.fillMaxSize().testTag("alphapics_launch"), color = Color.Black) {
                Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    AlphaPicsGlyph(icon = AlphaPicsIcon.ENHANCE, accent = Color(0xFF7DB2FF), size = 60.dp)
                    Spacer(Modifier.height(18.dp))
                    Text("ALPHAPICS", color = Color.White, style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text("Your photos, refined.", color = Color(0xFFAEBBD0), style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 6.dp))
                    Spacer(Modifier.height(24.dp))
                    Box(Modifier.width(42.dp).height(2.dp).background(Color(0xFF3B7DFF), RoundedCornerShape(2.dp)))
                }
            }
        }
    }
}
