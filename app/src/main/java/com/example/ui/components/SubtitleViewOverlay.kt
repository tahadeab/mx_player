package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SubtitleTrack

@Composable
fun SubtitleViewOverlay(
    currentPositionMs: Long,
    subtitleTrack: SubtitleTrack?,
    delayMs: Long = 0L,
    fontSizeSp: Int = 18,
    textColorHex: String = "#FFFFFF",
    bgColorHex: String = "#80000000"
) {
    if (subtitleTrack == null || subtitleTrack.srtLines.isEmpty()) return

    val adjustedPos = currentPositionMs - delayMs
    val currentLine = subtitleTrack.srtLines.firstOrNull { line ->
        adjustedPos in line.startTimeMs..line.endTimeMs
    }

    if (currentLine != null) {
        val parsedTextColor = try {
            Color(android.graphics.Color.parseColor(textColorHex))
        } catch (e: Exception) {
            Color.White
        }

        val parsedBgColor = try {
            Color(android.graphics.Color.parseColor(bgColorHex))
        } catch (e: Exception) {
            Color.Black.copy(alpha = 0.6f)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 60.dp, start = 32.dp, end = 32.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .background(parsedBgColor, shape = RoundedCornerShape(8.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = currentLine.text,
                    color = parsedTextColor,
                    fontSize = fontSizeSp.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
