package com.example.data.model

import androidx.compose.ui.graphics.vector.ImageVector

enum class DecoderType(val displayName: String, val description: String) {
    HW("HW", "Hardware Decoder (Fastest, uses device GPU)"),
    HW_PLUS("HW+", "HW+ Decoder (MX Player Enhanced Hardware Decoder)"),
    SW("SW", "Software Decoder (Maximum compatibility for exotic codecs)")
}

enum class AspectRatioType(val displayName: String) {
    FIT("Fit to Screen"),
    FILL("Fill Screen"),
    STRETCH("Stretch"),
    CROP("Crop"),
    RATIO_16_9("16 : 9"),
    RATIO_4_3("4 : 3"),
    ORIGINAL("100% Original")
}

data class SubtitleTrack(
    val id: String,
    val name: String,
    val language: String,
    val delayMs: Long = 0L,
    val isExternal: Boolean = false,
    val srtLines: List<SrtLine> = emptyList()
)

data class SrtLine(
    val startTimeMs: Long,
    val endTimeMs: Long,
    val text: String
)

data class AudioTrackInfo(
    val id: String,
    val name: String,
    val language: String,
    val channels: String = "Stereo 2.0",
    val bitRate: String = "192 kbps"
)

data class VideoInfoDetails(
    val name: String,
    val path: String,
    val format: String,
    val resolution: String,
    val fps: String,
    val videoCodec: String,
    val audioCodec: String,
    val durationText: String,
    val sizeText: String,
    val bitrate: String
)

enum class MXThemeMode(val title: String) {
    SOPHISTICATED_DARK("Sophisticated Dark"),
    CLASSIC_DARK("MX Classic Dark"),
    AMOLED_BLACK("AMOLED Black"),
    CYBER_BLUE("Cyber Cyan"),
    SUNSET_GOLD("Sunset Gold"),
    LIGHT_BLUE("Classic Light")
}
