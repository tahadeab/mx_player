package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.db.MediaItemEntity
import com.example.data.model.AspectRatioType
import com.example.data.model.DecoderType
import com.example.data.model.SubtitleTrack
import com.example.ui.components.GestureHUDOverlay
import com.example.ui.components.SubtitleViewOverlay
import com.example.ui.components.VideoPlayerOverlay
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerActivityScreen(
    mediaItem: MediaItemEntity,
    isPlaying: Boolean,
    currentPositionMs: Long,
    decoderType: DecoderType,
    aspectRatio: AspectRatioType,
    playbackSpeed: Float,
    volumePercent: Int,
    brightnessPercent: Float,
    isScreenLocked: Boolean,
    subtitleTrack: SubtitleTrack?,
    subtitleDelayMs: Long,
    onTogglePlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onSeekByOffset: (Long) -> Unit,
    onToggleDecoder: () -> Unit,
    onCycleAspectRatio: () -> Unit,
    onSpeedSelected: (Float) -> Unit,
    onOpenSpeedSheet: () -> Unit = {},
    onVolumeChanged: (Int) -> Unit,
    onBrightnessChanged: (Float) -> Unit,
    onToggleLock: () -> Unit,
    onOpenAudioSubSheet: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenInfo: () -> Unit,
    onToggleBackgroundPlay: () -> Unit,
    onBack: () -> Unit,
    formatTime: (Long) -> String
) {
    val context = LocalContext.current
    var isOverlayVisible by remember { mutableStateOf(true) }

    // HUD Temporary State
    var hudBrightness by remember { mutableStateOf<Float?>(null) }
    var hudVolume by remember { mutableStateOf<Int?>(null) }
    var hudSeekDiffText by remember { mutableStateOf<String?>(null) }
    var hudSeekTargetTimeText by remember { mutableStateOf<String?>(null) }
    var doubleTapRewind by remember { mutableStateOf(false) }
    var doubleTapForward by remember { mutableStateOf(false) }
    var resumedBannerText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (currentPositionMs > 1000L) {
            resumedBannerText = "Resumed from ${formatTime(currentPositionMs)}"
            delay(3500)
            resumedBannerText = null
        }
    }

    // ExoPlayer Setup
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.parse(mediaItem.uri)))
            prepare()
            seekTo(currentPositionMs)
            playWhenReady = true
        }
    }

    // Auto-update playback speed & volume on ExoPlayer
    LaunchedEffect(playbackSpeed) {
        exoPlayer.setPlaybackSpeed(playbackSpeed)
    }

    LaunchedEffect(volumePercent) {
        val gain = (volumePercent / 100f).coerceAtMost(2.0f)
        exoPlayer.volume = gain
    }

    LaunchedEffect(isPlaying) {
        if (isPlaying) exoPlayer.play() else exoPlayer.pause()
    }

    // Track playback position
    var realPosMs by remember { mutableLongStateOf(currentPositionMs) }
    var durationMs by remember { mutableLongStateOf(if (mediaItem.durationMs > 0) mediaItem.durationMs else 1000L) }

    LaunchedEffect(exoPlayer) {
        while (true) {
            if (exoPlayer.isPlaying) {
                realPosMs = exoPlayer.currentPosition
                if (exoPlayer.duration > 0) {
                    durationMs = exoPlayer.duration
                }
                onSeek(realPosMs)
            }
            delay(500)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            val finalPos = exoPlayer.currentPosition
            if (finalPos > 0L) {
                onSeek(finalPos)
            }
            exoPlayer.release()
        }
    }

    // Controls Overlay Auto-hide Timer
    LaunchedEffect(isOverlayVisible) {
        if (isOverlayVisible && !isScreenLocked) {
            delay(4000)
            isOverlayVisible = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("full_video_player_container")
            .pointerInput(isScreenLocked) {
                if (isScreenLocked) {
                    detectTapGestures(
                        onTap = { isOverlayVisible = !isOverlayVisible }
                    )
                    return@pointerInput
                }
                detectTapGestures(
                    onTap = {
                        isOverlayVisible = !isOverlayVisible
                    },
                    onDoubleTap = { offset ->
                        val screenWidth = size.width
                        if (offset.x < screenWidth / 2) {
                            // Double tap Left: Rewind 10s
                            val target = (exoPlayer.currentPosition - 10000L).coerceAtLeast(0L)
                            onSeek(target)
                            exoPlayer.seekTo(target)
                            doubleTapRewind = true
                        } else {
                            // Double tap Right: Forward 10s
                            val target = (exoPlayer.currentPosition + 10000L).coerceAtMost(durationMs)
                            onSeek(target)
                            exoPlayer.seekTo(target)
                            doubleTapForward = true
                        }
                    }
                )
            }
            .pointerInput(isScreenLocked, brightnessPercent, volumePercent) {
                if (isScreenLocked) return@pointerInput

                var initialX = 0f
                var initialY = 0f
                var dragStartPosMs = 0L
                var dragStartBrightness = 0f
                var dragStartVolume = 0
                var accumulatedDx = 0f
                var accumulatedDy = 0f
                var dragType = 0 // 0: Undetermined, 1: Brightness (Left), 2: Volume (Right), 3: Horizontal Seek

                detectDragGestures(
                    onDragStart = { offset ->
                        initialX = offset.x
                        initialY = offset.y
                        dragStartPosMs = exoPlayer.currentPosition
                        dragStartBrightness = brightnessPercent
                        dragStartVolume = volumePercent
                        accumulatedDx = 0f
                        accumulatedDy = 0f
                        dragType = 0
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val screenWidth = size.width
                        accumulatedDx += dragAmount.x
                        accumulatedDy += dragAmount.y

                        if (dragType == 0) {
                            val absX = kotlin.math.abs(accumulatedDx)
                            val absY = kotlin.math.abs(accumulatedDy)
                            if (absX > 16f || absY > 16f) {
                                if (absX > absY) {
                                    dragType = 3 // Horizontal Seek
                                } else if (initialX < screenWidth / 2) {
                                    dragType = 1 // Brightness (Left half)
                                } else {
                                    dragType = 2 // Volume (Right half)
                                }
                            }
                        }

                        when (dragType) {
                            1 -> {
                                // Brightness: Vertical swipe on left side
                                val delta = -accumulatedDy / 350f
                                val newB = (dragStartBrightness + delta).coerceIn(0f, 1f)
                                onBrightnessChanged(newB)
                                hudBrightness = newB
                            }
                            2 -> {
                                // Volume: Vertical swipe on right side
                                val deltaVol = (-accumulatedDy / 3f).toInt()
                                val newV = (dragStartVolume + deltaVol).coerceIn(0, 200)
                                onVolumeChanged(newV)
                                hudVolume = newV
                            }
                            3 -> {
                                // Horizontal Seek
                                val offsetMs = (accumulatedDx * 120L).toLong()
                                val target = (dragStartPosMs + offsetMs).coerceIn(0L, durationMs)
                                val diffSecs = ((target - dragStartPosMs) / 1000).toInt()
                                hudSeekDiffText = if (diffSecs >= 0) "+${diffSecs}s" else "${diffSecs}s"
                                hudSeekTargetTimeText = "[ ${formatTime(target)} / ${formatTime(durationMs)} ]"
                                onSeek(target)
                                exoPlayer.seekTo(target)
                            }
                        }
                    },
                    onDragEnd = {
                        hudBrightness = null
                        hudVolume = null
                        hudSeekDiffText = null
                        hudSeekTargetTimeText = null
                    },
                    onDragCancel = {
                        hudBrightness = null
                        hudVolume = null
                        hudSeekDiffText = null
                        hudSeekTargetTimeText = null
                    }
                )
            }
    ) {
        // Player Surface View
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false // Custom MX Player Compose controls used
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Subtitle Render Overlay
        SubtitleViewOverlay(
            currentPositionMs = realPosMs,
            subtitleTrack = subtitleTrack,
            delayMs = subtitleDelayMs
        )

        // HUD Overlay (Brightness, Volume, Seek scrub, Double-tap)
        GestureHUDOverlay(
            brightnessPercent = hudBrightness,
            volumePercent = hudVolume,
            seekScrubDiffText = hudSeekDiffText,
            seekTargetTimeText = hudSeekTargetTimeText,
            doubleTapRewind = doubleTapRewind,
            doubleTapForward = doubleTapForward
        )

        // Resumed Playback Notification Banner
        AnimatedVisibility(
            visible = resumedBannerText != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 70.dp)
        ) {
            resumedBannerText?.let { text ->
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = text,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Reset double tap animations after 600ms
        LaunchedEffect(doubleTapRewind, doubleTapForward) {
            if (doubleTapRewind || doubleTapForward) {
                delay(600)
                doubleTapRewind = false
                doubleTapForward = false
            }
        }

        // MX Player Full Controls Overlay
        VideoPlayerOverlay(
            isVisible = isOverlayVisible,
            title = mediaItem.title,
            isPlaying = isPlaying,
            currentPositionMs = realPosMs,
            durationMs = durationMs,
            decoderType = decoderType,
            aspectRatio = aspectRatio,
            playbackSpeed = playbackSpeed,
            isScreenLocked = isScreenLocked,
            onTogglePlayPause = onTogglePlayPause,
            onSeek = { target ->
                onSeek(target)
                exoPlayer.seekTo(target)
            },
            onSeekByOffset = { offset ->
                val target = (exoPlayer.currentPosition + offset).coerceIn(0L, durationMs)
                onSeek(target)
                exoPlayer.seekTo(target)
            },
            onToggleDecoder = onToggleDecoder,
            onCycleAspectRatio = onCycleAspectRatio,
            onSpeedSelected = onSpeedSelected,
            onOpenSpeedSheet = onOpenSpeedSheet,
            onToggleLock = onToggleLock,
            onOpenAudioSubSheet = onOpenAudioSubSheet,
            onOpenEqualizer = onOpenEqualizer,
            onOpenInfo = onOpenInfo,
            onToggleBackgroundPlay = onToggleBackgroundPlay,
            onBack = onBack,
            formatTime = formatTime
        )
    }
}
