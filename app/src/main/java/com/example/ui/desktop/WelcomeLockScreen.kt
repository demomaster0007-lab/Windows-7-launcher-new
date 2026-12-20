package com.example.ui.desktop

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UserProfile
import com.example.ui.theme.AeroSansFamily
import com.example.viewmodel.PowerOverlayState
import kotlin.math.sin

@Composable
fun PowerAndWelcomeOverlay(
    state: PowerOverlayState,
    profiles: List<UserProfile>,
    activeProfile: UserProfile,
    onSelectProfile: (String) -> Unit,
    onVerifyPin: (UserProfile, String) -> Boolean,
    onUnlock: () -> Unit,
    onWake: () -> Unit
) {
    if (state == PowerOverlayState.NONE) return

    when (state) {
        PowerOverlayState.SCREENSAVER -> {
            val anim = rememberInfiniteTransition(label = "bubbles")
            val phase by anim.animateFloat(
                initialValue = 0f,
                targetValue = 6.283f,
                animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
                label = "phase"
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF050A14))
                    .clickable(onClick = onWake)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    for (i in 0 until 7) {
                        val cx = size.width * (0.2f + 0.6f * ((sin(phase + i * 1.1f) + 1f) / 2f))
                        val cy = size.height * (0.15f + 0.7f * ((sin(phase * 0.8f + i * 1.7f) + 1f) / 2f))
                        val r = 46f + (i % 3) * 28f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x557DD3FC), Color(0x2238BDF8), Color(0x66FFFFFF)),
                                center = Offset(cx - r * 0.25f, cy - r * 0.25f),
                                radius = r
                            ),
                            radius = r,
                            center = Offset(cx, cy)
                        )
                    }
                }
                Text(
                    text = "Tap anywhere to wake Aero7",
                    color = Color.White.copy(alpha = 0.6f),
                    fontFamily = AeroSansFamily,
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 36.dp)
                )
            }
        }

        PowerOverlayState.SLEEPING -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clickable(onClick = onWake),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Sleep Mode", color = Color.White.copy(alpha = 0.55f), fontFamily = AeroSansFamily, fontSize = 18.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Tap anywhere to resume", color = Color.White.copy(alpha = 0.35f), fontSize = 12.sp)
                }
            }
        }

        PowerOverlayState.SHUTDOWN -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF040912))
                    .clickable(onClick = onWake),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.PowerSettingsNew, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(52.dp))
                    Spacer(Modifier.height(14.dp))
                    Text("Aero7 Desktop is shut down", color = Color.White, fontFamily = AeroSansFamily, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(6.dp))
                    Text("Tap anywhere to power on", color = Color(0xFF94A3B8), fontSize = 13.sp)
                }
            }
        }

        PowerOverlayState.LOGGING_ON, PowerOverlayState.RESTARTING -> {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(R.drawable.img_wallpaper_aurora),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(modifier = Modifier.fillMaxSize().background(Color(0x66062147)))
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(14.dp))
                        Text(
                            text = if (state == PowerOverlayState.RESTARTING) "Restarting..." else "Welcome",
                            fontFamily = AeroSansFamily,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Light,
                            color = Color.White
                        )
                    }
                    Spacer(Modifier.height(48.dp))
                    Text(
                        text = "Aero7 Desktop Environment",
                        fontFamily = AeroSansFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        PowerOverlayState.WELCOME_LOCK -> {
            var pin by remember(activeProfile.id) { mutableStateOf("") }
            var errorText by remember { mutableStateOf<String?>(null) }

            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(R.drawable.img_wallpaper_aurora),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(modifier = Modifier.fillMaxSize().background(Color(0x55062147)))

                Column(
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    UserAvatarImage(drawableRes = R.drawable.img_user_avatar, size = 104.dp)
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = activeProfile.displayName,
                        fontFamily = AeroSansFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                    Spacer(Modifier.height(14.dp))

                    if (activeProfile.pinHash.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = pin,
                                onValueChange = { pin = it; errorText = null },
                                placeholder = { Text("Launcher PIN", color = Color.White.copy(alpha = 0.7f)) },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color.White,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.6f),
                                    focusedContainerColor = Color(0x44000000),
                                    unfocusedContainerColor = Color(0x33000000)
                                ),
                                modifier = Modifier.width(200.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF0284C7))
                                    .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                    .clickable {
                                        if (onVerifyPin(activeProfile, pin)) onUnlock()
                                        else errorText = "Incorrect launcher PIN"
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Sign in", tint = Color.White)
                            }
                        }
                        if (errorText != null) {
                            Text(errorText ?: "", color = Color(0xFFFCA5A5), fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0x880284C7))
                                .border(1.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                                .clickable(onClick = onUnlock)
                                .padding(horizontal = 24.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Enter Desktop", color = Color.White, fontFamily = AeroSansFamily, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }

                    if (profiles.size > 1) {
                        Spacer(Modifier.height(22.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            profiles.forEach { prof ->
                                val selected = prof.id == activeProfile.id
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selected) Color.White.copy(alpha = 0.25f) else Color.Transparent)
                                        .clickable { onSelectProfile(prof.id) }
                                        .padding(8.dp)
                                ) {
                                    UserAvatarImage(R.drawable.img_user_avatar, size = 38.dp)
                                    Text(prof.displayName, color = Color.White, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "Local launcher profile lock · Does not access Android credentials",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 26.dp)
                )
            }
        }

        PowerOverlayState.NONE -> Unit
    }
}
