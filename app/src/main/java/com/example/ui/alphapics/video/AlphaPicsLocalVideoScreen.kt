package com.example.ui.alphapics.video

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoFrameProcessor
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.ui.alphapics.components.AlphaPicsBackdrop
import com.example.ui.alphapics.components.AlphaPicsValueSlider
import com.example.ui.alphapics.components.LocalAlphaPicsInteractionFinished
import com.example.ui.alphapics.theme.AlphaPicsColors
import com.example.ui.alphapics.theme.AlphaPicsShapes
import com.example.ui.alphapics.theme.AlphaPicsSpacing
import com.example.ui.alphapics.theme.AlphaPicsTheme
import com.example.video.LocalVideoCapability
import com.example.video.LocalVideoEngine
import com.example.video.LocalVideoHistory
import com.example.video.LocalVideoOutput
import com.example.video.LocalVideoSettings
import com.example.video.LocalVideoTool
import com.example.video.VideoAspectRatio
import com.example.video.VideoFilter
import com.example.video.VideoSourceInfo
import com.example.video.VideoSticker
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

@SuppressLint("UnsafeOptInUsageError")
@Composable
fun AlphaPicsLocalVideoScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialSourceUri: Uri? = null,
    initialSourceInfo: VideoSourceInfo? = null,
    initialPreviewFrame: Bitmap? = null,
    initialTool: LocalVideoTool = LocalVideoTool.TRIM
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val initialSettings = remember(initialSourceInfo) {
        initialSourceInfo?.let { LocalVideoSettings().sanitized(it.durationMs) } ?: LocalVideoSettings()
    }
    val history = remember(initialSettings) { LocalVideoHistory(initialSettings) }
    var sourceUri by remember(initialSourceUri) { mutableStateOf(initialSourceUri) }
    var sourceInfo by remember(initialSourceInfo) { mutableStateOf(initialSourceInfo) }
    var previewFrame by remember(initialPreviewFrame) { mutableStateOf(initialPreviewFrame) }
    var working by remember(initialSettings) { mutableStateOf(initialSettings) }
    var previewSettings by remember(initialSettings) { mutableStateOf(initialSettings) }
    var selectedTool by remember(initialTool) { mutableStateOf(initialTool) }
    var isInspecting by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableStateOf(0f) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var output by remember { mutableStateOf<LocalVideoOutput?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var gestureActive by remember { mutableStateOf(false) }
    var player by remember { mutableStateOf<ExoPlayer?>(null) }
    var musicPlayer by remember { mutableStateOf<ExoPlayer?>(null) }
    var previewError by remember { mutableStateOf<String?>(null) }
    var exportJob by remember { mutableStateOf<Job?>(null) }

    fun syncFromHistory() {
        working = history.settings
        previewSettings = history.settings
    }

    fun commit(label: String, change: LocalVideoSettings.() -> LocalVideoSettings) {
        history.commit(label, change)
        gestureActive = false
        syncFromHistory()
    }

    fun updateGesture(change: LocalVideoSettings.() -> LocalVideoSettings) {
        if (!gestureActive) {
            history.beginGesture()
            gestureActive = true
        }
        history.updateWorking { change().sanitized(sourceInfo?.durationMs ?: Long.MAX_VALUE) }
        working = history.settings
        previewSettings = working
    }

    fun finishGesture() {
        if (!gestureActive) return
        history.endGesture(selectedTool.label)
        gestureActive = false
        syncFromHistory()
    }

    LaunchedEffect(working.text, selectedTool, gestureActive) {
        if (selectedTool == LocalVideoTool.TEXT && gestureActive) {
            kotlinx.coroutines.delay(800)
            finishGesture()
        }
    }

    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            sourceUri = uri
            sourceInfo = null
            previewFrame = null
            errorMessage = null
            output = null
            gestureActive = false
            history.reset(LocalVideoSettings())
            syncFromHistory()
        }
    }
    val musicPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) commit("Music overlay") { copy(musicUri = uri) }
    }
    val stickerPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) commit("Image sticker") { copy(stickerUri = uri, sticker = VideoSticker.NONE) }
    }

    LaunchedEffect(sourceUri) {
        val uri = sourceUri ?: return@LaunchedEffect
        isInspecting = true
        errorMessage = null
        val inspected = LocalVideoEngine.inspect(context, uri)
        inspected.onSuccess { info ->
            sourceInfo = info
            val safe = working.sanitized(info.durationMs)
            history.reset(safe)
            syncFromHistory()
            LocalVideoEngine.previewFrame(context, uri, safe.trimStartMs).onSuccess { frame ->
                previewFrame = frame
            }.onFailure { errorMessage = it.message ?: "Preview frame unavailable" }
        }.onFailure { errorMessage = it.message ?: "This video could not be opened" }
        isInspecting = false
    }

    DisposableEffect(sourceUri) {
        val uri = sourceUri
        if (uri != null) {
            val created = ExoPlayer.Builder(context).build()
            // Media3 requires effects setup before prepare, including an initially neutral graph.
            created.setVideoEffects(emptyList())
            val listener = object : Player.Listener {
                override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                    isPlaying = playWhenReady
                }
                override fun onPlayerError(error: PlaybackException) {
                    previewError = "Video preview: ${error.errorCodeName}. Try Play again or replace the video."
                    created.pause()
                }
            }
            created.addListener(listener)
            player = created
            onDispose {
                isPlaying = false
                player = null
                created.removeListener(listener)
                created.release()
            }
        } else {
            onDispose { }
        }
    }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(player, lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) player?.pause()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    DisposableEffect(player, previewSettings.musicUri) {
        val video = player
        val musicUri = previewSettings.musicUri
        if (video != null && musicUri != null) {
            val music = ExoPlayer.Builder(context).build()
            music.repeatMode = Player.REPEAT_MODE_ONE
            music.volume = previewSettings.musicGain
            music.setMediaItem(MediaItem.fromUri(musicUri))
            val musicListener = object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    previewError = "Music preview: ${error.errorCodeName}. Replace the music file to retry."
                    music.pause()
                }
            }
            val videoListener = object : Player.Listener {
                override fun onIsPlayingChanged(playing: Boolean) {
                    music.playWhenReady = playing && music.playerError == null
                }
            }
            music.addListener(musicListener)
            video.addListener(videoListener)
            music.prepare()
            music.playWhenReady = video.isPlaying
            musicPlayer = music
            onDispose {
                video.removeListener(videoListener)
                music.removeListener(musicListener)
                musicPlayer = null
                music.release()
            }
        } else onDispose { }
    }

    LaunchedEffect(musicPlayer, previewSettings.musicVolume) {
        musicPlayer?.volume = previewSettings.musicGain
    }
    LaunchedEffect(player, musicPlayer, previewSettings.trimStartMs, previewSettings.speed) {
        val video = player ?: return@LaunchedEffect
        val music = musicPlayer ?: return@LaunchedEffect
        // Correct drift/seeks without rebuilding either decoder; gain changes do not seek.
        while (true) {
            val target = previewSettings.musicPositionMs(video.currentPosition, music.duration)
            if (kotlin.math.abs(music.currentPosition - target) > 120) music.seekTo(target)
            kotlinx.coroutines.delay(80)
        }
    }

    // Prepare once per source. Trimming seeks the prepared player; it does not rebuild a decoder.
    LaunchedEffect(player, sourceUri, sourceInfo) {
        val activePlayer = player ?: return@LaunchedEffect
        val uri = sourceUri ?: return@LaunchedEffect
        val info = sourceInfo ?: return@LaunchedEffect
        val safe = previewSettings.sanitized(info.durationMs)
        activePlayer.setMediaItem(MediaItem.fromUri(uri))
        activePlayer.prepare()
        activePlayer.seekTo(safe.trimStartMs)
    }

    LaunchedEffect(player, selectedTool, previewSettings.trimStartMs, previewSettings.trimEndMs, previewSettings.splitAtMs) {
        player?.seekTo(if (selectedTool == LocalVideoTool.SPLIT) previewSettings.splitAtMs else previewSettings.trimStartMs)
    }
    LaunchedEffect(player, isPlaying, previewSettings.trimStartMs, previewSettings.trimEndMs) {
        val activePlayer = player ?: return@LaunchedEffect
        while (isPlaying) {
            if (activePlayer.currentPosition >= previewSettings.trimEndMs) {
                activePlayer.seekTo(previewSettings.trimStartMs)
            }
            kotlinx.coroutines.delay(40)
        }
    }

    LaunchedEffect(player, previewSettings.muted, previewSettings.speed) {
        val activePlayer = player ?: return@LaunchedEffect
        activePlayer.volume = if (previewSettings.muted) 0f else 1f
        activePlayer.playbackParameters = PlaybackParameters(previewSettings.speed)
    }
    val visualSettings = previewSettings.visualPreviewSettings()
    LaunchedEffect(player, visualSettings) {
        val activePlayer = player ?: return@LaunchedEffect
        try {
            val effects = withContext(Dispatchers.Default) { LocalVideoEngine.buildVideoEffects(context, visualSettings) }
            activePlayer.setVideoEffects(effects)
            activePlayer.setVideoEffects(VideoFrameProcessor.REDRAW)
            previewError = null
        } catch (cancelled: CancellationException) { throw cancelled }
        catch (error: Exception) { previewError = error.message ?: "Video preview could not update" }
    }

    fun runPrimaryExport() {
        if (isExporting) return
        val uri = sourceUri ?: return
        val info = sourceInfo ?: return
        if (selectedTool == LocalVideoTool.GIF) return
        finishGesture()
        val exportSettings = working
        val exportTool = selectedTool
        player?.pause()
        isExporting = true
        exportJob = scope.launch {
            isExporting = true
            exportProgress = 0f
            errorMessage = null
            try {
                val result = when (exportTool) {
                    LocalVideoTool.SPLIT -> {
                        val segments = LocalVideoEngine.exportSplit(context, uri, info, exportSettings) { exportProgress = it }
                        val firstFailure = segments.firstOrNull { it.isFailure }?.exceptionOrNull()
                        if (firstFailure != null) Result.failure(firstFailure)
                        else Result.success(segments.last().getOrThrow())
                    }
                    LocalVideoTool.AUDIO -> LocalVideoEngine.extractAudio(context, uri, info, exportSettings) {
                        exportProgress = it
                    }
                    LocalVideoTool.FRAME -> LocalVideoEngine.exportFrame(context, uri, exportSettings.trimStartMs)
                    else -> LocalVideoEngine.exportVideo(context, uri, info, exportSettings) { exportProgress = it }
                }
                result.onSuccess { output = it }
                    .onFailure { errorMessage = it.message ?: "Export did not complete" }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } finally {
                isExporting = false
                exportJob = null
            }
        }
    }

    AlphaPicsTheme {
        AlphaPicsBackdrop(modifier.fillMaxSize()) {
            Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("video_studio")
        ) {
            VideoTopBar(
                canUndo = history.canUndo && !isExporting,
                canRedo = history.canRedo && !isExporting,
                onBack = onBack,
                onUndo = { finishGesture(); if (history.undo()) syncFromHistory() },
                onRedo = { finishGesture(); if (history.redo()) syncFromHistory() }
            )

            VideoCanvas(
                modifier = Modifier.weight(1f),
                sourceInfo = sourceInfo,
                previewFrame = previewFrame,
                player = player,
                showPlayer = isPlaying && sourceUri != null,
                isInspecting = isInspecting,
                errorMessage = errorMessage ?: previewError,
                settings = working,
                onChooseVideo = { videoPicker.launch(arrayOf("video/*")) },
                onPlayToggle = {
                    val activePlayer = player ?: return@VideoCanvas
                    if (isPlaying) activePlayer.pause() else {
                        if (activePlayer.playerError != null) activePlayer.prepare()
                        previewError = null
                        activePlayer.play()
                    }
                }
            )

            if (sourceInfo != null) {
                CompositionLocalProvider(LocalAlphaPicsInteractionFinished provides ::finishGesture) {
                    VideoInspector(
                        tool = selectedTool,
                        source = sourceInfo!!,
                        settings = working,
                        onGesture = ::updateGesture,
                        onCommit = ::commit,
                        onPickMusic = { musicPicker.launch(arrayOf("audio/*")) },
                        onPickSticker = { stickerPicker.launch(arrayOf("image/*")) }
                    )
                }
            }

            VideoToolRail(selectedTool = selectedTool, onSelect = { finishGesture(); selectedTool = it })

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AlphaPicsSpacing.Md, vertical = AlphaPicsSpacing.Sm),
                horizontalArrangement = Arrangement.spacedBy(AlphaPicsSpacing.Sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { videoPicker.launch(arrayOf("video/*")) },
                    enabled = !isExporting,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(if (sourceInfo == null) "Choose video" else "Replace") }
                Button(
                    onClick = { if (isExporting) exportJob?.cancel() else runPrimaryExport() },
                    enabled = sourceUri != null && sourceInfo != null &&
                        LocalVideoCapability.entries.first { it.tool == selectedTool }.supported,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("video_export"),
                    shape = AlphaPicsShapes.Medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isExporting) AlphaPicsColors.Danger else AlphaPicsColors.ElectricBlue
                    )
                ) {
                    if (isExporting) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("Cancel · ${(exportProgress * 100).toInt()}%")
                    } else {
                        Text(primaryActionLabel(selectedTool), fontWeight = FontWeight.Bold)
                    }
                }
            }

            output?.let { saved ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AlphaPicsSpacing.Md, vertical = 2.dp)
                        .testTag("video_export_success"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, null, tint = AlphaPicsColors.Cyan, modifier = Modifier.size(18.dp))
                    Text(
                        "Saved ${saved.filename}",
                        color = AlphaPicsColors.TextSecondary,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            }
        }
    }
}

