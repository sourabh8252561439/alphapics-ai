package com.example.ui.alphapics

import com.example.destinationForAlphaPicsFeature
import com.example.discovery.*
import com.example.ui.alphapics.editor.AlphaPicsEditorTool
import com.example.ui.alphapics.navigation.*
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class AlphaPicsCapabilitiesTest {
    private val all = AlphaPicsCapabilities.all
    private fun surface(surface: AlphaPicsSurface) = AlphaPicsCapabilities.capabilitiesFor(surface)
    private fun capability(id: String) = requireNotNull(AlphaPicsCapabilities.forLegacyId(id))

    @Test fun `canonical IDs and legacy aliases are globally unique`() {
        assertEquals(all.size, all.map { it.id }.distinct().size)
        val aliases = all.filterNot { it.id.value.startsWith("template:") }.flatMap { item ->
            (item.legacyIds + item.id.value).map { it to item }
        }
        assertEquals(aliases.size, aliases.map { it.first }.distinct().size)
        aliases.forEach { (id, expected) -> assertSame(expected, AlphaPicsCapabilities.forLegacyId(id)) }
    }

    @Test fun `all surfaces are unique and additional placement is explicitly declared`() {
        AlphaPicsSurface.entries.forEach { owner ->
            val entries = surface(owner)
            assertEquals(entries.size, entries.map { it.id }.distinct().size)
            entries.forEach { assertTrue(it.primarySurface == owner || owner in it.secondarySurfaces) }
        }
        all.forEach {
            assertFalse(it.title.isBlank()); assertFalse(it.shortDescription.isBlank())
            assertFalse(it.primarySurface in it.secondarySurfaces)
            assertSame(it, AlphaPicsCapabilities.find(it.id))
            assertEquals(it.surfaces, AlphaPicsSurface.entries.filter { owner -> it in surface(owner) }.toSet())
        }
    }

    @Test fun `Home owns exactly three quick jobs and one utilities gateway`() {
        assertEquals(listOf("portrait", "background", "collage"), surface(AlphaPicsSurface.HOME_QUICK_ACTION).map { it.id.value })
        assertEquals(listOf("edit-photo"), surface(AlphaPicsSurface.HOME_PHOTO_ENTRY).map { it.id.value })
        assertEquals(AlphaPicsDestination.LocalUtilities, surface(AlphaPicsSurface.HOME_TOOLS_GATEWAY).single().destination())
        assertTrue(surface(AlphaPicsSurface.HOME_QUICK_ACTION).all { it.availability == CapabilityAvailability.AVAILABLE })
    }

    @Test fun `utilities contain every distinct local workflow exactly once`() {
        val entries = surface(AlphaPicsSurface.LOCAL_UTILITIES)
        assertEquals(listOf("compress-image", "batch-compress", "photo-utilities", "collage", "product-studio",
            "compression-history", "batch-studio"), entries.map { it.id.value })
        assertTrue(entries.all { it.kind == CapabilityKind.LOCAL_UTILITY && it.availability == CapabilityAvailability.AVAILABLE })
        assertEquals(entries.size, entries.map { it.route }.distinct().size)
        assertEquals(AlphaPicsDestination.ProductStudio, capability("product-studio").destination())
        assertEquals(AlphaPicsDestination.BatchStudio, capability("batch-studio").destination())
        assertEquals(AlphaPicsDestination.Batch, capability("batch-compress").destination())
    }

    @Test fun `AI discovery never includes local operations and retains protected template routes`() {
        assertEquals(29, surface(AlphaPicsSurface.AI_FILTERS).size)
        listOf(AlphaPicsSurface.AI_FILTERS, AlphaPicsSurface.AI_PORTRAITS, AlphaPicsSurface.HOME_DISCOVERY).forEach { owner ->
            surface(owner).forEach { item ->
                assertEquals(CapabilityKind.CLOUD_AI_IMAGE, item.kind)
                assertEquals(CapabilityAvailability.COMING_SOON, item.availability)
                val id = item.id.value.removePrefix("template:")
                assertEquals(AlphaPicsDestination.AiTemplateDetail(id), item.destination())
                assertEquals(DiscoveryAction.OpenAiTemplate(id), actionForDiscoveryCard(requireNotNull(DiscoveryCatalog.findCard(id))))
            }
        }
        all.filter { it.kind in setOf(CapabilityKind.CLOUD_AI_IMAGE, CapabilityKind.CLOUD_AI_VIDEO) }.forEach {
            assertFalse(it.destination() is AlphaPicsDestination.Editor)
        }
    }

    @Test fun `editor primary ownership includes available operations only`() {
        val entries = surface(AlphaPicsSurface.EDITOR_TOOL_RAIL)
        assertEquals(listOf("adjust", "filters", "crop", "retouch", "portrait", "background", "detail", "text", "selective"),
            entries.map { it.id.value })
        assertTrue(entries.all { it.kind == CapabilityKind.LOCAL_EDITOR && it.availability == CapabilityAvailability.AVAILABLE })
        assertEquals(entries.map { it.title }, AlphaPicsEditorTool.primaryTools.map { it.label })
        assertEquals(entries.map { it.destination() }, AlphaPicsEditorTool.primaryTools.map { AlphaPicsDestination.Editor(it.id) })
        assertFalse(AlphaPicsEditorTool.REMOVE in AlphaPicsEditorTool.primaryTools)
        assertFalse(AlphaPicsEditorTool.HISTORY in AlphaPicsEditorTool.primaryTools)
    }

    @Test fun `editor secondary actions distinguish history and unavailable removal`() {
        assertEquals(listOf("history", "magic-eraser"), surface(AlphaPicsSurface.EDITOR_SECONDARY_ACTION).map { it.id.value })
        assertEquals("Edit History", capability("history").title)
        assertEquals("Compression History", capability("compression-history").title)
        assertNotEquals(capability("history").id, capability("compression-history").id)
        assertEquals(CapabilityAvailability.COMING_SOON, capability("magic-eraser").availability)
        assertEquals(AlphaPicsDestination.Editor("remove"), capability("magic-eraser").destination())
    }

    @Test fun `legacy collisions resolve to canonical copy and one workspace`() {
        listOf("remove-background", "background-replace").forEach { alias ->
            assertSame(capability("background"), capability(alias))
            assertEquals(AlphaPicsDestination.Editor("background"), destinationForAlphaPicsFeature(requireNotNull(AlphaPicsFeatureCatalog.find(alias))))
        }
        listOf("resize", "convert").forEach { assertSame(capability("photo-utilities"), capability(it)) }
        assertSame(capability("portrait"), capability("ai-retouch"))
        AlphaPicsFeatureCatalog.PhotoEnhancement.forEach { feature ->
            assertEquals(capability(feature.id).title, feature.title)
            assertEquals(capability(feature.id).shortDescription, feature.description)
            assertEquals(capability(feature.id).destination(), destinationForAlphaPicsFeature(feature))
        }
    }

    @Test fun `local looks keep their engine while AI Filters is a separate surface`() {
        assertEquals("Looks", capability("filters").title)
        assertEquals("AI Filters", AlphaPicsSurface.AI_FILTERS.title)
        assertEquals(AlphaPicsDestination.Editor("filters"), capability("filters").destination())
        assertEquals(DiscoveryAction.ChooseLocalPhoto("natural"), actionForDiscoveryCard(DiscoveryCatalog.localColorLook))
        assertEquals("Heal", capability("retouch").title)
        assertEquals("Portrait Retouch", capability("portrait").title)
        assertEquals("Create", capability("text").title)
    }

    @Test fun `coming soon routes remain explicitly unavailable and are never primary editor tools`() {
        all.filter { it.availability == CapabilityAvailability.COMING_SOON }.forEach { item ->
            assertFalse(item in surface(AlphaPicsSurface.EDITOR_TOOL_RAIL))
            when (val destination = item.destination()) {
                is AlphaPicsDestination.Placeholder, is AlphaPicsDestination.AiTemplateDetail -> Unit
                is AlphaPicsDestination.Enhance -> assertTrue(destination.featureId in setOf("ai-enhance", "restore-photo", "upscale"))
                is AlphaPicsDestination.Editor -> assertEquals("remove", destination.initialToolId)
                else -> fail("Coming-soon route appears available: ${item.id}")
            }
        }
    }

    @Test fun `surface composables cannot redefine canonical feature copy or inventories`() {
        val home = source("ui/alphapics/home/AlphaPicsHomeScreen.kt")
        val components = source("ui/alphapics/home/AlphaPicsHomeComponents.kt")
        val tools = source("ui/alphapics/home/DiscoveryComponents.kt")
        listOf(home, components, tools).forEach {
            assertFalse(Regex("when\\s*\\(\\s*(feature|capability)\\.id").containsMatchIn(it))
            assertFalse(it.contains("listOf(AlphaPicsFeatureCatalog."))
        }
        assertTrue(home.contains("capabilitiesFor(AlphaPicsSurface.HOME_QUICK_ACTION)"))
        assertTrue(tools.contains("capabilitiesFor(AlphaPicsSurface.LOCAL_UTILITIES)"))
        assertTrue(components.contains("Text(capability.title"))
        assertTrue(components.contains("Text(capability.shortDescription"))
        assertFalse(home.contains("Everyday essentials")); assertFalse(home.contains("More ways to edit"))
    }

    @Test fun `Product Studio still uses the existing PRODUCT processing mode`() {
        val activity = source("MainActivity.kt")
        val productBranch = activity.substringAfter("AlphaPicsDestination.ProductStudio ->").substringBefore("AlphaPicsDestination.History ->")
        assertTrue(productBranch.contains("AlphaPicsBatchStudioScreen("))
        assertTrue(productBranch.contains("mode = com.example.batchstudio.BatchStudioMode.PRODUCT"))
    }

    private fun source(path: String): String {
        val module = File("src/main/java/com/example/$path")
        return (if (module.exists()) module else File("app/src/main/java/com/example/$path")).readText()
    }
}
