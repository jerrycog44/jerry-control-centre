package com.jerry.controlcentre

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF090B12)
private val Surface = Color(0xFF1C2230)
private val Elevated = Color(0xFF252D3D)
private val Accent = Color(0xFF8BAEFF)
private val Active = Color(0xFFDCE8FF)
private val MainText = Color(0xFFF7F8FC)
private val Muted = Color(0xFF9CA8BA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JccDashboard() }
    }
}

@Composable
fun JccDashboard() {
    var wifi by remember { mutableStateOf(true) }
    var bluetooth by remember { mutableStateOf(false) }
    var torch by remember { mutableStateOf(false) }
    var dnd by remember { mutableStateOf(false) }
    var brightness by remember { mutableFloatStateOf(0.72f) }
    var volume by remember { mutableFloatStateOf(0.45f) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Background,
            surface = Surface,
            primary = Accent,
            onPrimary = Background,
            onBackground = MainText,
            onSurface = MainText
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Background
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 34.dp,
                    bottom = 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            "JERRY CONTROL CENTRE",
                            color = Accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            "Good evening.",
                            color = MainText,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Your device, at a glance.",
                            color = Muted,
                            fontSize = 14.sp
                        )
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Tile("◉", "Wi-Fi", wifi, Modifier.weight(1f)) {
                            wifi = !wifi
                        }
                        Tile("ᛒ", "Bluetooth", bluetooth, Modifier.weight(1f)) {
                            bluetooth = !bluetooth
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Tile("ϟ", "Torch", torch, Modifier.weight(1f)) {
                            torch = !torch
                        }
                        Tile("☾", "Do not disturb", dnd, Modifier.weight(1f)) {
                            dnd = !dnd
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Surface, RoundedCornerShape(24.dp))
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Display brightness", fontWeight = FontWeight.Medium)
                        Slider(
                            value = brightness,
                            onValueChange = { brightness = it },
                            colors = SliderDefaults.colors(
                                thumbColor = Accent,
                                activeTrackColor = Accent,
                                inactiveTrackColor = Elevated
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Dim", color = Muted, fontSize = 12.sp)
                            Text("${(brightness * 100).toInt()}%", color = Muted, fontSize = 12.sp)
                            Text("Bright", color = Muted, fontSize = 12.sp)
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Surface, RoundedCornerShape(24.dp))
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Sound level", fontWeight = FontWeight.Medium)
                        Slider(
                            value = volume,
                            onValueChange = { volume = it },
                            colors = SliderDefaults.colors(
                                thumbColor = Accent,
                                activeTrackColor = Accent,
                                inactiveTrackColor = Elevated
                            )
                        )
                        Text(
                            "${(volume * 100).toInt()}% volume",
                            color = Muted,
                            fontSize = 12.sp
                        )
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Surface, RoundedCornerShape(24.dp))
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Now playing", fontWeight = FontWeight.Medium)
                        Text("No active media", color = Muted, fontSize = 13.sp)
                        Text("Media controls will appear here.", color = Muted, fontSize = 12.sp)
                    }
                }

                item {
                    Text(
                        "PHASE 1 PREVIEW  •  CONTROLS ARE NOT CONNECTED YET",
                        color = Muted,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
fun Tile(
    symbol: String,
    label: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(116.dp),
        shape = RoundedCornerShape(22.dp),
        color = if (enabled) Active else Surface
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                symbol,
                color = if (enabled) Background else Accent,
                fontSize = 25.sp
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    label,
                    color = if (enabled) Background else MainText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    if (enabled) "On" else "Off",
                    color = if (enabled) Background.copy(alpha = 0.65f) else Muted,
                    fontSize = 11.sp
                )
            }
        }
    }
}
