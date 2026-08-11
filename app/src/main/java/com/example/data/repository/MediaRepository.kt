package com.example.data.repository

import android.content.Context
import com.example.data.db.AppDatabase
import com.example.data.db.AppSettingsEntity
import com.example.data.db.MediaDao
import com.example.data.db.MediaItemEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.io.File

class MediaRepository(private val context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val dao: MediaDao = db.mediaDao()

    val allVideos: Flow<List<MediaItemEntity>> = dao.getAllVisibleVideos()
    val allAudio: Flow<List<MediaItemEntity>> = dao.getAllAudioFiles()
    val vaultMedia: Flow<List<MediaItemEntity>> = dao.getVaultMedia()
    val favorites: Flow<List<MediaItemEntity>> = dao.getFavoriteMedia()
    val appSettings: Flow<AppSettingsEntity?> = dao.getAppSettingsFlow()

    suspend fun seedInitialDataIfEmpty() {
        val currentSettings = dao.getAppSettings()
        if (currentSettings == null) {
            dao.insertOrUpdateSettings(AppSettingsEntity(id = 1, vaultPin = "1234"))
        }

        val existingVideos = allVideos.firstOrNull()
        if (existingVideos.isNullOrEmpty()) {
            val defaultSamples = listOf(
                MediaItemEntity(
                    id = "vid_1",
                    title = "Big Buck Bunny 1080p 60fps",
                    uri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                    folderName = "Movies",
                    durationMs = 596000L, // ~9:56
                    fileSize = 158000000L,
                    resolution = "1920x1080",
                    isVideo = true,
                    mimeType = "video/mp4",
                    dateAdded = System.currentTimeMillis() - 86400000L * 2
                ),
                MediaItemEntity(
                    id = "vid_2",
                    title = "Sintel Open Movie (Multi-Subtitles)",
                    uri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
                    folderName = "Movies",
                    durationMs = 522000L, // ~8:42
                    fileSize = 129000000L,
                    resolution = "1920x818",
                    isVideo = true,
                    mimeType = "video/mp4",
                    dateAdded = System.currentTimeMillis() - 86400000L * 3
                ),
                MediaItemEntity(
                    id = "vid_3",
                    title = "Tears of Steel 4K HDR",
                    uri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
                    folderName = "Downloads",
                    durationMs = 734000L, // ~12:14
                    fileSize = 245000000L,
                    resolution = "3840x2160",
                    isVideo = true,
                    mimeType = "video/mp4",
                    dateAdded = System.currentTimeMillis() - 86400000L * 1
                ),
                MediaItemEntity(
                    id = "vid_4",
                    title = "Elephant's Dream - Animation",
                    uri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                    folderName = "Animations",
                    durationMs = 653000L,
                    fileSize = 180000000L,
                    resolution = "1280x720",
                    isVideo = true,
                    mimeType = "video/mp4",
                    dateAdded = System.currentTimeMillis() - 86400000L * 5
                ),
                MediaItemEntity(
                    id = "vid_5",
                    title = "For Bigger Blazes 1080p HD",
                    uri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                    folderName = "WhatsApp Video",
                    durationMs = 15000L,
                    fileSize = 15000000L,
                    resolution = "1920x1080",
                    isVideo = true,
                    mimeType = "video/mp4",
                    dateAdded = System.currentTimeMillis() - 3600000L * 4
                ),
                MediaItemEntity(
                    id = "vid_6",
                    title = "For Bigger Escapes (HLS Live Stream)",
                    uri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                    folderName = "Camera",
                    durationMs = 15000L,
                    fileSize = 12000000L,
                    resolution = "1920x1080",
                    isVideo = true,
                    mimeType = "video/mp4",
                    dateAdded = System.currentTimeMillis() - 3600000L * 12
                ),
                MediaItemEntity(
                    id = "vid_vault_1",
                    title = "Top Secret Family Vacation Video",
                    uri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4",
                    folderName = "Private Vault",
                    durationMs = 60000L,
                    fileSize = 35000000L,
                    resolution = "1920x1080",
                    isVideo = true,
                    isHiddenInVault = true,
                    dateAdded = System.currentTimeMillis() - 86400000L * 10
                ),
                // Audio items for Music Player Tab
                MediaItemEntity(
                    id = "aud_1",
                    title = "Synthwave Horizon Beats",
                    uri = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
                    folderName = "Music",
                    durationMs = 372000L,
                    fileSize = 8900000L,
                    resolution = "Audio 320kbps",
                    isVideo = false,
                    mimeType = "audio/mp3",
                    dateAdded = System.currentTimeMillis() - 86400000L
                ),
                MediaItemEntity(
                    id = "aud_2",
                    title = "Chill Hop Relaxing Lounge",
                    uri = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
                    folderName = "Music",
                    durationMs = 423000L,
                    fileSize = 10200000L,
                    resolution = "Audio 320kbps",
                    isVideo = false,
                    mimeType = "audio/mp3",
                    dateAdded = System.currentTimeMillis() - 86400000L * 4
                ),
                MediaItemEntity(
                    id = "aud_3",
                    title = "Cyberpunk Bass Booster Track",
                    uri = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
                    folderName = "Music",
                    durationMs = 345000L,
                    fileSize = 8200000L,
                    resolution = "Audio 320kbps",
                    isVideo = false,
                    mimeType = "audio/mp3",
                    dateAdded = System.currentTimeMillis() - 86400000L * 7
                )
            )
            dao.insertMediaItems(defaultSamples)
        }
    }

    suspend fun getMediaById(id: String): MediaItemEntity? = dao.getMediaById(id)

    suspend fun updatePlaybackPosition(id: String, positionMs: Long) {
        dao.updatePlaybackPosition(id, positionMs)
    }

    suspend fun toggleFavorite(id: String, isFavorite: Boolean) {
        dao.toggleFavorite(id, isFavorite)
    }

    suspend fun toggleVaultHidden(id: String, isHidden: Boolean) {
        dao.toggleVaultHidden(id, isHidden)
    }

    suspend fun deleteMedia(id: String) {
        dao.deleteMediaById(id)
    }

    suspend fun addNewMediaStream(title: String, streamUrl: String, folder: String = "Network Stream"): MediaItemEntity {
        val newId = "stream_" + System.currentTimeMillis()
        val newItem = MediaItemEntity(
            id = newId,
            title = title,
            uri = streamUrl,
            folderName = folder,
            durationMs = 0L,
            fileSize = 0L,
            resolution = "Live / HLS",
            isVideo = true,
            mimeType = if (streamUrl.contains(".m3u8")) "application/x-mpegURL" else "video/mp4",
            dateAdded = System.currentTimeMillis()
        )
        dao.insertMediaItem(newItem)
        return newItem
    }

    suspend fun updateSettings(settings: AppSettingsEntity) {
        dao.insertOrUpdateSettings(settings)
    }
}
