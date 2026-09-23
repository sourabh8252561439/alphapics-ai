package com.example.ui.alphapics.home

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.saveable.rememberSaveableStateHolder

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.ui.alphapics.components.AlphaPicsBrandHeader
import com.example.ui.alphapics.navigation.AlphaPicsFeature
import com.example.ui.alphapics.navigation.AlphaPicsCapabilities
import com.example.ui.alphapics.navigation.AlphaPicsSurface
import com.example.ui.alphapics.navigation.AlphaPicsIcon
import com.example.ui.alphapics.theme.AlphaPicsTheme
import com.example.discovery.DiscoveryCard
import com.example.discovery.DiscoveryCatalog
import com.example.discovery.TemplateExecutionMode

@Composable
fun AlphaPicsHomeScreen(
    onOpenFeature: (AlphaPicsFeature) -> Unit,
    onChooseEnhancementPhoto: () -> Unit,
    onOpenEnhancementCamera: () -> Unit,
    onOpenCompressor: () -> Unit,
    onOpenBatch: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onChooseEditorPhoto: () -> Unit,
    onOpenEditorCamera: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenVideo: () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    onTryTemplate: (DiscoveryCard) -> Unit = {}
) {
    val tabStates = rememberSaveableStateHolder()
    val homeSections = remember {
        AlphaPicsCapabilities.sectionsFor(AlphaPicsSurface.HOME_DISCOVERY).filterNot { it.id == "trending" }
    }
    AlphaPicsTheme {
        var selectedTabId by rememberSaveable { mutableStateOf(HomeDiscoveryTab.HOME.id) }
        var selectedCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
        var selectedCardId by rememberSaveable { mutableStateOf<String?>(null) }
        val openInspiration: (DiscoveryCard) -> Unit = { card ->
            if (card.executionMode == TemplateExecutionMode.LOCAL_COLOR_LOOK) selectedCardId = card.id
            else onTryTemplate(card)
        }
        val selectedTab = HomeDiscoveryTab.entries.firstOrNull { it.id == selectedTabId } ?: HomeDiscoveryTab.HOME
        val selectedCategory = selectedCategoryId?.let(DiscoveryCatalog::findSection)
        BackHandler(enabled = selectedCategoryId != null || selectedTab != HomeDiscoveryTab.HOME) {
            if (selectedCategoryId != null) selectedCategoryId = null
            else selectedTabId = HomeDiscoveryTab.HOME.id
        }
        Scaffold(modifier.fillMaxSize(), containerColor = Color.Black, bottomBar = {
            Column(Modifier.navigationBarsPadding()) {
                bottomBar()
                HomeDiscoveryNavigation(selectedTab, { selectedTabId = it.id; selectedCategoryId = null })
            }
        },
            contentWindowInsets = WindowInsets(0, 0, 0, 0)) { padding ->
            Box(Modifier.fillMaxSize().padding(padding).statusBarsPadding(),
                contentAlignment = Alignment.TopCenter) {
                tabStates.SaveableStateProvider(selectedCategoryId ?: selectedTabId) {
                when {
                    selectedCategory != null -> DiscoveryCategoryGrid(
                        section = selectedCategory,
                        onTry = openInspiration,
                        onBack = { selectedCategoryId = null }
                    )
                    selectedTab == HomeDiscoveryTab.LOOKS -> LazyColumn(
                        Modifier.widthIn(max = 760.dp).fillMaxSize().testTag("alphapics_discovery_looks"),
                        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 28.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        item("looks-header", contentType = "section_header") {
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(AlphaPicsSurface.AI_FILTERS.title, color = Color.White, style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                                Text("Explore AI styles. Generation is coming soon.",
                                    color = Color(0xFF8995AA), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        AlphaPicsCapabilities.sectionsFor(AlphaPicsSurface.AI_FILTERS).forEach { section ->
                            item("section-${section.id}", contentType = "discovery_rail") {
                                DiscoverySectionRail(section, openInspiration, { selectedCategoryId = it })
                            }
                        }
                    }
                    selectedTab == HomeDiscoveryTab.PORTRAIT -> LazyColumn(
                        Modifier.widthIn(max = 760.dp).fillMaxSize().testTag("alphapics_discovery_portrait"),
                        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 28.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        item("portrait-header", contentType = "section_header") {
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(AlphaPicsSurface.AI_PORTRAITS.title, color = Color.White, style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                                Text("Explore AI portraits. Generation is coming soon.",
                                    color = Color(0xFF8995AA), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        AlphaPicsCapabilities.sectionsFor(AlphaPicsSurface.AI_PORTRAITS).forEach { section ->
                            item("portrait-${section.id}", contentType = "discovery_rail") {
                                DiscoverySectionRail(section, openInspiration, { selectedCategoryId = it })
                            }
                        }
                    }
                    selectedTab == HomeDiscoveryTab.TOOLS -> DiscoveryToolLibrary(onOpenFeature)
                    else -> LazyColumn(
                        Modifier.widthIn(max = 760.dp).fillMaxSize().testTag("alphapics_home"),
                        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 34.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item("brand") { AlphaPicsBrandHeader(onOpenSettings = onOpenSettings) }
                        item("photo-entry") { HomePhotoEntry(onChooseEditorPhoto, onOpenEditorCamera) }
                        item("editor-tools") {
                            val columns = if (LocalDensity.current.fontScale > 1.2f) 2 else 4
                            val rows = remember(columns) {
                                AlphaPicsCapabilities.capabilitiesFor(AlphaPicsSurface.HOME_QUICK_ACTION).chunked(columns)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                rows.forEach { row ->
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        row.forEach { feature ->
                                            HomeToolAction(feature, { onOpenFeature(feature.asFeature()) }, Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                        item("trending", contentType = "discovery_rail") {
                            DiscoverySectionRail(DiscoveryCatalog.trending, openInspiration, { selectedCategoryId = it })
                        }
                        item("utilities-gateway") {
                            val gateway = AlphaPicsCapabilities.capabilitiesFor(AlphaPicsSurface.HOME_TOOLS_GATEWAY).single()
                            TextButton(onClick = { onOpenFeature(gateway.asFeature()) },
                                modifier = Modifier.testTag("home_browse_tools")) { Text(gateway.title) }
                        }
                        item("discover") {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    HomeSectionTitle("Find your next look")
                                    Spacer(Modifier.weight(1f))
                                    TextButton(onClick = { selectedTabId = HomeDiscoveryTab.LOOKS.id },
                                        modifier = Modifier.testTag("home_see_all_looks"), contentPadding = PaddingValues(horizontal = 4.dp)) {
                                        Text("See all", color = Color(0xFF78A8FF), style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                        homeSections.forEach { section ->
                            item("home-${section.id}", contentType = "discovery_rail") {
                                DiscoverySectionRail(section, openInspiration, { selectedCategoryId = it })
                            }
                        }
                    }
                }
                }
            }
        }
        selectedCardId?.let(DiscoveryCatalog::findCard)
            ?.takeIf { it.executionMode == TemplateExecutionMode.LOCAL_COLOR_LOOK }?.let { card ->
            DiscoveryInspirationSheet(card, onDismiss = { selectedCardId = null }, onUseLook = {
                selectedCardId = null
                onTryTemplate(card)
            })
        }
    }
}
