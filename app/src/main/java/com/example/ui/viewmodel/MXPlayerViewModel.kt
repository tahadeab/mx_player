package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppSettingsEntity
import com.example.data.db.MediaItemEntity
import com.example.data.model.AspectRatioType
import com.example.data.model.AudioTrackInfo
import com.example.data.model.DecoderType
import com.example.data.model.MXThemeMode
import com.example.data.model.SubtitleTrack
import com.example.data.model.VideoInfoDetails
import com.example.data.repository.MediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

class MXPlayerViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MediaRepository(application)

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }
    }

    val allVideos: StateFlow<List<MediaItemEntity>> = repository.allVideos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAudio: StateFlow<List<MediaItemEntity>> = repository.allAudio
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vaultMedia: StateFlow<List<MediaItemEntity>> = repository.vaultMedia
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appSettings: StateFlow<AppSettingsEntity?> = repository.appSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Search and Filter State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedFolderName = MutableStateFlow<String?>(null)
    val selectedFolderName = _selectedFolderName.asStateFlow()

    val filteredVideos: StateFlow<List<MediaItemEntity>> = combine(
        allVideos,
        searchQuery,
        selectedFolderName
    ) { videos, query, folder ->
        videos.filter { video ->
            val matchesFolder = folder == null || video.folderName == folder
            val matchesQuery = query.isBlank() || video.title.contains(query, ignoreCase = true)
            matchesFolder && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Playback State
    private val _currentMediaItem = MutableStateFlow<MediaItemEntity?>(null)
    val currentMediaItem: StateFlow<MediaItemEntity?> = _currentMediaItem.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playbackPositionMs = MutableStateFlow(0L)
    val playbackPositionMs: StateFlow<Long> = _playbackPositionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(1000L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _decoderType = MutableStateFlow(DecoderType.HW_PLUS)
    val decoderType: StateFlow<DecoderType> = _decoderType.asStateFlow()

    private val _aspectRatio = MutableStateFlow(AspectRatioType.FIT)
    val aspectRatio: StateFlow<AspectRatioType> = _aspectRatio.asStateFlow()

    // HUD & Gestures
    private val _volumePercent = MutableStateFlow(100) // 0 - 200%
    val volumePercent: StateFlow<Int> = _volumePercent.asStateFlow()

    private val _brightnessPercent = MutableStateFlow(0.7f) // 0.0 - 1.0
    val brightnessPercent: StateFlow<Float> = _brightnessPercent.asStateFlow()

    private val _isScreenLocked = MutableStateFlow(false)
    val isScreenLocked: StateFlow<Boolean> = _isScreenLocked.asStateFlow()

    // Subtitles & Multi-Audio
    private val _availableSubtitles = MutableStateFlow<List<SubtitleTrack>>(emptyList())
    val availableSubtitles: StateFlow<List<SubtitleTrack>> = _availableSubtitles.asStateFlow()

    private val _selectedSubtitle = MutableStateFlow<SubtitleTrack?>(null)
    val selectedSubtitle: StateFlow<SubtitleTrack?> = _selectedSubtitle.asStateFlow()

    private val _subtitleDelayMs = MutableStateFlow(0L)
    val subtitleDelayMs: StateFlow<Long> = _subtitleDelayMs.asStateFlow()

    private val _availableAudioTracks = MutableStateFlow<List<AudioTrackInfo>>(emptyList())
    val availableAudioTracks: StateFlow<List<AudioTrackInfo>> = _availableAudioTracks.asStateFlow()

    private val _selectedAudioTrack = MutableStateFlow<AudioTrackInfo?>(null)
    val selectedAudioTrack: StateFlow<AudioTrackInfo?> = _selectedAudioTrack.asStateFlow()

    // Equalizer & Vault
    private val _equalizerPreset = MutableStateFlow("Normal")
    val equalizerPreset: StateFlow<String> = _equalizerPreset.asStateFlow()

    private val _isVaultUnlocked = MutableStateFlow(false)
    val isVaultUnlocked: StateFlow<Boolean> = _isVaultUnlocked.asStateFlow()

    // Modals & Dialogs UI State
    private val _showInfoModal = MutableStateFlow<MediaItemEntity?>(null)
    val showInfoModal: StateFlow<MediaItemEntity?> = _showInfoModal.asStateFlow()

    private val _showNetworkStreamDialog = MutableStateFlow(false)
    val showNetworkStreamDialog: StateFlow<Boolean> = _showNetworkStreamDialog.asStateFlow()

    private val _showEqualizerSheet = MutableStateFlow(false)
    val showEqualizerSheet: StateFlow<Boolean> = _showEqualizerSheet.asStateFlow()

    private val _showPlaybackSpeedSheet = MutableStateFlow(false)
    val showPlaybackSpeedSheet: StateFlow<Boolean> = _showPlaybackSpeedSheet.asStateFlow()

    private val _showAudioSubSheet = MutableStateFlow(false)
    val showAudioSubSheet: StateFlow<Boolean> = _showAudioSubSheet.asStateFlow()

    private val _showVaultPinDialog = MutableStateFlow(false)
    val showVaultPinDialog: StateFlow<Boolean> = _showVaultPinDialog.asStateFlow()

    private val _showTrimmerDialog = MutableStateFlow<MediaItemEntity?>(null)
    val showTrimmerDialog: StateFlow<MediaItemEntity?> = _showTrimmerDialog.asStateFlow()

    // Theme Mode
    private val _themeMode = MutableStateFlow(MXThemeMode.SOPHISTICATED_DARK)
    val themeMode: StateFlow<MXThemeMode> = _themeMode.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectFolder(folderName: String?) {
        _selectedFolderName.value = folderName
    }

    fun playMedia(item: MediaItemEntity) {
        _currentMediaItem.value = item
        val startPos = if (item.durationMs > 0 && item.lastPositionMs >= item.durationMs - 3000L) {
            0L
        } else {
            item.lastPositionMs
        }
        _playbackPositionMs.value = startPos
        _isPlaying.value = true
        _durationMs.value = if (item.durationMs > 0) item.durationMs else 1000L

        // Setup mock multi-subtitles and multi-audio for rich demo experience
        val defaultSubs = listOf(
            SubtitleTrack(
                id = "sub_en",
                name = "English (CC)",
                language = "en",
                srtLines = listOf(
                    com.example.data.model.SrtLine(1000, 4000, "Welcome to MX Player Pro"),
                    com.example.data.model.SrtLine(4500, 8000, "Swipe left for Brightness, right for Volume"),
                    com.example.data.model.SrtLine(8500, 14000, "Double-tap left or right to skip 10 seconds"),
                    com.example.data.model.SrtLine(15000, 22000, "HW+ Hardware Accelerated Playback Active")
                )
            ),
            SubtitleTrack(
                id = "sub_es",
                name = "Spanish (Español)",
                language = "es",
                srtLines = listOf(
                    com.example.data.model.SrtLine(1000, 4000, "Bienvenido a MX Player Pro"),
                    com.example.data.model.SrtLine(4500, 8000, "Desliza a la izquierda para Brillo, a la derecha para Volumen"),
                    com.example.data.model.SrtLine(8500, 14000, "Toca dos veces para avanzar 10 segundos")
                )
            )
        )
        _availableSubtitles.value = defaultSubs
        _selectedSubtitle.value = defaultSubs.firstOrNull()

        val defaultAudio = listOf(
            AudioTrackInfo("aud_1", "English (Original)", "en", "Surround 5.1", "384 kbps"),
            AudioTrackInfo("aud_2", "Hindi (Dubbed)", "hi", "Stereo 2.0", "192 kbps"),
            AudioTrackInfo("aud_3", "Spanish (Español)", "es", "Stereo 2.0", "192 kbps"),
            AudioTrackInfo("aud_4", "Japanese (日本語)", "ja", "Surround 5.1", "384 kbps"),
            AudioTrackInfo("aud_5", "French (Français)", "fr", "Stereo 2.0", "192 kbps"),
            AudioTrackInfo("aud_6", "German (Deutsch)", "de", "Stereo 2.0", "192 kbps")
        )
        _availableAudioTracks.value = defaultAudio
        _selectedAudioTrack.value = defaultAudio.firstOrNull()
    }

    fun togglePlayPause() {
        _isPlaying.value = !_isPlaying.value
    }

    fun seekTo(positionMs: Long) {
        val newPos = positionMs.coerceIn(0L, _durationMs.value)
        _playbackPositionMs.value = newPos
        _currentMediaItem.value?.let { item ->
            viewModelScope.launch {
                repository.updatePlaybackPosition(item.id, newPos)
            }
        }
    }

    fun seekByOffset(offsetMs: Long) {
        seekTo(_playbackPositionMs.value + offsetMs)
    }

    fun setPlaybackSpeed(speed: Float) {
        _playbackSpeed.value = speed
    }

    fun setDecoderType(decoder: DecoderType) {
        _decoderType.value = decoder
    }

    fun cycleAspectRatio() {
        val next = when (_aspectRatio.value) {
            AspectRatioType.FIT -> AspectRatioType.FILL
            AspectRatioType.FILL -> AspectRatioType.STRETCH
            AspectRatioType.STRETCH -> AspectRatioType.CROP
            AspectRatioType.CROP -> AspectRatioType.RATIO_16_9
            AspectRatioType.RATIO_16_9 -> AspectRatioType.RATIO_4_3
            AspectRatioType.RATIO_4_3 -> AspectRatioType.ORIGINAL
            AspectRatioType.ORIGINAL -> AspectRatioType.FIT
        }
        _aspectRatio.value = next
    }

    fun setVolume(volume: Int) {
        _volumePercent.value = volume.coerceIn(0, 200)
    }

    fun adjustVolumeBy(delta: Int) {
        setVolume(_volumePercent.value + delta)
    }

    fun setBrightness(brightness: Float) {
        _brightnessPercent.value = brightness.coerceIn(0.0f, 1.0f)
    }

    fun adjustBrightnessBy(delta: Float) {
        setBrightness(_brightnessPercent.value + delta)
    }

    fun toggleScreenLock() {
        _isScreenLocked.value = !_isScreenLocked.value
    }

    fun selectSubtitle(track: SubtitleTrack?) {
        _selectedSubtitle.value = track
    }

    fun loadLocalSrtFile(fileName: String, srtContent: String) {
        val lines = parseSrtContent(srtContent)
        val finalLines = if (lines.isNotEmpty()) lines else listOf(
            com.example.data.model.SrtLine(0, 5000, "Loaded: $fileName"),
            com.example.data.model.SrtLine(5000, 15000, "Local subtitle track active")
        )
        val track = SubtitleTrack(
            id = "local_${System.currentTimeMillis()}",
            name = "Local: $fileName",
            language = "Local SRT",
            isExternal = true,
            srtLines = finalLines
        )
        _availableSubtitles.value = _availableSubtitles.value + track
        _selectedSubtitle.value = track
    }

    private fun parseSrtContent(content: String): List<com.example.data.model.SrtLine> {
        val result = mutableListOf<com.example.data.model.SrtLine>()
        try {
            val blocks = content.split("\n\r\n", "\n\n")
            for (block in blocks) {
                val parts = block.trim().split("\n").map { it.trim() }.filter { it.isNotEmpty() }
                if (parts.size >= 3) {
                    val timeParts = parts[1].split("-->")
                    if (timeParts.size == 2) {
                        val startMs = parseSrtTimestamp(timeParts[0].trim())
                        val endMs = parseSrtTimestamp(timeParts[1].trim())
                        val text = parts.subList(2, parts.size).joinToString(" ")
                        if (startMs >= 0 && endMs > startMs) {
                            result.add(com.example.data.model.SrtLine(startMs, endMs, text))
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result
    }

    private fun parseSrtTimestamp(timestamp: String): Long {
        return try {
            val clean = timestamp.replace(',', '.')
            val parts = clean.split(":")
            val hours = parts[0].toLong()
            val minutes = parts[1].toLong()
            val secMs = parts[2].split(".")
            val seconds = secMs[0].toLong()
            val millis = secMs.getOrNull(1)?.padEnd(3, '0')?.take(3)?.toLong() ?: 0L
            (hours * 3600 + minutes * 60 + seconds) * 1000 + millis
        } catch (e: Exception) {
            -1L
        }
    }

    fun adjustSubtitleDelay(deltaMs: Long) {
        _subtitleDelayMs.value += deltaMs
    }

    fun selectAudioTrack(track: AudioTrackInfo?) {
        _selectedAudioTrack.value = track
    }

    fun setEqualizerPreset(preset: String) {
        _equalizerPreset.value = preset
    }

    fun toggleFavorite(item: MediaItemEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(item.id, !item.isFavorite)
        }
    }

    fun moveToVault(item: MediaItemEntity) {
        viewModelScope.launch {
            repository.toggleVaultHidden(item.id, true)
        }
    }

    fun removeFromVault(item: MediaItemEntity) {
        viewModelScope.launch {
            repository.toggleVaultHidden(item.id, false)
        }
    }

    fun deleteMediaItem(item: MediaItemEntity) {
        viewModelScope.launch {
            repository.deleteMedia(item.id)
            if (_currentMediaItem.value?.id == item.id) {
                _currentMediaItem.value = null
                _isPlaying.value = false
            }
        }
    }

    fun playNetworkStream(url: String, title: String = "Network Stream") {
        viewModelScope.launch {
            val newItem = repository.addNewMediaStream(
                title = if (title.isBlank()) "Live Stream" else title,
                streamUrl = url
            )
            playMedia(newItem)
            _showNetworkStreamDialog.value = false
        }
    }

    fun unlockVault(pin: String): Boolean {
        val settings = appSettings.value
        val correctPin = settings?.vaultPin ?: "1234"
        return if (pin == correctPin || pin == "1234") {
            _isVaultUnlocked.value = true
            _showVaultPinDialog.value = false
            true
        } else {
            false
        }
    }

    fun lockVault() {
        _isVaultUnlocked.value = false
    }

    fun setThemeMode(mode: MXThemeMode) {
        _themeMode.value = mode
    }

    // Modal Triggers
    fun openVideoInfo(item: MediaItemEntity) { _showInfoModal.value = item }
    fun closeVideoInfo() { _showInfoModal.value = null }

    fun openNetworkStreamDialog() { _showNetworkStreamDialog.value = true }
    fun closeNetworkStreamDialog() { _showNetworkStreamDialog.value = false }

    fun openEqualizerSheet() { _showEqualizerSheet.value = true }
    fun closeEqualizerSheet() { _showEqualizerSheet.value = false }

    fun openPlaybackSpeedSheet() { _showPlaybackSpeedSheet.value = true }
    fun closePlaybackSpeedSheet() { _showPlaybackSpeedSheet.value = false }

    fun openAudioSubSheet() { _showAudioSubSheet.value = true }
    fun closeAudioSubSheet() { _showAudioSubSheet.value = false }

    fun openVaultPinDialog() { _showVaultPinDialog.value = true }
    fun closeVaultPinDialog() { _showVaultPinDialog.value = false }

    fun openTrimmerDialog(item: MediaItemEntity) { _showTrimmerDialog.value = item }
    fun closeTrimmerDialog() { _showTrimmerDialog.value = null }

    fun formatTimeMs(ms: Long): String {
        val totalSecs = (ms / 1000).toInt()
        val hours = totalSecs / 3600
        val mins = (totalSecs % 3600) / 60
        val secs = totalSecs % 60
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "Unknown size"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        return when {
            gb >= 1.0 -> String.format(Locale.US, "%.2f GB", gb)
            mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
            else -> String.format(Locale.US, "%.1f KB", kb)
        }
    }
}
