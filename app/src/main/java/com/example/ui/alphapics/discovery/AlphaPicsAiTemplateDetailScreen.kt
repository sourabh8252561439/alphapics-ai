package com.example.ui.alphapics.discovery

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.discovery.*
import com.example.ui.alphapics.theme.AlphaPicsTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Owns its picker state; selecting AI inputs never mutates the editor/compressor photo. */
@Composable
fun AlphaPicsAiTemplateDetailScreen(
    templateId: String,
    onBack: () -> Unit,
    gateway: AiTemplateGateway? = null
) {
    val card = remember(templateId) { DiscoveryCatalog.findCard(templateId)
        ?.takeUnless { it.executionMode == TemplateExecutionMode.LOCAL_COLOR_LOOK } }
    val activeGateway = gateway ?: remember { UnavailableAiTemplateGateway() }
    var photos by rememberSaveable(templateId) { mutableStateOf(List<String?>(card?.requiredPhotoCount ?: 1) { null }) }
    var pendingSlot by rememberSaveable(templateId) { mutableStateOf<Int?>(null) }
    var readySlots by remember(templateId) { mutableStateOf(emptySet<Int>()) }
    var busy by remember(templateId) { mutableStateOf(false) }
    var message by remember(templateId) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val slot = pendingSlot
        pendingSlot = null
        if (uri != null && slot != null && slot in photos.indices && photos[slot] != uri.toString()) {
            photos = photos.toMutableList().also { it[slot] = uri.toString() }
            readySlots = readySlots - slot
            message = null
        }
    }
    val cloudImage = card?.executionMode == TemplateExecutionMode.CLOUD_AI_IMAGE
    val availableOptions = GenerationOption.entries.filter {
        cloudImage && activeGateway.isAvailable(templateId, it)
    }.toSet()
    AiTemplateDetailContent(
        card = card, photos = photos, readySlots = readySlots, busy = busy,
        availableOptions = availableOptions, message = message, onBack = onBack,
        onChoosePhoto = { slot ->
            if (!busy && pendingSlot == null) {
                pendingSlot = slot
                try { picker.launch("image/*") } catch (_: Exception) {
                    pendingSlot = null
                    message = "Couldn't open your photos. Please try again."
                }
            }
        },
        onPhotoReady = { slot, uri, ready ->
            // Ignore callbacks from a replaced image request.
            if (photos.getOrNull(slot) == uri) {
                readySlots = if (ready) readySlots + slot else readySlots - slot
            }
        },
        onGenerate = { option ->
            if (card != null && !busy && readySlots.size == card.requiredPhotoCount) {
                busy = true
                message = null
                scope.launch {
                    try {
                        message = when (val result = submitAiTemplate(card, photos.filterNotNull(), option, activeGateway)) {
                            is TemplateGenerationResult.Unavailable -> result.message
                            is TemplateGenerationResult.Failure -> result.message
                            // Result handoff belongs to the later real gateway integration, not a local fallback.
                            is TemplateGenerationResult.Generated -> "Result viewing is not available yet. Please try again later."
                        }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        message = "Couldn't generate this photo. Please try again."
                    } finally { busy = false }
                }
            }
        }
    )
}

