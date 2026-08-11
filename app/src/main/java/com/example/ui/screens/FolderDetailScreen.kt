package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.db.MediaItemEntity
import com.example.ui.theme.MXBluePrimary

@Composable
fun FolderDetailScreen(
    folderName: String,
    videos: List<MediaItemEntity>,
    onBack: () -> Unit,
    onPlayVideo: (MediaItemEntity) -> Unit,
    onToggleFavorite: (MediaItemEntity) -> Unit,
    onMoveToVault: (MediaItemEntity) -> Unit,
    onOpenInfo: (MediaItemEntity) -> Unit,
    onOpenTrimmer: (MediaItemEntity) -> Unit,
    onDeleteVideo: (MediaItemEntity) -> Unit,
    formatTime: (Long) -> String,
    formatSize: (Long) -> String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("folder_detail_screen")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("folder_detail_back")) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Icon(Icons.Default.Folder, contentDescription = "Folder", tint = MXBluePrimary)
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(folderName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${videos.size} videos in folder", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        AllVideosScreen(
            videos = videos,
            onPlayVideo = onPlayVideo,
            onToggleFavorite = onToggleFavorite,
            onMoveToVault = onMoveToVault,
            onOpenInfo = onOpenInfo,
            onOpenTrimmer = onOpenTrimmer,
            onDeleteVideo = onDeleteVideo,
            formatTime = formatTime,
            formatSize = formatSize
        )
    }
}
