package com.example.editor

import com.example.discovery.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class TemplateExecutionTest {
    @Test fun `all 29 AI cards dispatch to AI detail not a preset`() {
        assertEquals(29, DiscoveryCatalog.cards.size)
        DiscoveryCatalog.cards.forEach { card ->
            assertEquals(TemplateExecutionMode.CLOUD_AI_IMAGE, card.executionMode)
            assertNull(card.presetId)
            assertEquals(DiscoveryAction.OpenAiTemplate(card.id), actionForDiscoveryCard(card))
        }
    }

    @Test fun `only genuine local color look dispatches its real recipe`() {
        val card = DiscoveryCatalog.localColorLook
        assertEquals(DiscoveryAction.ChooseLocalPhoto("natural"), actionForDiscoveryCard(card))
        assertEquals(card.presetId, FilterPresetCatalog.find(requireNotNull(card.presetId)).id)
    }

    @Test fun `video and coming soon never fall back to image filters`() {
        listOf(TemplateExecutionMode.CLOUD_AI_VIDEO, TemplateExecutionMode.COMING_SOON).forEach { mode ->
            val card = DiscoveryCatalog.cards.first().copy(executionMode = mode)
            assertEquals(DiscoveryAction.OpenAiTemplate(card.id), actionForDiscoveryCard(card))
        }
    }

    @Test fun `cloud card cannot carry a preset and local card requires one`() {
        assertThrows(IllegalArgumentException::class.java) { DiscoveryCatalog.cards.first().copy(presetId = "natural") }
        assertThrows(IllegalArgumentException::class.java) { DiscoveryCatalog.localColorLook.copy(presetId = null) }
        assertThrows(IllegalArgumentException::class.java) { DiscoveryCatalog.cards.first().copy(presetId = "") }
    }

    @Test fun `reserved video and coming soon cannot invoke an available gateway`() = runBlocking {
        var calls = 0
        val gateway = object : AiTemplateGateway {
            override fun isAvailable(templateId: String, option: GenerationOption) = true
            override suspend fun generate(request: TemplateGenerationRequest): TemplateGenerationResult {
                calls++
                return TemplateGenerationResult.Generated("forbidden")
            }
        }
        listOf(TemplateExecutionMode.CLOUD_AI_VIDEO, TemplateExecutionMode.COMING_SOON).forEach { mode ->
            assertTrue(submitAiTemplate(DiscoveryCatalog.cards.first().copy(executionMode = mode),
                listOf("content://photo"), GenerationOption.WATCH_AD, gateway) is TemplateGenerationResult.Unavailable)
        }
        assertEquals(0, calls)
    }

    @Test fun `unavailable generation performs no gateway ad token or result side effect`() = runBlocking {
        var sideEffects = 0
        val gateway = object : AiTemplateGateway {
            override fun isAvailable(templateId: String, option: GenerationOption) = false
            override suspend fun generate(request: TemplateGenerationRequest): TemplateGenerationResult {
                sideEffects++ // A future handler owns entitlement/ad/upload work; must never be called.
                return TemplateGenerationResult.Generated("forbidden-result")
            }
        }
        GenerationOption.entries.forEach { option ->
            assertTrue(submitAiTemplate(DiscoveryCatalog.cards.first(), listOf("content://photo"), option, gateway)
                is TemplateGenerationResult.Unavailable)
        }
        assertEquals(0, sideEffects)
        val production = UnavailableAiTemplateGateway()
        assertFalse(production.isAvailable("founder_frame", GenerationOption.WATCH_AD))
        assertFalse(production.isAvailable("founder_frame", GenerationOption.PRO))
    }

    @Test fun `two person input contract and invalid input block gateway`() = runBlocking {
        val card = requireNotNull(DiscoveryCatalog.findCard("garden_romance"))
        assertEquals(2, card.requiredPhotoCount)
        var calls = 0
        val gateway = object : AiTemplateGateway {
            override fun isAvailable(templateId: String, option: GenerationOption) = true
            override suspend fun generate(request: TemplateGenerationRequest): TemplateGenerationResult {
                calls++
                return TemplateGenerationResult.Failure("Not connected")
            }
        }
        assertTrue(submitAiTemplate(card, listOf("content://one"), GenerationOption.PRO, gateway)
            is TemplateGenerationResult.Failure)
        assertEquals(0, calls)
        submitAiTemplate(card, listOf("content://one", "content://two"), GenerationOption.PRO, gateway)
        assertEquals(1, calls)
    }

    @Test fun `gateway cancellation propagates instead of pretending success`() = runBlocking {
        val gateway = object : AiTemplateGateway {
            override fun isAvailable(templateId: String, option: GenerationOption) = true
            override suspend fun generate(request: TemplateGenerationRequest): TemplateGenerationResult = throw CancellationException()
        }
        try {
            submitAiTemplate(DiscoveryCatalog.cards.first(), listOf("content://photo"), GenerationOption.PRO, gateway)
            fail("Cancellation must propagate")
        } catch (_: CancellationException) { /* expected */ }
    }
}
