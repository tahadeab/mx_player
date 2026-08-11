package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media_items")
data class MediaItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val uri: String,
    val folderName: String,
    val durationMs: Long,
    val fileSize: Long,
    val resolution: String,
    val isVideo: Boolean = true,
    val lastPositionMs: Long = 0L,
    val isFavorite: Boolean = false,
    val isHiddenInVault: Boolean = false,
    val dateAdded: Long = System.currentTimeMillis(),
    val mimeType: String = "video/mp4",
    val thumbnailUri: String? = null,
    val defaultDecoder: String = "HW_PLUS"
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val playlistId: Long = 0,
    val name: String,
    val createdDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlist_items")
data class PlaylistItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val playlistId: Long,
    val mediaId: String
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val vaultPin: String = "",
    val defaultDecoder: String = "HW_PLUS",
    val themeMode: String = "CLASSIC_DARK",
    val volumeBoostEnabled: Boolean = true,
    val maxAudioVolumePercent: Int = 200,
    val backgroundPlayMode: Boolean = false,
    val autoResumePlayback: Boolean = true,
    val equalizerPreset: String = "Normal",
    val subtitleFontSizeSp: Int = 18,
    val subtitleTextColorHex: String = "#FFFFFF",
    val subtitleBgColorHex: String = "#80000000"
)
