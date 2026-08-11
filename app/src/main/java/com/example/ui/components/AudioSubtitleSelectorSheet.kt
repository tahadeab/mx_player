package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.SubtitlesOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AudioTrackInfo
import com.example.data.model.SubtitleTrack
import com.example.ui.theme.MXBluePrimary
import com.example.ui.theme.MXCyanAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioSubtitleSelectorSheet(
    availableSubtitles: List<SubtitleTrack>,
    selectedSubtitle: SubtitleTrack?,
    subtitleDelayMs: Long,
    availableAudioTracks: List<AudioTrackInfo>,
    selectedAudioTrack: AudioTrackInfo?,
    volumePercent: Int,
    onSelectSubtitle: (SubtitleTrack?) -> Unit,
    onAdjustSubtitleDelay: (Long) -> Unit,
    onSelectAudioTrack: (AudioTrackInfo?) -> Unit,
    onVolumeChange: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Audio & Subtitle Manager",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MXBluePrimary
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Subtitles (${availableSubtitles.size})", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("subtitles_tab")
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Audio Tracks (${availableAudioTracks.size})", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("audio_tracks_tab")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedTabIndex == 0) {
                // Subtitles Tab
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Subtitle Sync Delay: ${subtitleDelayMs}ms",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { onAdjustSubtitleDelay(-500L) }, modifier = Modifier.testTag("sub_delay_minus")) {
                        Text("-0.5s")
                    }
                    TextButton(onClick = { onAdjustSubtitleDelay(500L) }, modifier = Modifier.testTag("sub_delay_plus")) {
                        Text("+0.5s")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(modifier = Modifier.height(200.dp)) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectSubtitle(null) }
                                .padding(vertical = 10.dp, horizontal = 12.dp)
                                .testTag("disable_subtitles_option")
                        ) {
                            Icon(Icons.Default.SubtitlesOff, contentDescription = "None", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Disable Subtitles", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            RadioButton(
                                selected = selectedSubtitle == null,
                                onClick = { onSelectSubtitle(null) },
                                colors = RadioButtonDefaults.colors(selectedColor = MXBluePrimary)
                            )
                        }
                    }

                    items(availableSubtitles) { track ->
                        val isSelected = selectedSubtitle?.id == track.id
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectSubtitle(track) }
                                .padding(vertical = 10.dp, horizontal = 12.dp)
                                .testTag("sub_track_${track.id}")
                        ) {
                            Icon(Icons.Default.ClosedCaption, contentDescription = track.name, tint = MXBluePrimary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(track.name, fontWeight = FontWeight.Bold)
                                Text("Language: ${track.language}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            RadioButton(
                                selected = isSelected,
                                onClick = { onSelectSubtitle(track) },
                                colors = RadioButtonDefaults.colors(selectedColor = MXBluePrimary)
                            )
                        }
                    }
                }
            } else {
                // Audio Tracks Tab
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Audio Boost", tint = MXCyanAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Volume & Audio Booster: $volumePercent%",
                            fontWeight = FontWeight.Bold,
                            color = if (volumePercent > 100) MXCyanAccent else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Slider(
                        value = volumePercent.toFloat(),
                        onValueChange = { onVolumeChange(it.toInt()) },
                        valueRange = 0f..200f,
                        colors = SliderDefaults.colors(
                            thumbColor = if (volumePercent > 100) MXCyanAccent else MXBluePrimary,
                            activeTrackColor = if (volumePercent > 100) MXCyanAccent else MXBluePrimary
                        ),
                        modifier = Modifier.testTag("volume_booster_slider")
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Select Audio Stream:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(modifier = Modifier.height(180.dp)) {
                        items(availableAudioTracks) { audio ->
                            val isSelected = selectedAudioTrack?.id == audio.id
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSelectAudioTrack(audio) }
                                    .padding(vertical = 10.dp, horizontal = 12.dp)
                                    .testTag("audio_track_${audio.id}")
                            ) {
                                Icon(Icons.Default.AudioFile, contentDescription = audio.name, tint = MXCyanAccent)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(audio.name, fontWeight = FontWeight.Bold)
                                    Text("${audio.channels} • ${audio.bitRate}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { onSelectAudioTrack(audio) },
                                    colors = RadioButtonDefaults.colors(selectedColor = MXCyanAccent)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