@Composable
private fun VideoTopBar(
    canUndo: Boolean,
    canRedo: Boolean,
    onBack: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(horizontal = AlphaPicsSpacing.Sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = AlphaPicsColors.TextPrimary)
        }
        Column(Modifier.weight(1f)) {
            Text("Local Video", color = AlphaPicsColors.TextPrimary, fontWeight = FontWeight.ExtraBold)
            Text("Offline editor", color = AlphaPicsColors.Cyan, style = MaterialTheme.typography.labelSmall)
        }
        IconButton(onClick = onUndo, enabled = canUndo, modifier = Modifier.testTag("video_undo")) {
            Icon(
                Icons.AutoMirrored.Filled.Undo,
                "Undo",
                tint = if (canUndo) AlphaPicsColors.TextPrimary else AlphaPicsColors.TextTertiary
            )
        }
        IconButton(onClick = onRedo, enabled = canRedo, modifier = Modifier.testTag("video_redo")) {
            Icon(
                Icons.AutoMirrored.Filled.Redo,
                "Redo",
                tint = if (canRedo) AlphaPicsColors.TextPrimary else AlphaPicsColors.TextTertiary
            )
        }
    }
}

@Composable
private fun VideoCanvas(
    modifier: Modifier,
    sourceInfo: VideoSourceInfo?,
    previewFrame: Bitmap?,
    player: ExoPlayer?,
    showPlayer: Boolean,
    isInspecting: Boolean,
    errorMessage: String?,
    settings: LocalVideoSettings,
    onChooseVideo: () -> Unit,
    onPlayToggle: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AlphaPicsSpacing.Md, vertical = AlphaPicsSpacing.Xs)
            .clip(AlphaPicsShapes.Card)
            .background(AlphaPicsColors.DeepNavy)
            .border(1.dp, AlphaPicsColors.Border, AlphaPicsShapes.Card)
            .clipToBounds()
            .testTag(if (sourceInfo == null) "video_empty" else "video_canvas"),
        contentAlignment = Alignment.Center
    ) {
        when {
            sourceInfo == null -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AlphaPicsSpacing.Sm),
                modifier = Modifier.padding(AlphaPicsSpacing.Xl)
            ) {
                Icon(Icons.Default.Movie, null, tint = AlphaPicsColors.Cyan, modifier = Modifier.size(42.dp))
                Text("Edit video on this device", color = AlphaPicsColors.TextPrimary, fontWeight = FontWeight.Bold)
                Text(
                    "Trim, transform, style and export without uploading your media.",
                    color = AlphaPicsColors.TextSecondary,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
                Button(
                    onClick = onChooseVideo,
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AlphaPicsColors.ElectricBlue)
                ) { Text("Choose video") }
                errorMessage?.let { Text(it, color = AlphaPicsColors.Danger, style = MaterialTheme.typography.bodySmall) }
            }
            isInspecting -> CircularProgressIndicator(color = AlphaPicsColors.Cyan)
            player != null -> AndroidView(
                factory = { PlayerView(it).apply { useController = false; this.player = player } },
                update = { it.player = player },
                modifier = Modifier.fillMaxSize()
            )
            previewFrame != null -> Image(
                bitmap = previewFrame.asImageBitmap(),
                contentDescription = "Video preview",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = settings.rotationDegrees.toFloat() }
            )
            else -> CircularProgressIndicator(color = AlphaPicsColors.Cyan)
        }
        if (sourceInfo != null && !isInspecting) {
            errorMessage?.let {
                Text(it, color = AlphaPicsColors.Danger, style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.align(Alignment.TopCenter).padding(12.dp).testTag("video_preview_error"))
            }
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.58f))
                    .clickable(onClick = onPlayToggle)
                    .testTag("video_play_toggle"),
                contentAlignment = Alignment.Center
            ) {
                Icon(if (showPlayer) Icons.Default.Pause else Icons.Default.PlayArrow,
                    if (showPlayer) "Pause video" else "Play video", tint = Color.White)
            }
            Text(
                text = "${formatTime(settings.trimStartMs)} — ${formatTime(settings.trimEndMs)}",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.64f), AlphaPicsShapes.Small)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                color = Color.White,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun VideoToolRail(selectedTool: LocalVideoTool, onSelect: (LocalVideoTool) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = AlphaPicsSpacing.Md, vertical = AlphaPicsSpacing.Xs)
            .testTag("video_tool_rail"),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        LocalVideoTool.entries.forEach { tool ->
            val selected = tool == selectedTool
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(AlphaPicsShapes.Medium)
                    .background(if (selected) AlphaPicsColors.ElectricBlue else AlphaPicsColors.SurfaceRaised)
                    .border(1.dp, if (selected) AlphaPicsColors.Cyan else AlphaPicsColors.Border, AlphaPicsShapes.Medium)
                    .clickable { onSelect(tool) }
                    .padding(horizontal = 13.dp, vertical = 11.dp)
                    .testTag("video_tool_${tool.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    tool.label,
                    color = if (selected) Color.White else AlphaPicsColors.TextSecondary,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun VideoInspector(
    tool: LocalVideoTool,
    source: VideoSourceInfo,
    settings: LocalVideoSettings,
    onGesture: (LocalVideoSettings.() -> LocalVideoSettings) -> Unit,
    onCommit: (String, LocalVideoSettings.() -> LocalVideoSettings) -> Unit,
    onPickMusic: () -> Unit,
    onPickSticker: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 116.dp, max = 188.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AlphaPicsSpacing.Md, vertical = AlphaPicsSpacing.Xs)
            .testTag("video_inspector_${tool.name.lowercase()}"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(tool.label, color = AlphaPicsColors.TextPrimary, fontWeight = FontWeight.ExtraBold)
        when (tool) {
            LocalVideoTool.TRIM -> {
                AlphaPicsValueSlider(
                    "Start",
                    settings.trimStartMs.toFloat(),
                    { value -> onGesture { copy(trimStartMs = value.roundToLong()) } },
                    valueRange = 0f..(source.durationMs - 2).toFloat(),
                    valueFormatter = ::formatTimeValue
                )
                AlphaPicsValueSlider(
                    "End",
                    settings.trimEndMs.coerceAtMost(source.durationMs).toFloat(),
                    { value -> onGesture { copy(trimEndMs = value.roundToLong()) } },
                    valueRange = 2f..source.durationMs.toFloat(),
                    valueFormatter = ::formatTimeValue
                )
            }
            LocalVideoTool.SPLIT -> AlphaPicsValueSlider(
                "Split at",
                settings.splitAtMs.toFloat(),
                { value -> onGesture { copy(splitAtMs = value.roundToLong()) } },
                valueRange = 1f..(source.durationMs - 1).toFloat(),
                valueFormatter = ::formatTimeValue
            )
            LocalVideoTool.CROP -> AlphaPicsValueSlider(
                "Edge crop",
                settings.cropInsetPercent,
                { value -> onGesture { copy(cropInsetPercent = value) } },
                valueRange = 0f..45f,
                valueFormatter = { "${it.toInt()}%" }
            )
            LocalVideoTool.ROTATE -> ChoiceRow(
                values = listOf(0, 90, 180, 270),
                label = { "$it°" },
                selected = settings.rotationDegrees,
                onSelect = { value -> onCommit("Rotate") { copy(rotationDegrees = value) } },
                tag = "rotation"
            )
            LocalVideoTool.ASPECT -> ChoiceRow(
                values = VideoAspectRatio.entries,
                label = { it.label },
                selected = settings.aspectRatio,
                onSelect = { value -> onCommit("Aspect ratio") { copy(aspectRatio = value) } },
                tag = "aspect"
            )
            LocalVideoTool.SPEED -> AlphaPicsValueSlider(
                "Playback speed",
                settings.speed,
                { value -> onGesture { copy(speed = value) } },
                valueRange = 0.25f..4f,
                valueFormatter = { "${String.format(LocaleHolder.VALUE, "%.2f", it)}×" }
            )
            LocalVideoTool.MUTE -> ToggleChoice(
                enabled = settings.muted,
                enabledLabel = "Muted",
                disabledLabel = "Keep audio",
                onToggle = { onCommit("Mute") { copy(muted = !muted) } },
                tag = "mute"
            )
            LocalVideoTool.AUDIO -> Text(
                if (source.hasAudio) "Exports the trimmed source audio as M4A."
                else "No audio track was found in this video.",
                color = if (source.hasAudio) AlphaPicsColors.TextSecondary else AlphaPicsColors.Danger,
                style = MaterialTheme.typography.bodySmall
            )
            LocalVideoTool.MUSIC -> {
                Text(
                    if (settings.musicUri == null) "Add a local audio file. It loops to the video duration."
                    else "Press Play to hear the mix. Volume updates as you drag.",
                    color = AlphaPicsColors.TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
                Button(onClick = onPickMusic, modifier = Modifier.heightIn(min = 44.dp)) {
                    Text(if (settings.musicUri == null) "Choose music" else "Replace music")
                }
                if (settings.musicUri != null) {
                    AlphaPicsValueSlider(
                        "Music volume",
                        settings.musicVolume,
                        { onGesture { copy(musicVolume = it) } },
                        valueRange = 0f..100f,
                        valueFormatter = { "${it.toInt()}%" }
                    )
                }
            }
            LocalVideoTool.TEXT -> {
                ToggleChoice(
                    enabled = settings.textEnabled,
                    enabledLabel = "Text on",
                    disabledLabel = "Text off",
                    onToggle = { onCommit("Text overlay") { copy(textEnabled = !textEnabled) } },
                    tag = "text"
                )
                if (settings.textEnabled) {
                    androidx.compose.material3.OutlinedTextField(
                        value = settings.text,
                        onValueChange = { value -> onGesture { copy(text = value) } },
                        label = { Text("Overlay text") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("video_text_input")
                    )
                }
            }
            LocalVideoTool.STICKERS -> {
                ChoiceRow(
                    values = VideoSticker.entries,
                    label = { it.label },
                    selected = settings.sticker,
                    onSelect = { value -> onCommit("Sticker") { copy(sticker = value, stickerUri = null) } },
                    tag = "sticker"
                )
                OutlinedButton(onClick = onPickSticker, modifier = Modifier.heightIn(min = 44.dp)) {
                    Text(if (settings.stickerUri == null) "Choose image sticker" else "Replace image sticker")
                }
            }
            LocalVideoTool.TRANSITIONS -> HonestUnavailable(
                "Hard cut is used for Split. Crossfade is not supported by the current local Media3 composition engine."
            )
            LocalVideoTool.FILTERS -> ChoiceRow(
                values = VideoFilter.entries,
                label = { it.label },
                selected = settings.filter,
                onSelect = { value -> onCommit("Filter") { copy(filter = value) } },
                tag = "filter"
            )
            LocalVideoTool.COLOR -> {
                AlphaPicsValueSlider("Exposure", settings.exposure, { onGesture { copy(exposure = it) } })
                AlphaPicsValueSlider("Contrast", settings.contrast, { onGesture { copy(contrast = it) } })
                AlphaPicsValueSlider("Saturation", settings.saturation, { onGesture { copy(saturation = it) } })
            }
            LocalVideoTool.FRAME -> Text(
                "Exports an original-source JPEG frame at the current trim start time.",
                color = AlphaPicsColors.TextSecondary,
                style = MaterialTheme.typography.bodySmall
            )
            LocalVideoTool.GIF -> HonestUnavailable(
                "Animated GIF export is unavailable: Android Media3 has no audited GIF encoder. Export a frame or MP4 instead."
            )
        }
    }
}

@Composable
private fun <T> ChoiceRow(
    values: List<T>,
    label: (T) -> String,
    selected: T,
    onSelect: (T) -> Unit,
    tag: String
) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        values.forEach { value ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .clip(AlphaPicsShapes.Small)
                    .background(if (isSelected) AlphaPicsColors.ElectricBlue else AlphaPicsColors.SurfaceRaised)
                    .clickable { onSelect(value) }
                    .padding(horizontal = 12.dp, vertical = 9.dp)
                    .testTag("video_${tag}_${label(value).lowercase().replace(' ', '_')}")
            ) {
                Text(label(value), color = if (isSelected) Color.White else AlphaPicsColors.TextSecondary)
            }
        }
    }
}

