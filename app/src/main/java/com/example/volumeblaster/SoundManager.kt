package com.example.volumeblaster

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class WeaponSound(val label: String, val rawResId: Int) {
PISTOL("Pistol", R.raw.gunshot_pistol),
SHOTGUN("Shotgun", R.raw.gunshot_shotgun),
RIFLE("Rifle", R.raw.gunshot_rifle),
LASER("Laser", R.raw.gunshot_laser),
LIGHTSABER("Lightsaber", R.raw.gunshot_lightsaber)
}

object BlasterState {
private val _armed = MutableStateFlow(true)
val armed: StateFlow<Boolean> = _armed.asStateFlow()

private val _selectedWeapon = MutableStateFlow(WeaponSound.PISTOL)
val selectedWeapon: StateFlow<WeaponSound> = _selectedWeapon.asStateFlow()

private val _lockSystemVolume = MutableStateFlow(true)
val lockSystemVolume: StateFlow<Boolean> = _lockSystemVolume.asStateFlow()

private val _hapticsEnabled = MutableStateFlow(true)
val hapticsEnabled: StateFlow<Boolean> = _hapticsEnabled.asStateFlow()

private val _shotCount = MutableStateFlow(0)
val shotCount: StateFlow<Int> = _shotCount.asStateFlow()

private val _lastShotTimestamp = MutableStateFlow(0L)
val lastShotTimestamp: StateFlow<Long> = _lastShotTimestamp.asStateFlow()

@Volatile
var isActivityInForeground: Boolean = false

fun setArmed(value: Boolean) {
_armed.value = value
}

fun selectWeapon(weapon: WeaponSound) {
_selectedWeapon.value = weapon
}

fun setLockSystemVolume(value: Boolean) {
_lockSystemVolume.value = value
}

fun setHapticsEnabled(value: Boolean) {
_hapticsEnabled.value = value
}

fun recordShot() {
_shotCount.value += 1
_lastShotTimestamp.value = System.currentTimeMillis()
}

fun resetCounter() {
_shotCount.value = 0
}
}

object SoundManager {
private var soundPool: SoundPool? = null
private val soundIds = mutableMapOf<WeaponSound, Int>()
private var initialized = false

@Synchronized
fun init(context: Context) {
if (initialized) return
val appContext = context.applicationContext
val audioAttributes = AudioAttributes.Builder()
.setUsage(AudioAttributes.USAGE_GAME)
.setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
.build()

val pool = SoundPool.Builder()
.setMaxStreams(8)
.setAudioAttributes(audioAttributes)
.build()

WeaponSound.entries.forEach { weapon ->
soundIds[weapon] = pool.load(appContext, weapon.rawResId, 1)
}

soundPool = pool
initialized = true
}

fun fire(context: Context) {
init(context)
val weapon = BlasterState.selectedWeapon.value
val soundId = soundIds[weapon] ?: return
soundPool?.play(soundId, 1.0f, 1.0f, 1, 0, 1.0f)
BlasterState.recordShot()

if (BlasterState.hapticsEnabled.value) {
triggerHaptic(context.applicationContext, weapon)
}
}

private fun triggerHaptic(context: Context, weapon: WeaponSound) {
val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
manager?.defaultVibrator
} else {
@Suppress("DEPRECATION")
context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
} ?: return

if (vibrator.hasVibrator()) {
val effect = when (weapon) {
WeaponSound.RIFLE -> VibrationEffect.createOneShot(
70L,
255
)
WeaponSound.PISTOL -> VibrationEffect.createOneShot(
30L,
140
)
WeaponSound.LASER -> VibrationEffect.createOneShot(
40L,
180
)
WeaponSound.LIGHTSABER -> VibrationEffect.createOneShot(
55L,
200
)
WeaponSound.SHOTGUN -> VibrationEffect.createWaveform(
longArrayOf(0L, 25L, 20L, 35L, 20L, 55L),
intArrayOf(0, 160, 70, 220, 90, 255),
-1
)
}
vibrator.vibrate(effect)
}
}
}
