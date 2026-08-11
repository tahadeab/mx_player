package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import android.net.Uri

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioSubtitleSelectorSheet(
    availableSubtitles: List<SubtitleTrack>,
    selectedSubtitle: SubtitleTrack?,
    subtitleDelayMs: Long,
    availableAudioTracks: List<AudioTrackInfo>,
    selectedAudioTrack: AudioTrackInfo?,
    volumePercent: Int,
    initialTabIndex: Int = 0,
    onSelectSubtitle: (SubtitleTrack?) -> Unit,
    onLoadLocalSrt: (String, String) -> Unit = { _, _ -> },
    onAdjustSubtitleDelay: (Long) -> Unit,
    onSelectAudioTrack: (AudioTrackInfo?) -> Unit,
    onVolumeChange: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTabIndex by remember { mutableIntStateOf(initialTabIndex) }
    var showPasteSrtDialog by remember { mutableStateOf(false) }
    var pasteSrtText by remember { mutableStateOf("") }
    var pasteSrtName by remember { mutableStateOf("custom_subtitles.srt") }

    val context = LocalContext.current
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                val text = inputStream?.bufferedReader()?.use { reader -> reader.readText() } ?: ""
                val fileName = uri.lastPathSegment?.substringAfterLast("/") ?: "local_subtitles.srt"
                if (text.isNotEmpty()) {
                    onLoadLocalSrt(fileName, text)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    if (showPasteSrtDialog) {
        AlertDialog(
            onDismissRequest = { showPasteSrtDialog = false },
            title = { Text("Paste SRT Subtitle Text") },
            text = {
                Column {
                    OutlinedTextField(
                        value = pasteSrtName,
                        onValueChange = { pasteSrtName = it },
                        label = { Text("Subtitle Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pasteSrtText,
                        onValueChange = { pasteSrtText = it },
                        label = { Text("Raw SRT Format Text") },
                        placeholder = { Text("1\n00:00:01,000 --> 00:00:05,000\nHello world") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pasteSrtText.isNotBlank()) {
                            onLoadLocalSrt(pasteSrtName, pasteSrtText)
                        }
                        showPasteSrtDialog = false
                    }
                ) {
                    Text("Load Subtitle")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasteSrtDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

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
                text = "Audio & Subtitle Tracks",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.primary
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
                    text = { Text("Audio Streams (${availableAudioTracks.size})", fontWeight = FontWeight.Bold) },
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
                        text = "Subtitle Delay: ${subtitleDelayMs}ms",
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

                // Action buttons for local SRT file loading
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { filePickerLauncher.launch("*/*") },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_local_srt_button")
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open .SRT File", fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    TextButton(
                        onClick = { showPasteSrtDialog = true },
                        modifier = Modifier.testTag("paste_srt_button")
                    ) {
                        Icon(Icons.Default.PostAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Paste SRT", fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(modifier = Modifier.height(220.dp)) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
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
                                colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                            )
                        }
                    }

                    items(availableSubtitles) { track ->
                        val isSelected = selectedSubtitle?.id == track.id
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectSubtitle(track) }
                                .padding(vertical = 10.dp, horizontal = 12.dp)
                                .testTag("sub_track_${track.id}")
                        ) {
                            Icon(
                                Icons.Default.ClosedCaption,
                                contentDescription = track.name,
                                tint = if (track.isExternal) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(track.name, fontWeight = FontWeight.Bold)
                                    if (track.isExternal) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text("LOCAL SRT", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.secondary)
                                        }
                                    }
                                }
                                Text("Language: ${track.language}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            RadioButton(
                                selected = isSelected,
                                onClick = { onSelectSubtitle(track) },
                                colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }
            } else {
                // Audio Tracks / Language Streams Tab
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Audio Boost", tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Volume & Sound Booster: $volumePercent%",
                            fontWeight = FontWeight.Bold,
                            color = if (volumePercent > 100) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Slider(
                        value = volumePercent.toFloat(),
                        onValueChange = { onVolumeChange(it.toInt()) },
                        valueRange = 0f..200f,
                        colors = SliderDefaults.colors(
                            thumbColor = if (volumePercent > 100) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                            activeTrackColor = if (volumePercent > 100) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("volume_booster_slider")
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Available Audio Streams & Languages:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(modifier = Modifier.height(240.dp)) {
                        items(availableAudioTracks) { audio ->
                            val isSelected = selectedAudioTrack?.id == audio.id
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color(0x1AFFFFFF),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectAudioTrack(audio) }
                                    .testTag("audio_track_${audio.id}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = audio.language.uppercase(),
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.secondary
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = audio.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${audio.channels} • ${audio.bitRate}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { onSelectAudioTrack(audio) },
                                        colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
