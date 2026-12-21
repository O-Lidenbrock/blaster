package com.example.volumeblaster

import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import android.provider.Settings
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
override fun onCreate(savedInstanceState: Bundle?) {
super.onCreate(savedInstanceState)
volumeControlStream = AudioManager.STREAM_MUSIC
SoundManager.init(this)

setContent {
MaterialTheme(
colorScheme = darkColorScheme(
primary = Color(0xFFFF6D00),
secondary = Color(0xFFFFAB40),
background = Color(0xFF121212),
surface = Color(0xFF1E1E1E)
)
) {
Surface(
modifier = Modifier.fillMaxSize(),
color = MaterialTheme.colorScheme.background
) {
VolumeBlasterScreen(
onTestFire = { SoundManager.fire(this) },
onOpenAccessibilitySettings = {
startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
}
)
}
}
}
}

override fun onResume() {
super.onResume()
BlasterState.isActivityInForeground = true
}

override fun onPause() {
super.onPause()
BlasterState.isActivityInForeground = false
}

override fun dispatchKeyEvent(event: KeyEvent): Boolean {
val isVolumeKey = event.keyCode == KeyEvent.KEYCODE_VOLUME_UP ||
event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN

if (isVolumeKey && BlasterState.armed.value) {
if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
SoundManager.fire(this)
}
if (BlasterState.lockSystemVolume.value) {
return true
}
}
return super.dispatchKeyEvent(event)
}
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun VolumeBlasterScreen(
onTestFire: () -> Unit,
onOpenAccessibilitySettings: () -> Unit
) {
val armed by BlasterState.armed.collectAsState()
val selectedWeapon by BlasterState.selectedWeapon.collectAsState()
val lockVolume by BlasterState.lockSystemVolume.collectAsState()
val haptics by BlasterState.hapticsEnabled.collectAsState()
val shotCount by BlasterState.shotCount.collectAsState()
val lastShotTimestamp by BlasterState.lastShotTimestamp.collectAsState()

var flashing by remember { mutableStateOf(false) }

LaunchedEffect(lastShotTimestamp) {
if (lastShotTimestamp > 0L) {
flashing = true
delay(90L)
flashing = false
}
}

val flashColor by animateColorAsState(
targetValue = if (flashing) Color(0x44FF6D00) else Color.Transparent,
animationSpec = tween(durationMillis = 120),
label = "muzzleFlash"
)

Box(
modifier = Modifier
.fillMaxSize()
.background(flashColor)
.padding(20.dp)
) {
Column(
modifier = Modifier.fillMaxSize(),
verticalArrangement = Arrangement.spacedBy(16.dp)
) {
Text(
text = "Volume Blaster",
fontSize = 28.sp,
fontWeight = FontWeight.Bold,
color = Color.White
)
Text(
text = "Press Volume Up or Volume Down to fire.",
fontSize = 15.sp,
color = Color(0xFFBDBDBD)
)

Card(
modifier = Modifier.fillMaxWidth(),
shape = RoundedCornerShape(16.dp),
colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
) {
Column(
modifier = Modifier
.fillMaxWidth()
.padding(20.dp),
horizontalAlignment = Alignment.CenterHorizontally
) {
Text(
text = "SHOTS FIRED",
fontSize = 12.sp,
letterSpacing = 1.5.sp,
color = Color(0xFF9E9E9E)
)
Text(
text = shotCount.toString(),
fontSize = 56.sp,
fontWeight = FontWeight.ExtraBold,
color = if (armed) Color(0xFFFF6D00) else Color(0xFF757575)
)
Spacer(modifier = Modifier.height(12.dp))
Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
Button(
onClick = onTestFire,
colors = ButtonDefaults.buttonColors(
containerColor = Color(0xFFFF6D00)
)
) {
Text("Test Fire")
}
OutlinedButton(onClick = { BlasterState.resetCounter() }) {
Text("Reset")
}
}
}
}

Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
Text(
text = "Sound Effect",
fontSize = 14.sp,
fontWeight = FontWeight.SemiBold,
color = Color(0xFFE0E0E0)
)
FlowRow(
modifier = Modifier.fillMaxWidth(),
horizontalArrangement = Arrangement.spacedBy(8.dp),
verticalArrangement = Arrangement.spacedBy(8.dp)
) {
WeaponSound.entries.forEach { weapon ->
FilterChip(
selected = selectedWeapon == weapon,
onClick = { BlasterState.selectWeapon(weapon) },
label = { Text(weapon.label) }
)
}
}
}

Card(
modifier = Modifier.fillMaxWidth(),
shape = RoundedCornerShape(16.dp),
colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
) {
Column(
modifier = Modifier
.fillMaxWidth()
.padding(16.dp),
verticalArrangement = Arrangement.spacedBy(12.dp)
) {
SettingToggleRow(
title = "Armed",
subtitle = "Play sound on Volume Up / Down",
checked = armed,
onCheckedChange = { BlasterState.setArmed(it) }
)
SettingToggleRow(
title = "Lock System Volume",
subtitle = "Prevent volume buttons from changing media volume",
checked = lockVolume,
onCheckedChange = { BlasterState.setLockSystemVolume(it) }
)
SettingToggleRow(
title = "Haptic Recoil",
subtitle = "Weapon-specific recoil, including a laser pulse",
checked = haptics,
onCheckedChange = { BlasterState.setHapticsEnabled(it) }
)
}
}

Spacer(modifier = Modifier.weight(1f))

Card(
modifier = Modifier.fillMaxWidth(),
shape = RoundedCornerShape(16.dp),
colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F26))
) {
Column(
modifier = Modifier
.fillMaxWidth()
.padding(16.dp),
verticalArrangement = Arrangement.spacedBy(8.dp)
) {
Text(
text = "Works Outside the App (Optional)",
fontWeight = FontWeight.SemiBold,
color = Color.White
)
Text(
text = "Enable Volume Blaster in Accessibility Settings to trigger sounds from any screen while the phone is awake.",
fontSize = 13.sp,
color = Color(0xFFB0BEC5)
)
OutlinedButton(
onClick = onOpenAccessibilitySettings,
modifier = Modifier.fillMaxWidth()
) {
Text("Open Accessibility Settings")
}
}
}
}
}
}

@Composable
private fun SettingToggleRow(
title: String,
subtitle: String,
checked: Boolean,
onCheckedChange: (Boolean) -> Unit
) {
Row(
modifier = Modifier.fillMaxWidth(),
verticalAlignment = Alignment.CenterVertically,
horizontalArrangement = Arrangement.SpaceBetween
) {
Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
Text(text = title, fontWeight = FontWeight.Medium, color = Color.White)
Text(text = subtitle, fontSize = 12.sp, color = Color(0xFF9E9E9E))
}
Switch(checked = checked, onCheckedChange = onCheckedChange)
}
}
