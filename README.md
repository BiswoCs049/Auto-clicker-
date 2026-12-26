# Auto Tap Pro - Professional Auto Clicker for Android

[![Live Demo](https://img.shields.io/badge/Live%20Streaming%20Emulator-Try%20Now-00E676?style=for-the-badge&logo=android)](https://ais-pre-v6rbplduuktjdykqc7prfn-1031204033380.asia-southeast1.run.app)
[![Android](https://img.shields.io/badge/Platform-Android%207.0%2B-3DDC84?style=for-the-badge&logo=android)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin%202.0-7F52FF?style=for-the-badge&logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose)](https://developer.android.com/compose)

---

## 🚀 Live App & Direct Download Links

| Resource | Direct Link |
| :--- | :--- |
| **🌐 Live Streaming Emulator** | [Run Auto Tap Pro in Browser](https://ais-pre-v6rbplduuktjdykqc7prfn-1031204033380.asia-southeast1.run.app) |
| **🛠️ Development Environment** | [Open AI Studio Workspace](https://ais-dev-v6rbplduuktjdykqc7prfn-1031204033380.asia-southeast1.run.app) |
| **📦 Direct Project ZIP & APK** | Export directly via the AI Studio Settings Menu (**Project > Export as ZIP** / **Build APK**) |

---

Auto Tap Pro is a modern, high-performance, professional Android Auto Clicker application built with **Kotlin**, **Jetpack Compose**, and **Clean Architecture (MVVM)**. It automates screen interactions including rapid single-point clicking, sequential multi-target clicking, continuous swipe gestures, long presses, and recorded multi-touch macros.

---

## Features

### 1. Single Target Auto Clicker
- High-speed automatic clicking at any screen coordinate.
- Configurable click interval (down to 10ms) and touch duration.
- Infinite mode or customizable repetition count limit.
- Live in-app test canvas with real-time ripple visuals.
- Floating overlay controls with play, pause, resume, and stop.

### 2. Multi Target Sequencer
- Place and drag multiple numbered target pins (`#1`, `#2`, `#3`...).
- Independent click intervals and touch durations per target.
- Visual connection path between sequential points.
- Dynamic rearrangement and target management.

### 3. Auto Swipe & Scroll
- Smooth upward, downward, left, and right automated gestures.
- Quick direction presets (Scroll Down, Scroll Up, Swipe Left, Swipe Right).
- Configurable swipe duration (200ms - 2000ms) and repeat intervals.

### 4. Long Press Automation
- Sustained touch presses at customizable coordinates.
- Configurable hold duration (up to 5000ms).

### 5. Macro Recorder & Player
- Record actual user taps, long presses, and swipe gestures.
- Playback speed adjustment (0.5x, 1.0x, 2.0x, 5.0x).
- Loop playback count and infinite loop mode.
- Export and import macro configurations via JSON.

### 6. Draggable Floating Control Panel
- Semi-transparent overlay panel movable anywhere on screen.
- Controls: Play/Start, Pause, Resume, Stop, Add Target (`+`), Remove Target (`−`), Settings (`⚙`), Minimize (`🗕`), Close (`✕`).
- Live click counter badge and automation status indicator.
- Minimizes into a compact floating bubble on demand.

### 7. Customization & System Preferences
- **Themes**: Dark Cyber, Clean Minimal Light, Cyberpunk, Forest Sage, Harvest Amber, System Default.
- **Typography**: Modern System, Developer Mono, Classic Serif, Geometric Sans.
- **Overlay Sizes**: Compact (44dp), Standard (52dp), Large (60dp).
- **Feedback**: Audio beep sound and vibration haptic feedback.
- **Persistence**: Built on Room Database with DataStore Preferences.

---

## Technical Architecture

```
app/
├── data/
│   ├── database/          # Room DB, DAOs, Entities (Profiles, Targets, Macros, Sessions)
│   ├── preferences/       # Jetpack DataStore (Theme, Font, Overlay size, Haptics)
│   └── repository/        # Clean Architecture Repository pattern
├── domain/
│   └── models/            # AutomationMode, MacroAction, ClickTarget, AutomationConfig
├── automation/
│   ├── accessibility/     # AccessibilityService with dispatchGesture API
│   └── engine/            # Independent automation engine with jitter, speed, and stats
├── services/
│   └── FloatingOverlayService.kt # Foreground service managing WindowManager overlay
├── presentation/
│   ├── screens/           # Dashboard, SingleTarget, MultiTarget, Swipe, Macro, Stats, Settings
│   ├── components/        # InteractiveTestCanvas, PermissionBanner, StatCards
│   ├── navigation/        # Type-safe Navigation Compose routes
│   ├── theme/             # Dynamic M3 Color, Typography, and Theme system
│   └── viewmodel/         # MVVM ViewModels with StateFlow & Lifecycle awareness
└── utils/                 # AudioHapticHelper, PermissionHelper
```

---

## Installation & Setup Instructions

### Prerequisites
1. Android device or emulator running **Android 7.0 (API 24)** or higher.
2. Android Studio Ladybug / Meerkat or later with JDK 17+.

### Setup Steps
1. Clone or extract the project repository.
2. Open the project in Android Studio.
3. Allow Gradle to sync dependencies automatically.
4. Build and install on your target device:
   ```bash
   ./gradlew assembleDebug
   ```

### Permission Configuration
When launching Auto Tap Pro for the first time:
1. **Accessibility Service**: Go to `Settings > Accessibility > Downloaded Apps > Auto Tap Pro Automation Service` and toggle **ON**. This grants permission to dispatch tap and swipe gestures.
2. **Display Over Other Apps**: Allow `Auto Tap Pro` to display over other apps. This permits drawing the draggable floating control toolbar and target pins over external applications.
3. **Notification Permission**: On Android 13+, allow notifications so the foreground overlay service displays its persistent status notification.

---

## Building the Release APK

To generate a signed release APK:
```bash
./gradlew assembleRelease
```
The output APK will be generated at:
`app/build/outputs/apk/release/app-release.apk`
