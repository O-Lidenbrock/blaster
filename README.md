Volume Blaster (Android / Kotlin + Jetpack Compose)
Plays a gunshot sound effect every time you press Volume Up or Volume Down.
What's Included
Instant in-app trigger (MainActivity.kt): Intercepts hardware volume keys via dispatchKeyEvent using low-latency SoundPool (supports rapid-fire overlapping shots).
Optional system-wide trigger (VolumeButtonAccessibilityService.kt): Lets volume buttons fire the sound from any screen while the device is awake once enabled under Settings > Accessibility > Volume Blaster.
3 bundled sound effects (app/src/main/res/raw/): gunshot_pistol.wav, gunshot_shotgun.wav, and gunshot_rifle.wav. Replace them with any .wav or .mp3 files of the same name to customize the audio.
Controls: Armed toggle, Lock System Volume toggle (stops the volume slider from moving when firing), Haptic Recoil toggle, and shot counter.
How to Build & Run
1. Unzip VolumeBlasterApp.zip.
2. Open the VolumeBlasterApp folder in Android Studio (Ladybug / 2024.2 or newer).
3. Wait for Gradle Sync to finish (it will fetch Android Gradle Plugin 8.7.3 and Compose dependencies).
4. Connect your Android phone with USB Debugging enabled (or start an emulator) and click Run.