@Composable
private fun ToggleChoice(
    enabled: Boolean,
    enabledLabel: String,
    disabledLabel: String,
    onToggle: () -> Unit,
    tag: String
) {
    Box(
        modifier = Modifier
            .heightIn(min = 44.dp)
            .clip(AlphaPicsShapes.Small)
            .background(if (enabled) AlphaPicsColors.ElectricBlue else AlphaPicsColors.SurfaceRaised)
            .clickable(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("video_$tag")
    ) {
        Text(if (enabled) enabledLabel else disabledLabel, color = if (enabled) Color.White else AlphaPicsColors.TextSecondary)
    }
}

@Composable
private fun HonestUnavailable(message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AlphaPicsColors.SurfaceRaised, AlphaPicsShapes.Medium)
            .border(1.dp, AlphaPicsColors.Border, AlphaPicsShapes.Medium)
            .padding(AlphaPicsSpacing.Sm)
    ) {
        Text("Unavailable", color = AlphaPicsColors.Violet, fontWeight = FontWeight.Bold)
        Text(message, color = AlphaPicsColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
    }
}

private fun primaryActionLabel(tool: LocalVideoTool): String = when (tool) {
    LocalVideoTool.SPLIT -> "Export 2 clips"
    LocalVideoTool.AUDIO -> "Extract audio"
    LocalVideoTool.FRAME -> "Export frame"
    LocalVideoTool.GIF -> "GIF unavailable"
    else -> "Export video"
}

private fun formatTimeValue(value: Float): String = formatTime(value.roundToLong())

private fun formatTime(milliseconds: Long): String {
    if (milliseconds == Long.MAX_VALUE) return "End"
    val totalSeconds = milliseconds.coerceAtLeast(0) / 1_000
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

private object LocaleHolder {
    val VALUE: java.util.Locale = java.util.Locale.US
}
