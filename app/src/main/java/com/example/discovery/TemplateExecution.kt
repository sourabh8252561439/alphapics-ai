package com.example.discovery

/** Processing intent is independent of the photograph used to illustrate a template. */
enum class TemplateExecutionMode {
    LOCAL_COLOR_LOOK, CLOUD_AI_IMAGE, CLOUD_AI_VIDEO, COMING_SOON
}

sealed interface DiscoveryAction {
    data class ChooseLocalPhoto(val presetId: String) : DiscoveryAction
    data class OpenAiTemplate(val templateId: String) : DiscoveryAction
}

/** The only discovery dispatch boundary. Remote templates never carry editor presets. */
fun actionForDiscoveryCard(card: DiscoveryCard): DiscoveryAction = when (card.executionMode) {
    TemplateExecutionMode.LOCAL_COLOR_LOOK -> DiscoveryAction.ChooseLocalPhoto(requireNotNull(card.presetId))
    TemplateExecutionMode.CLOUD_AI_IMAGE,
    TemplateExecutionMode.CLOUD_AI_VIDEO,
    TemplateExecutionMode.COMING_SOON -> DiscoveryAction.OpenAiTemplate(card.id)
}

enum class GenerationOption { WATCH_AD, PRO }

data class TemplateGenerationRequest(
    val templateId: String,
    val photoUris: List<String>,
    val option: GenerationOption
)

sealed interface TemplateGenerationResult {
    data class Unavailable(val message: String) : TemplateGenerationResult
    data class Failure(val message: String) : TemplateGenerationResult
    /** A real gateway must return an actual result; the unavailable adapter never does. */
    data class Generated(val imageUri: String) : TemplateGenerationResult
}

/** Future AlphaPics AI Gateway adapter. No ad or entitlement work may precede availability. */
interface AiTemplateGateway {
    fun isAvailable(templateId: String, option: GenerationOption): Boolean
    suspend fun generate(request: TemplateGenerationRequest): TemplateGenerationResult
}

object UnavailableAiTemplateGateway : AiTemplateGateway {
    override fun isAvailable(templateId: String, option: GenerationOption) = false
    override suspend fun generate(request: TemplateGenerationRequest) =
        TemplateGenerationResult.Unavailable("AI generation is coming soon. No ad will be shown and no photo uploaded.")
}

/** Rechecks availability at the side-effect boundary, even if a stale UI sends a request. */
suspend fun submitAiTemplate(
    card: DiscoveryCard,
    photoUris: List<String>,
    option: GenerationOption,
    gateway: AiTemplateGateway
): TemplateGenerationResult {
    if (card.executionMode != TemplateExecutionMode.CLOUD_AI_IMAGE ||
        !gateway.isAvailable(card.id, option)) {
        return TemplateGenerationResult.Unavailable("AI generation is coming soon. No ad will be shown and no photo uploaded.")
    }
    if (photoUris.size != card.requiredPhotoCount || photoUris.any(String::isBlank)) {
        return TemplateGenerationResult.Failure("Choose ${card.requiredPhotoCount} clear photo(s) to continue.")
    }
    return gateway.generate(TemplateGenerationRequest(card.id, photoUris.toList(), option))
}
