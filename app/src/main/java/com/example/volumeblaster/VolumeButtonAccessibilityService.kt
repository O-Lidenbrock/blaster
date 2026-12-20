package com.example.volumeblaster

import android.accessibilityservice.AccessibilityService
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

class VolumeButtonAccessibilityService : AccessibilityService() {

override fun onServiceConnected() {
super.onServiceConnected()
SoundManager.init(this)
}

override fun onAccessibilityEvent(event: AccessibilityEvent?) {
// Not needed; this service only listens for hardware volume key events.
}

override fun onInterrupt() {
// No ongoing feedback to interrupt.
}

override fun onKeyEvent(event: KeyEvent): Boolean {
if (!BlasterState.armed.value) return false
// Let MainActivity handle events when the app is in the foreground to avoid double-firing.
if (BlasterState.isActivityInForeground) return false

val isVolumeKey = event.keyCode == KeyEvent.KEYCODE_VOLUME_UP ||
event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN

if (!isVolumeKey) return false

if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
SoundManager.fire(this)
}

// Return true to block the system volume change when Lock System Volume is enabled.
return BlasterState.lockSystemVolume.value
}
}
