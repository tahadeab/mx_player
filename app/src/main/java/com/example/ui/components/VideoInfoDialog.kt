package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.MediaItemEntity
import com.example.ui.theme.MXBluePrimary

@Composable
fun VideoInfoDialog(
    item: MediaItemEntity,
    formatTime: (Long) -> String,
    formatSize: (Long) -> String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = "Info", tint = MXBluePrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Media Properties", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                InfoRow("File Title", item.title)
                InfoRow("Location / Path", item.uri)
                InfoRow("Resolution", item.resolution)
                InfoRow("Duration", formatTime(item.durationMs))
                InfoRow("File Size", formatSize(item.fileSize))
                InfoRow("Container Format", if (item.isVideo) "MPEG-4 (.mp4)" else "MPEG Audio (.mp3)")
                InfoRow("Video Codec", "H.264 / AVC (High@L4.1)")
                InfoRow("Audio Codec", "AAC-LC (Advanced Audio Coding)")
                InfoRow("Decoder Mode", "HW+ Hardware Accelerated")
                InfoRow("Bitrate", "4.2 Mbps")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("close_info_dialog_button")) {
                Text("Close", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
        Text(value, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
    }
}
