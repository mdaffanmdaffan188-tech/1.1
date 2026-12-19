# AI Game Pilot (Native Android — Kotlin + Jetpack Compose)

A privacy-first, **zero paid API** native Android screen-monitoring assistant built with Kotlin, Jetpack Compose, ML Kit On-device Text Recognition, `MediaProjection`, `AccessibilityService`, Room Database, and DataStore.

## Key Safety & Privacy Rules
- **100% On-Device**: All frame analysis and OCR run locally on the phone. No cloud AI, no API keys, no subscriptions.
- **No Ad Interaction / No Reward Farming**: `GamePilotAccessibilityService` is configured with `android:canPerformGestures="false"`. When an advertisement is detected, AI Game Pilot **pauses**, sends a notification (with visible countdown timer if found), and waits until you return to the game manually.
- **Explicit Consent**: Screen capture starts only after approving the Android `MediaProjection` system dialog.

## Project Structure (MVVM)
- `presentation/` — Material 3 theme (`Theme.kt`) and `PilotViewModel.kt`
- `screens/` — `DashboardScreen.kt`, `HistoryScreen.kt`, `SettingsScreen.kt`, `PermissionsScreen.kt`
- `components/` — `GlassCard.kt` (`GlassCard`, `StatusPill`, `StatTile`)
- `services/` — `ScreenCaptureService.kt`, `FloatingAssistantService.kt`, `PilotRuntimeState.kt`
- `accessibility/` — `GamePilotAccessibilityService.kt` (read-only package observer)
- `vision/` — `OcrEngine.kt` (ML Kit offline OCR) and `FrameVisualAnalyzer.kt` (pure Kotlin luminance/contrast/edge analyzer)
- `detection/` — `ScreenStateDetector.kt` (rules + timer regex + confidence scores)
- `database/` — `PilotDatabase.kt` (Room sessions + screen events)
- `settings/` — `SettingsDataStore.kt` (DataStore preferences)
- `notifications/` — `PilotNotificationManager.kt`
- `navigation/` — `AppNavHost.kt`

## Note on OpenCV
Instead of bundling a heavy 60–100 MB OpenCV native AAR that breaks simple Gradle syncs, `vision/FrameVisualAnalyzer.kt` provides lightweight, zero-dependency luminance, contrast, and edge-activity detection in Kotlin. You can optionally integrate OpenCV Android SDK later if you need custom template matching or contours.

## How to Build `app-debug.apk`

### Option A: Android Studio (PC)
1. Extract this ZIP and open the `AIGamePilot/` folder in **Android Studio**.
2. Let Gradle sync (JDK 17, Android SDK 35).
3. Run:
   ```bash
   gradle assembleDebug
   ```
   (or generate the wrapper once with `gradle wrapper` and run `./gradlew assembleDebug`).
4. Find the APK at:
   `app/build/outputs/apk/debug/app-debug.apk`

### Option B: Without a PC (GitHub Actions Cloud Build)
1. Upload the contents of `AIGamePilot/` to a new GitHub repository.
2. Open the **Actions** tab → **Build AI Game Pilot Debug APK** → **Run workflow**.
3. Once finished, download **AI-Game-Pilot-Debug-APK** directly to your phone and install.

## Signed Release APK
1. Generate a keystore once:
   ```bash
   keytool -genkey -v -keystore pilot-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias pilot
   ```
2. In Android Studio: **Build → Generate Signed Bundle / APK → APK**, select `pilot-release.jks`, and build the `release` variant.

## Verification Checklist
- Install `app-debug.apk` (`adb install app/build/outputs/apk/debug/app-debug.apk`).
- Open **Perms** tab and grant Overlay, Accessibility (optional, for app name), and Notifications.
- Tap **Start Monitoring** and accept the `MediaProjection` dialog.
- Verify live floating controls (draggable + minimizable `_` button), OCR state updates, Room history entries, Battery % / °C card, and automatic pause on ad screens.
