package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.db.MediaItemEntity
import com.example.data.model.DecoderType
import com.example.ui.components.AudioSubtitleSelectorSheet
import com.example.ui.components.EqualizerSheet
import com.example.ui.components.PlaybackSpeedSheet
import com.example.ui.components.MXBottomNav
import com.example.ui.components.MXNavTab
import com.example.ui.components.MXTopBar
import com.example.ui.components.NetworkStreamDialog
import com.example.ui.components.PrivateVaultDialog
import com.example.ui.components.VideoInfoDialog
import com.example.ui.components.VideoTrimmerDialog
import com.example.ui.screens.AllVideosScreen
import com.example.ui.screens.AudioPlayerScreen
import com.example.ui.screens.FolderDetailScreen
import com.example.ui.screens.LocalFoldersScreen
import com.example.ui.screens.OnlineStreamsScreen
import com.example.ui.screens.PrivateVaultScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VideoPlayerActivityScreen
import com.example.ui.theme.MXPlayerTheme
import com.example.ui.viewmodel.MXPlayerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MXPlayerViewModel = viewModel()
            val themeMode by viewModel.themeMode.collectAsState()

            MXPlayerTheme(themeMode = themeMode) {
                MXPlayerApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MXPlayerApp(viewModel: MXPlayerViewModel) {
    val allVideos by viewModel.allVideos.collectAsState()
    val allAudio by viewModel.allAudio.collectAsState()
    val vaultMedia by viewModel.vaultMedia.collectAsState()
    val filteredVideos by viewModel.filteredVideos.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedFolder by viewModel.selectedFolderName.collectAsState()

    val activeMediaItem by viewModel.currentMediaItem.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val positionMs by viewModel.playbackPositionMs.collectAsState()
    val durationMs by viewModel.durationMs.collectAsState()
    val speed by viewModel.playbackSpeed.collectAsState()
    val decoderType by viewModel.decoderType.collectAsState()
    val aspectRatio by viewModel.aspectRatio.collectAsState()
    val volumePercent by viewModel.volumePercent.collectAsState()
    val brightnessPercent by viewModel.brightnessPercent.collectAsState()
    val isScreenLocked by viewModel.isScreenLocked.collectAsState()

    val availableSubtitles by viewModel.availableSubtitles.collectAsState()
    val selectedSubtitle by viewModel.selectedSubtitle.collectAsState()
    val subtitleDelayMs by viewModel.subtitleDelayMs.collectAsState()
    val availableAudio by viewModel.availableAudioTracks.collectAsState()
    val selectedAudio by viewModel.selectedAudioTrack.collectAsState()
    val equalizerPreset by viewModel.equalizerPreset.collectAsState()

    val isVaultUnlocked by viewModel.isVaultUnlocked.collectAsState()

    // Modals
    val showInfoModal by viewModel.showInfoModal.collectAsState()
    val showNetworkStreamDialog by viewModel.showNetworkStreamDialog.collectAsState()
    val showEqualizerSheet by viewModel.showEqualizerSheet.collectAsState()
    val showPlaybackSpeedSheet by viewModel.showPlaybackSpeedSheet.collectAsState()
    val showAudioSubSheet by viewModel.showAudioSubSheet.collectAsState()
    val showVaultPinDialog by viewModel.showVaultPinDialog.collectAsState()
    val showTrimmerDialog by viewModel.showTrimmerDialog.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()

    var currentTab by remember { mutableStateOf(MXNavTab.FOLDERS) }

    // If active MediaItem is set, show Fullscreen Video Player!
    if (activeMediaItem != null && activeMediaItem!!.isVideo) {
        VideoPlayerActivityScreen(
            mediaItem = activeMediaItem!!,
            isPlaying = isPlaying,
            currentPositionMs = positionMs,
            decoderType = decoderType,
            aspectRatio = aspectRatio,
            playbackSpeed = speed,
            volumePercent = volumePercent,
            brightnessPercent = brightnessPercent,
            isScreenLocked = isScreenLocked,
            subtitleTrack = selectedSubtitle,
            subtitleDelayMs = subtitleDelayMs,
            onTogglePlayPause = { viewModel.togglePlayPause() },
            onSeek = { viewModel.seekTo(it) },
            onSeekByOffset = { viewModel.seekByOffset(it) },
            onToggleDecoder = {
                val next = when (decoderType) {
                    DecoderType.HW_PLUS -> DecoderType.HW
                    DecoderType.HW -> DecoderType.SW
                    DecoderType.SW -> DecoderType.HW_PLUS
                }
                viewModel.setDecoderType(next)
            },
            onCycleAspectRatio = { viewModel.cycleAspectRatio() },
            onSpeedSelected = { viewModel.setPlaybackSpeed(it) },
            onOpenSpeedSheet = { viewModel.openPlaybackSpeedSheet() },
            onVolumeChanged = { viewModel.setVolume(it) },
            onBrightnessChanged = { viewModel.setBrightness(it) },
            onToggleLock = { viewModel.toggleScreenLock() },
            onOpenAudioSubSheet = { viewModel.openAudioSubSheet() },
            onOpenEqualizer = { viewModel.openEqualizerSheet() },
            onOpenInfo = { viewModel.openVideoInfo(activeMediaItem!!) },
            onToggleBackgroundPlay = { /* Background play mode */ },
            onBack = { viewModel.playMedia(activeMediaItem!!.copy(id = "none")) }, // Exit player
            formatTime = { viewModel.formatTimeMs(it) }
        )
    } else {
        Scaffold(
            topBar = {
                MXTopBar(
                    title = when (currentTab) {
                        MXNavTab.FOLDERS -> selectedFolder ?: "Folders"
                        MXNavTab.ALL_VIDEOS -> "All Videos"
                        MXNavTab.ONLINE -> "Online Streams"
                        MXNavTab.MUSIC -> "MX Music"
                        MXNavTab.SETTINGS -> "Settings"
                    },
                    subtitle = when (currentTab) {
                        MXNavTab.FOLDERS -> if (selectedFolder != null) "${filteredVideos.size} items" else "${allVideos.size} total videos"
                        MXNavTab.ALL_VIDEOS -> "${filteredVideos.size} videos"
                        MXNavTab.ONLINE -> "Trending HLS & Web Streams"
                        MXNavTab.MUSIC -> "${allAudio.size} songs"
                        MXNavTab.SETTINGS -> "Preferences & Hardware"
                    },
                    searchQuery = searchQuery,
                    onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                    onOpenNetworkStream = { viewModel.openNetworkStreamDialog() },
                    onOpenVault = { viewModel.openVaultPinDialog() },
                    onOpenEqualizer = { viewModel.openEqualizerSheet() },
                    onSortOptionSelected = { sort ->
                        // Sort logic
                    },
                    onBackClick = if (selectedFolder != null && currentTab == MXNavTab.FOLDERS) {
                        { viewModel.selectFolder(null) }
                    } else null
                )
            },
            bottomBar = {
                MXBottomNav(
                    currentTab = currentTab,
                    onTabSelected = {
                        if (it == MXNavTab.FOLDERS) viewModel.selectFolder(null)
                        currentTab = it
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    MXNavTab.FOLDERS -> {
                        if (selectedFolder != null) {
                            FolderDetailScreen(
                                folderName = selectedFolder!!,
                                videos = filteredVideos,
                                onBack = { viewModel.selectFolder(null) },
                                onPlayVideo = { viewModel.playMedia(it) },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onMoveToVault = { viewModel.moveToVault(it) },
                                onOpenInfo = { viewModel.openVideoInfo(it) },
                                onOpenTrimmer = { viewModel.openTrimmerDialog(it) },
                                onDeleteVideo = { viewModel.deleteMediaItem(it) },
                                formatTime = { viewModel.formatTimeMs(it) },
                                formatSize = { viewModel.formatFileSize(it) }
                            )
                        } else {
                            LocalFoldersScreen(
                                videos = filteredVideos,
                                onFolderClick = { folder -> viewModel.selectFolder(folder) },
                                formatSize = { viewModel.formatFileSize(it) }
                            )
                        }
                    }

                    MXNavTab.ALL_VIDEOS -> {
                        AllVideosScreen(
                            videos = filteredVideos,
                            onPlayVideo = { viewModel.playMedia(it) },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onMoveToVault = { viewModel.moveToVault(it) },
                            onOpenInfo = { viewModel.openVideoInfo(it) },
                            onOpenTrimmer = { viewModel.openTrimmerDialog(it) },
                            onDeleteVideo = { viewModel.deleteMediaItem(it) },
                            formatTime = { viewModel.formatTimeMs(it) },
                            formatSize = { viewModel.formatFileSize(it) }
                        )
                    }

                    MXNavTab.ONLINE -> {
                        OnlineStreamsScreen(
                            onPlayStream = { url, title -> viewModel.playNetworkStream(url, title) },
                            onOpenNetworkStreamDialog = { viewModel.openNetworkStreamDialog() }
                        )
                    }

                    MXNavTab.MUSIC -> {
                        AudioPlayerScreen(
                            audioFiles = allAudio,
                            activeAudio = activeMediaItem,
                            isPlaying = isPlaying,
                            currentPosMs = positionMs,
                            durationMs = durationMs,
                            onPlayAudio = { viewModel.playMedia(it) },
                            onTogglePlayPause = { viewModel.togglePlayPause() },
                            onSeek = { viewModel.seekTo(it) },
                            onOpenEqualizer = { viewModel.openEqualizerSheet() },
                            formatTime = { viewModel.formatTimeMs(it) }
                        )
                    }

                    MXNavTab.SETTINGS -> {
                        SettingsScreen(
                            currentDecoder = decoderType,
                            currentTheme = themeMode,
                            onDecoderChanged = { viewModel.setDecoderType(it) },
                            onThemeChanged = { viewModel.setThemeMode(it) },
                            onOpenEqualizer = { viewModel.openEqualizerSheet() }
                        )
                    }
                }
            }
        }
    }

    // --- OVERLAY DIALOGS & SHEETS ---

    if (showInfoModal != null) {
        VideoInfoDialog(
            item = showInfoModal!!,
            formatTime = { viewModel.formatTimeMs(it) },
            formatSize = { viewModel.formatFileSize(it) },
            onDismiss = { viewModel.closeVideoInfo() }
        )
    }

    if (showNetworkStreamDialog) {
        NetworkStreamDialog(
            onPlayStream = { url, title -> viewModel.playNetworkStream(url, title) },
            onDismiss = { viewModel.closeNetworkStreamDialog() }
        )
    }

    if (showEqualizerSheet) {
        EqualizerSheet(
            activePreset = equalizerPreset,
            onPresetSelected = { viewModel.setEqualizerPreset(it) },
            onDismiss = { viewModel.closeEqualizerSheet() }
        )
    }

    if (showPlaybackSpeedSheet) {
        PlaybackSpeedSheet(
            currentSpeed = speed,
            onSpeedSelected = { viewModel.setPlaybackSpeed(it) },
            onDismiss = { viewModel.closePlaybackSpeedSheet() }
        )
    }

    if (showAudioSubSheet) {
        AudioSubtitleSelectorSheet(
            availableSubtitles = availableSubtitles,
            selectedSubtitle = selectedSubtitle,
            subtitleDelayMs = subtitleDelayMs,
            availableAudioTracks = availableAudio,
            selectedAudioTrack = selectedAudio,
            volumePercent = volumePercent,
            onSelectSubtitle = { viewModel.selectSubtitle(it) },
            onLoadLocalSrt = { name, content -> viewModel.loadLocalSrtFile(name, content) },
            onAdjustSubtitleDelay = { viewModel.adjustSubtitleDelay(it) },
            onSelectAudioTrack = { viewModel.selectAudioTrack(it) },
            onVolumeChange = { viewModel.setVolume(it) },
            onDismiss = { viewModel.closeAudioSubSheet() }
        )
    }

    if (showVaultPinDialog) {
        PrivateVaultDialog(
            onUnlock = { pin ->
                val ok = viewModel.unlockVault(pin)
                if (ok) currentTab = MXNavTab.ALL_VIDEOS // or open vault view
                ok
            },
            onDismiss = { viewModel.closeVaultPinDialog() }
        )
    }

    if (showTrimmerDialog != null) {
        VideoTrimmerDialog(
            item = showTrimmerDialog!!,
            formatTime = { viewModel.formatTimeMs(it) },
            onDismiss = { viewModel.closeTrimmerDialog() }
        )
    }
}
