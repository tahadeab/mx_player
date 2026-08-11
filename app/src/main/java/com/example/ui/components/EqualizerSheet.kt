package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MXBluePrimary
import com.example.ui.theme.MXCyanAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqualizerSheet(
    activePreset: String,
    onPresetSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var isEqEnabled by remember { mutableStateOf(true) }
    var band60Hz by remember { mutableFloatStateOf(3f) }
    var band230Hz by remember { mutableFloatStateOf(1f) }
    var band910Hz by remember { mutableFloatStateOf(0f) }
    var band3k6Hz by remember { mutableFloatStateOf(4f) }
    var band14kHz by remember { mutableFloatStateOf(6f) }

    val presets = listOf("Normal", "Bass Boost", "Pop", "Rock", "Jazz", "Vocal Boost", "Custom")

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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.GraphicEq, contentDescription = "Equalizer", tint = MXBluePrimary)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "MX Sound Equalizer",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = isEqEnabled,
                    onCheckedChange = { isEqEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = MXBluePrimary),
                    modifier = Modifier.testTag("eq_toggle_switch")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Presets row
            Text("Presets:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                presets.take(4).forEach { preset ->
                    val isSelected = activePreset == preset
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            onPresetSelected(preset)
                            when (preset) {
                                "Bass Boost" -> { band60Hz = 8f; band230Hz = 5f; band910Hz = 0f; band3k6Hz = 1f; band14kHz = 2f }
                                "Rock" -> { band60Hz = 6f; band230Hz = 3f; band910Hz = -1f; band3k6Hz = 4f; band14kHz = 7f }
                                "Pop" -> { band60Hz = 2f; band230Hz = 4f; band910Hz = 6f; band3k6Hz = 3f; band14kHz = 1f }
                                else -> { band60Hz = 0f; band230Hz = 0f; band910Hz = 0f; band3k6Hz = 0f; band14kHz = 0f }
                            }
                        },
                        label = { Text(preset, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MXBluePrimary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("eq_preset_$preset")
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 5-Band Graphic Sliders
            Text("Graphic 5-Band Controls (dB):", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(12.dp))

            listOf(
                "60 Hz" to band60Hz,
                "230 Hz" to band230Hz,
                "910 Hz" to band910Hz,
                "3.6 kHz" to band3k6Hz,
                "14 kHz" to band14kHz
            ).forEachIndexed { index, (label, valDb) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(60.dp))
                    Slider(
                        value = valDb,
                        onValueChange = { newDb ->
                            when (index) {
                                0 -> band60Hz = newDb
                                1 -> band230Hz = newDb
                                2 -> band910Hz = newDb
                                3 -> band3k6Hz = newDb
                                4 -> band14kHz = newDb
                            }
                        },
                        valueRange = -10f..10f,
                        enabled = isEqEnabled,
                        colors = SliderDefaults.colors(
                            thumbColor = MXCyanAccent,
                            activeTrackColor = MXCyanAccent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("eq_band_slider_$index")
                    )
                    Text(
                        text = "${if (valDb > 0) "+" else ""}${valDb.toInt()} dB",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MXCyanAccent,
                        modifier = Modifier.width(50.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
