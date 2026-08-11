package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SpatialAudioOff
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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

    var bassBoostPercent by remember { mutableFloatStateOf(45f) }
    var virtualizer3DPercent by remember { mutableFloatStateOf(30f) }

    val presets = listOf(
        "Flat", "Bass Boost", "Vocal Booster", "Rock", "Pop", "Jazz", "Classical", "Dance", "Acoustic", "Custom"
    )

    // Sync state when preset changes
    fun applyPresetValues(preset: String) {
        onPresetSelected(preset)
        when (preset) {
            "Bass Boost" -> {
                band60Hz = 8f; band230Hz = 5f; band910Hz = 0f; band3k6Hz = 1f; band14kHz = 2f
                bassBoostPercent = 80f
            }
            "Vocal Booster" -> {
                band60Hz = -2f; band230Hz = 1f; band910Hz = 7f; band3k6Hz = 5f; band14kHz = 1f
                bassBoostPercent = 20f
            }
            "Rock" -> {
                band60Hz = 6f; band230Hz = 3f; band910Hz = -1f; band3k6Hz = 4f; band14kHz = 7f
                bassBoostPercent = 60f
            }
            "Pop" -> {
                band60Hz = 2f; band230Hz = 4f; band910Hz = 6f; band3k6Hz = 3f; band14kHz = 1f
                bassBoostPercent = 40f
            }
            "Jazz" -> {
                band60Hz = 4f; band230Hz = 2f; band910Hz = -2f; band3k6Hz = 2f; band14kHz = 5f
                bassBoostPercent = 35f
            }
            "Classical" -> {
                band60Hz = 5f; band230Hz = 3f; band910Hz = -2f; band3k6Hz = 4f; band14kHz = 4f
                bassBoostPercent = 30f
            }
            "Dance" -> {
                band60Hz = 7f; band230Hz = 6f; band910Hz = 2f; band3k6Hz = 4f; band14kHz = 1f
                bassBoostPercent = 75f
            }
            "Acoustic" -> {
                band60Hz = 4f; band230Hz = 3f; band910Hz = 3f; band3k6Hz = 4f; band14kHz = 3f
                bassBoostPercent = 25f
            }
            "Flat" -> {
                band60Hz = 0f; band230Hz = 0f; band910Hz = 0f; band3k6Hz = 0f; band14kHz = 0f
                bassBoostPercent = 0f
                virtualizer3DPercent = 0f
            }
        }
    }

    LaunchedEffect(Unit) {
        if (activePreset != "Custom") {
            applyPresetValues(activePreset)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Header Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (isEqEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = "Equalizer",
                        tint = if (isEqEnabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MX Graphical Equalizer",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isEqEnabled) "Processing Active" else "Bypassed",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isEqEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Switch(
                    checked = isEqEnabled,
                    onCheckedChange = { isEqEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("eq_toggle_switch")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Graphical Frequency Response Curve Canvas
            val primaryColor = MaterialTheme.colorScheme.primary
            val secondaryColor = MaterialTheme.colorScheme.secondary
            val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant

            Card(
                colors = CardDefaults.cardColors(containerColor = surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .testTag("eq_graphical_curve_canvas")
            ) {
                Box(modifier = Modifier.padding(12.dp)) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(96.dp)) {
                        val width = size.width
                        val height = size.height
                        val midY = height / 2f

                        // Draw baseline 0 dB
                        drawLine(
                            color = Color.White.copy(alpha = 0.15f),
                            start = Offset(0f, midY),
                            end = Offset(width, midY),
                            strokeWidth = 2f
                        )

                        if (isEqEnabled) {
                            val bands = listOf(band60Hz, band230Hz, band910Hz, band3k6Hz, band14kHz)
                            val stepX = width / (bands.size - 1)

                            val path = Path()
                            val points = mutableListOf<Offset>()

                            bands.forEachIndexed { i, dbVal ->
                                val x = i * stepX
                                // Map -12dB..+12dB to height..0
                                val normalized = (dbVal.coerceIn(-12f, 12f) + 12f) / 24f
                                val y = height - (normalized * height)
                                points.add(Offset(x, y))
                            }

                            path.moveTo(points[0].x, points[0].y)
                            for (i in 0 until points.size - 1) {
                                val p1 = points[i]
                                val p2 = points[i + 1]
                                val controlX1 = p1.x + (p2.x - p1.x) / 2f
                                val controlY1 = p1.y
                                val controlX2 = p1.x + (p2.x - p1.x) / 2f
                                val controlY2 = p2.y
                                path.cubicTo(controlX1, controlY1, controlX2, controlY2, p2.x, p2.y)
                            }

                            // Fill under path
                            val fillPath = Path().apply {
                                addPath(path)
                                lineTo(width, height)
                                lineTo(0f, height)
                                close()
                            }

                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(primaryColor.copy(alpha = 0.4f), Color.Transparent)
                                )
                            )

                            // Draw main curve stroke
                            drawPath(
                                path = path,
                                color = primaryColor,
                                style = Stroke(width = 4f)
                            )

                            // Draw band points
                            points.forEach { pt ->
                                drawCircle(color = secondaryColor, radius = 6f, center = pt)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz").forEach { freq ->
                            Text(freq, fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Presets Horizontal Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Sound Presets:", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                IconButton(
                    onClick = { applyPresetValues("Flat") },
                    modifier = Modifier.size(32.dp).testTag("eq_reset_flat_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset to Flat", tint = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                presets.forEach { preset ->
                    val isSelected = activePreset == preset
                    FilterChip(
                        selected = isSelected,
                        onClick = { applyPresetValues(preset) },
                        label = { Text(preset, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        leadingIcon = if (isSelected) {
                            { Icon(Icons.Default.MusicNote, contentDescription = null, modifier = Modifier.size(14.dp)) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("eq_preset_$preset")
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 5-Band Graphic Sliders
            Text("Frequency Band Controls:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))

            val bandLabels = listOf(
                Triple("60 Hz", "Sub Bass", band60Hz),
                Triple("230 Hz", "Bass", band230Hz),
                Triple("910 Hz", "Midrange", band910Hz),
                Triple("3.6 kHz", "Upper Mid", band3k6Hz),
                Triple("14 kHz", "Treble", band14kHz)
            )

            bandLabels.forEachIndexed { index, (freqLabel, desc, valDb) ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = surfaceVariant.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.width(72.dp)) {
                            Text(freqLabel, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(desc, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Slider(
                            value = valDb,
                            onValueChange = { newDb ->
                                onPresetSelected("Custom")
                                when (index) {
                                    0 -> band60Hz = newDb
                                    1 -> band230Hz = newDb
                                    2 -> band910Hz = newDb
                                    3 -> band3k6Hz = newDb
                                    4 -> band14kHz = newDb
                                }
                            },
                            valueRange = -12f..12f,
                            enabled = isEqEnabled,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("eq_band_slider_$index")
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (valDb > 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                    else if (valDb < 0) MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                                    else surfaceVariant
                                )
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${if (valDb > 0) "+" else ""}${valDb.toInt()} dB",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (valDb > 0) MaterialTheme.colorScheme.primary else if (valDb < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Audio Enhancement Knobs / Sliders: Bass Boost & 3D Virtualizer
            Text("Audio Effects & Spatializer:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = surfaceVariant.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Bass Boost
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.GraphicEq, contentDescription = "Bass Boost", tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Bass Boost", fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Text("${bassBoostPercent.toInt()}%", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                    }
                    Slider(
                        value = bassBoostPercent,
                        onValueChange = { bassBoostPercent = it },
                        valueRange = 0f..100f,
                        enabled = isEqEnabled,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.secondary,
                            activeTrackColor = MaterialTheme.colorScheme.secondary
                        ),
                        modifier = Modifier.testTag("bass_boost_slider")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // 3D Virtualizer
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SurroundSound, contentDescription = "3D Virtualizer", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("3D Surround Virtualizer", fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Text("${virtualizer3DPercent.toInt()}%", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = virtualizer3DPercent,
                        onValueChange = { virtualizer3DPercent = it },
                        valueRange = 0f..100f,
                        enabled = isEqEnabled,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("virtualizer_slider")
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