/** Stateless view keeps unavailable/loading layouts independently testable. */
@Composable
internal fun AiTemplateDetailContent(
    card: DiscoveryCard?,
    photos: List<String?>,
    readySlots: Set<Int>,
    busy: Boolean,
    availableOptions: Set<GenerationOption>,
    message: String?,
    onBack: () -> Unit,
    onChoosePhoto: (Int) -> Unit,
    onPhotoReady: (Int, String, Boolean) -> Unit,
    onGenerate: (GenerationOption) -> Unit
) {
    AlphaPicsTheme {
        Column(Modifier.fillMaxSize().background(Color.Black).systemBarsPadding()
            .testTag("ai_template_detail")) {
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("ai_template_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                }
                Text("AI template", color = Color.White, style = MaterialTheme.typography.titleMedium)
            }
            if (card == null) {
                Text("This template is unavailable. Choose another style.", color = Color.White,
                    modifier = Modifier.padding(24.dp).testTag("ai_template_missing"))
                return@AlphaPicsTheme
            }
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .testTag("ai_template_scroll").padding(horizontal = 20.dp).padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                var sampleReady by remember(card.imageRes) { mutableStateOf(false) }
                var sampleFailed by remember(card.imageRes) { mutableStateOf(false) }
                AsyncImage(card.imageRes, card.imageDescription, contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(360.dp).clip(RoundedCornerShape(16.dp))
                        .testTag(if (sampleReady) "ai_template_sample_ready" else "ai_template_sample_loading"),
                    onSuccess = { sampleReady = true }, onError = { sampleFailed = true })
                if (sampleFailed) Text("Sample image unavailable", color = Color(0xFFAAAAAF))
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(card.title, color = Color.White, style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold)
                    Text("Planned style · Sample image", color = Color(0xFFAF98EA),
                        style = MaterialTheme.typography.labelMedium)
                    Text(card.outcome, color = Color(0xFFCCCCD4), style = MaterialTheme.typography.bodyMedium)
                    Text("${card.requiredPhotoCount} photo${if (card.requiredPhotoCount == 1) "" else "s"} · ${card.photoGuidance}",
                        color = Color(0xFFAAAAAF), style = MaterialTheme.typography.bodySmall)
                }
                repeat(card.requiredPhotoCount) { slot ->
                    PhotoSlot(slot, photos.getOrNull(slot), !busy, onChoosePhoto, onPhotoReady)
                }
                if (availableOptions.isEmpty()) {
                    Column(Modifier.fillMaxWidth().testTag("ai_generation_unavailable"),
                        verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("AI generation is coming soon", color = Color(0xFFAF98EA),
                            style = MaterialTheme.typography.titleSmall)
                        Text("Your photos stay on this device. No ad will play and nothing will be charged.",
                            color = Color(0xFFAAAAAF), style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (message != null) Text(message, color = Color(0xFFFFB4AB),
                    modifier = Modifier.fillMaxWidth().testTag("ai_generation_message"))
                if (busy) Row(Modifier.fillMaxWidth().testTag("ai_generation_loading"),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = Color(0xFF78A8FF), strokeWidth = 2.dp)
                    Text("Generating…", color = Color.White)
                }
                GenerationOption.entries.forEach { option ->
                    val pro = option == GenerationOption.PRO
                    Button(onClick = { onGenerate(option) },
                        enabled = !busy && option in availableOptions && readySlots.size == card.requiredPhotoCount &&
                            photos.size == card.requiredPhotoCount && photos.all { it != null },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)
                            .testTag(if (pro) "ai_pro_generate" else "ai_generate"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (pro) Color(0xFF704FAD) else Color(0xFF3176FF),
                            disabledContainerColor = if (pro) Color(0xFF201A2D) else Color(0xFF15223B),
                            disabledContentColor = Color(0xFFB8BDCA))) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (pro) "Pro Generate" else "Generate", fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.titleSmall.copy(letterSpacing = 0.sp))
                            Text(if (pro) "Unlock all effects & no ads" else "Watch an ad",
                                style = MaterialTheme.typography.bodySmall.copy(letterSpacing = 0.sp), textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoSlot(
    slot: Int, uri: String?, enabled: Boolean, onChoose: (Int) -> Unit,
    onReady: (Int, String, Boolean) -> Unit
) {
    var loading by remember(uri) { mutableStateOf(uri != null) }
    var failed by remember(uri) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (uri != null) {
            AsyncImage(uri, "Selected photo ${slot + 1}", contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().height(104.dp).testTag("ai_selected_photo_$slot"),
                onSuccess = { loading = false; failed = false; onReady(slot, uri, true) },
                onError = { loading = false; failed = true; onReady(slot, uri, false) })
            if (loading) Text("Opening photo…", color = Color(0xFFAAAAAF))
            if (failed) Text("Couldn't open this photo. Choose a different photo.", color = Color(0xFFFFB4AB),
                modifier = Modifier.testTag("ai_photo_error_$slot"))
        }
        OutlinedButton(onClick = { onChoose(slot) }, enabled = enabled,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("ai_choose_photo_$slot")) {
            Text(if (uri == null) "Choose photo ${slot + 1}" else "Replace photo ${slot + 1}", color = Color(0xFF90B6FF))
        }
    }
}
