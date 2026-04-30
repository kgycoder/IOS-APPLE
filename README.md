# iOS Launcher for Android

An iOS-inspired Android launcher with glassmorphism UI, built as a native Android launcher app.

## Features
- **iOS-style Home Screen** with 4x5 app grid, page swiping, page indicator dots
- **Glassmorphism UI** - frosted glass dock, widgets, control center
- **iOS Animations** - icon press bounce, wiggle edit mode, page parallax
- **Control Center** - Wi-Fi, Bluetooth, Airplane, DND, Flashlight, Brightness, Volume, Music Player
- **App Drawer** - Swipe up to open, search bar, all apps grid
- **Home Screen Widgets** - Clock, Date, Calendar, Weather
- **Dynamic Clock** - Large iOS-style time/date display
- **Dock** - 4-icon dock with glass background
- **Gesture Navigation** - Swipe up = App Drawer, Swipe down (right) = Control Center

## How to Build

### Via GitHub Actions (Recommended)
1. Fork/push this repo to GitHub
2. Go to Actions tab → "Build iOS Launcher APK"
3. Click "Run workflow" or push to main
4. Download APK from Artifacts

### Local Build
```bash
# Requires Android SDK, Java 17
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

## Installation
1. Download APK from GitHub Actions artifacts
2. Enable "Install from unknown sources" on Android
3. Install the APK
4. Go to Settings → Apps → Default Apps → Home App
5. Select "iOS Launcher"

## Gestures
| Gesture | Action |
|---|---|
| Swipe Up | Open App Drawer |
| Swipe Down (top-right) | Open Control Center |
| Long Press Home | Enter Edit/Wiggle Mode |
| Back in Edit Mode | Exit Edit Mode |

## Design Notes
- Glassmorphism: semi-transparent frosted glass layers
- iOS color palette: system blue #007AFF, system backgrounds
- San Francisco-inspired typography (system sans-serif-light for large text)
- iOS icon corner radius: 14dp (superellipse approximation)
- Dock glass: 55% white opacity with border stroke
