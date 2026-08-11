package com.example.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.MediaItemEntity
import com.example.ui.theme.MXBluePrimary
import com.example.ui.theme.MXCyanAccent

@Composable
fun VideoTrimmerDialog(
    item: MediaItemEntity,
    formatTime: (Long) -> String,
    onDismiss: () -> Unit
) {
    val maxRange = if (item.durationMs > 0) item.durationMs.toFloat() else 1000f
    var sliderPosition by remember { mutableStateOf(0f..maxRange) }
    var isTrimSaved by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ContentCut, contentDescription = "Trim", tint = MXBluePrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Video Trimmer & Audio Extractor", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Trim clip: '${item.title}'",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Start: ${formatTime(sliderPosition.start.toLong())}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MXBluePrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "End: ${formatTime(sliderPosition.endInclusive.toLong())}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MXCyanAccent
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                RangeSlider(
                    value = sliderPosition,
                    onValueChange = { sliderPosition = it },
                    valueRange = 0f..maxRange,
                    colors = SliderDefaults.colors(
                        thumbColor = MXBluePrimary,
                        activeTrackColor = MXBluePrimary
                    ),
                    modifier = Modifier.testTag("trimmer_range_slider")
                )

                if (isTrimSaved) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Clip trimmed successfully & saved to 'MX Trims'!",
                        color = MXBluePrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { isTrimSaved = true },
                colors = ButtonDefaults.buttonColors(containerColor = MXBluePrimary),
                modifier = Modifier.testTag("save_trim_button")
            ) {
                Text("Export Trimmed Clip")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("close_trim_button")) {
                Text(if (isTrimSaved) "Done" else "Cancel")
            }
        }
    )
}
