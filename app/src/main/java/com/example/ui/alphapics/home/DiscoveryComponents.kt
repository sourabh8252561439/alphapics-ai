package com.example.ui.alphapics.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import coil.compose.AsyncImage
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.discovery.DiscoveryCard
import com.example.discovery.DiscoverySection
import kotlinx.coroutines.CancellationException
import com.example.ui.alphapics.components.AlphaPicsGlyph
import com.example.ui.alphapics.navigation.AlphaPicsCapabilities
import com.example.ui.alphapics.navigation.AlphaPicsSurface
import com.example.ui.alphapics.navigation.AlphaPicsFeature
import com.example.ui.alphapics.navigation.AlphaPicsIcon

/** Read-only image readiness probe: successful decoding must not recompose a photo rail. */
internal val DiscoveryImagesReady = SemanticsPropertyKey<() -> Boolean>("DiscoveryImagesReady")

internal class DiscoveryImageReadiness {
    @Volatile var ready: Boolean = false
    val probe: () -> Boolean = { ready }
}

@Immutable
internal enum class HomeDiscoveryTab(val id: String, val surface: AlphaPicsSurface, val icon: AlphaPicsIcon) {
    HOME("home", AlphaPicsSurface.HOME_DISCOVERY, AlphaPicsIcon.EDIT),
    LOOKS("looks", AlphaPicsSurface.AI_FILTERS, AlphaPicsIcon.ENHANCE),
    PORTRAIT("portrait", AlphaPicsSurface.AI_PORTRAITS, AlphaPicsIcon.FACE),
    TOOLS("tools", AlphaPicsSurface.LOCAL_UTILITIES, AlphaPicsIcon.RESIZE);
    val label: String get() = if (this == HOME) "Home" else surface.title
}

@Composable
internal fun HomeDiscoveryNavigation(
    selected: HomeDiscoveryTab,
    onSelected: (HomeDiscoveryTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.Black,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            HomeDiscoveryTab.entries.forEach { tab ->
                val active = tab == selected
                Column(
                    Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(14.dp))
                        .selectable(selected = active, role = Role.Tab, onClick = { onSelected(tab) })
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
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp)
                            .testTag("discovery_nav_label_${tab.id}"),
                        color = if (active) Color.White else Color(0xFF8792A7),
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        letterSpacing = 0.sp,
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
    val cards = remember(section) { section.cards.take(10) }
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
            items(cards, key = DiscoveryCard::id, contentType = { "discovery_card" }) { card ->
                DiscoveryTemplateCard(card, onClick = { onTry(card) }, Modifier.width(154.dp))
            }
        }
    }
}

@Composable
internal fun DiscoveryTemplateCard(card: DiscoveryCard, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier) {
        Column(
            Modifier.fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .testTag("template_${card.id}"),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            DiscoveryPreview(card)
            Text(card.title, color = Color.White, style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(card.subtitle, color = Color(0xFF8F9BAF), style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Normal, letterSpacing = 0.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun DiscoveryPreview(card: DiscoveryCard) {
    val readiness = remember(card.imageRes) { DiscoveryImageReadiness() }
    var failed by remember(card.imageRes) { mutableStateOf(false) }
    Box(
        Modifier.fillMaxWidth().aspectRatio(2f / 3f).clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF101010))
            .testTag("discovery_preview_${card.id}")
            .semantics { this[DiscoveryImagesReady] = readiness.probe }
    ) {
        AsyncImage(
            model = card.imageRes,
            contentDescription = card.imageDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            onLoading = { readiness.ready = false; failed = false },
            onSuccess = { readiness.ready = true }, onError = { failed = true }
        )
        if (failed) Text(
            "Photo unavailable",
            color = Color(0xFFAEBBD0), style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DiscoveryInspirationSheet(card: DiscoveryCard, onDismiss: () -> Unit, onUseLook: () -> Unit) {
    require(card.executionMode == com.example.discovery.TemplateExecutionMode.LOCAL_COLOR_LOOK)
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.Black,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AsyncImage(card.imageRes, card.imageDescription, contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(12.dp)))
            Text(card.title, color = Color.White, style = MaterialTheme.typography.headlineSmall)
            Text("Photo inspiration", color = Color(0xFFAD90F5), style = MaterialTheme.typography.labelLarge)
            Text("Apply a color and tone look to your own photo. People, clothing, poses and backgrounds are not recreated.",
                color = Color(0xFFB5B5BD), style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.testTag("inspiration_disclosure"))
            Button(onClick = onUseLook, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .testTag("apply_discovery_look"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3176FF))) {
                Text("Use color look")
            }
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .testTag("dismiss_discovery_look")) { Text("Not now", color = Color(0xFFB5B5BD)) }
        }
    }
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
        LazyVerticalGrid(
            columns = GridCells.Adaptive(150.dp),
            modifier = Modifier.weight(1f).fillMaxWidth().testTag("discovery_category_${section.id}"),
            contentPadding = PaddingValues(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(section.cards, key = DiscoveryCard::id, contentType = { "discovery_card" }) { card ->
                DiscoveryTemplateCard(card, onClick = { onTry(card) }, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
internal fun DiscoveryToolLibrary(onOpenFeature: (AlphaPicsFeature) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(150.dp),
        modifier = Modifier.fillMaxSize().testTag("discovery_tools"),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "utilities_header", contentType = "section_header", span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(AlphaPicsSurface.LOCAL_UTILITIES.title, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Text("Photo utilities. Each workflow in one place.", color = Color(0xFFACACB5), style = MaterialTheme.typography.bodyMedium)
            }
        }
        items(AlphaPicsCapabilities.capabilitiesFor(AlphaPicsSurface.LOCAL_UTILITIES),
            key = { it.id.value }, contentType = { "utility_card" }) { capability ->
            HomeStudioAction(capability, { onOpenFeature(capability.asFeature()) }, Modifier.fillMaxWidth())
        }
    }
}

/** Keep branding only until the first content frame, never for a fixed cosmetic delay. */
@Composable
fun AlphaPicsLaunchHost(onReady: () -> Unit = {}, content: @Composable () -> Unit) {
    var visible by rememberSaveable { mutableStateOf(true) }
    val readyCallback by rememberUpdatedState(onReady)
    LaunchedEffect(Unit) {
        withFrameNanos { }
        visible = false
        // Let the uncovered content frame run before optional startup work is requested.
        withFrameNanos { }
        readyCallback()
    }
    Box(Modifier.fillMaxSize()) {
        content()
        if (visible) {
            Surface(Modifier.fillMaxSize().testTag("alphapics_launch"), color = Color.Black) {
                Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    AlphaPicsGlyph(icon = AlphaPicsIcon.ENHANCE, accent = Color(0xFF7DB2FF), size = 60.dp)
                    Spacer(Modifier.height(18.dp))
                    Text("AlphaPics AI", color = Color.White, style = MaterialTheme.typography.headlineMedium,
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
