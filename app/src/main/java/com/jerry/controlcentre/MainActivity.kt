package com.jerry.controlcentre

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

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
    val context = androidx.compose.ui.platform.LocalContext.current
    val audio = remember {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }
    val camera = remember {
        context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    }

    var brightness by remember {
        mutableFloatStateOf(
            Settings.System.getInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                180
            ) / 255f
        )
    }

    var volume by remember {
        mutableFloatStateOf(
            audio.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() /
                audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        )
    }

    var torch by remember { mutableStateOf(false) }
    var torchMessage by remember { mutableStateOf("Flashlight ready") }
    var brightnessMessage by remember {
        mutableStateOf(
            if (Settings.System.canWrite(context)) "Live system control"
            else "Permission required to change brightness"
        )
    }

    var pendingTorch by remember { mutableStateOf(false) }

    fun switchTorch(enabled: Boolean) {
        try {
            val cameraId = camera.cameraIdList.firstOrNull { id ->
                camera.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }

            if (cameraId == null) {
                torchMessage = "No flashlight found"
                return
            }

            camera.setTorchMode(cameraId, enabled)
            torch = enabled
            torchMessage = if (enabled) "Flashlight on" else "Flashlight off"
        } catch (e: Exception) {
            torchMessage = "Could not control flashlight"
        }
    }

    val torchPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && pendingTorch) {
            switchTorch(true)
        } else {
            torchMessage = "Camera permission denied"
        }
        pendingTorch = false
    }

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
                        Tile("◉", "Wi-Fi", false, Modifier.weight(1f)) {
                            context.startActivity(
                                Intent(Settings.ACTION_WIFI_SETTINGS)
                            )
                        }
                        Tile("ᛒ", "Bluetooth", false, Modifier.weight(1f)) {
                            context.startActivity(
                                Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
                            )
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Tile("ϟ", "Torch", torch, Modifier.weight(1f)) {
                            if (torch) {
                                switchTorch(false)
                            } else if (
                                context.checkSelfPermission(Manifest.permission.CAMERA)
                                == PackageManager.PERMISSION_GRANTED
                            ) {
                                switchTorch(true)
                            } else {
                                pendingTorch = true
                                torchPermission.launch(Manifest.permission.CAMERA)
                            }
                        }
                        Tile("☾", "DND", false, Modifier.weight(1f)) {
                            context.startActivity(
                                Intent(Settings.ACTION_SOUND_SETTINGS)
                            )
                        }
                    }
                }

                item {
                    ControlCard(
                        title = "Display brightness",
                        subtitle = brightnessMessage
                    ) {
                        Slider(
                            value = brightness.coerceIn(0f, 1f),
                            onValueChange = { value ->
                                brightness = value
                                if (Settings.System.canWrite(context)) {
                                    try {
                                        Settings.System.putInt(
                                            context.contentResolver,
                                            Settings.System.SCREEN_BRIGHTNESS_MODE,
                                            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
                                        )
                                        Settings.System.putInt(
                                            context.contentResolver,
                                            Settings.System.SCREEN_BRIGHTNESS,
                                            (value * 255).roundToInt()
                                        )
                                        brightnessMessage = "Live system control"
                                    } catch (e: Exception) {
                                        brightnessMessage = "Could not change brightness"
                                    }
                                } else {
                                    brightnessMessage = "Allow Modify system settings, then move slider again"
                                    context.startActivity(
                                        Intent(
                                            Settings.ACTION_MANAGE_WRITE_SETTINGS,
                                            Uri.parse("package:${context.packageName}")
                                        )
                                    )
                                }
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = Accent,
                                activeTrackColor = Accent,
                                inactiveTrackColor = Elevated
                            )
                        )
                        Text(
                            "${(brightness * 100).roundToInt()}%",
                            color = Muted,
                            fontSize = 12.sp
                        )
                    }
                }

                item {
                    ControlCard(
                        title = "Media volume",
                        subtitle = "Controls your actual media volume"
                    ) {
                        Slider(
                            value = volume.coerceIn(0f, 1f),
                            onValueChange = { value ->
                                volume = value
                                val max = audio.getStreamMaxVolume(
                                    AudioManager.STREAM_MUSIC
                                )
                                audio.setStreamVolume(
                                    AudioManager.STREAM_MUSIC,
                                    (value * max).roundToInt(),
                                    0
                                )
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = Accent,
                                activeTrackColor = Accent,
                                inactiveTrackColor = Elevated
                            )
                        )
                        Text(
                            "${(volume * 100).roundToInt()}%",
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
                        Text(
                            "Media session integration is next.",
                            color = Muted,
                            fontSize = 12.sp
                        )
                    }
                }

                item {
                    Text(
                        torchMessage.uppercase(),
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
fun ControlCard(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface, RoundedCornerShape(24.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(title, fontWeight = FontWeight.Medium)
        Text(subtitle, color = Muted, fontSize = 11.sp)
        content()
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
                    if (enabled) "On" else "Open settings",
                    color = if (enabled) Background.copy(alpha = 0.65f) else Muted,
                    fontSize = 11.sp
                )
            }
        }
    }
}
