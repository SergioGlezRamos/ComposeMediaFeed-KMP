# ComposeMediaFeed KMP

A short-video app for Android and iOS built with Kotlin Multiplatform and Compose Multiplatform. The UI, navigation, data and logic are shared. It runs entirely on the device: there is no server, and likes, comments, saved videos and recorded clips are stored locally.

![Feed, profile, comments and publishing a video, running on Android](docs/capturas.jpg)

## Features

- Vertical "For you" and "Following" feeds, with preloading of neighbouring videos, double tap to like, and pause.
- Comments, creator profiles, search and following.
- Recording of clips up to one minute long, published to your own profile.
- Profile with published, saved and liked videos.
- Light, dark or system theme, and playback settings.

Sign-in is simulated: it validates the input and creates a local profile, without sending or storing the password. Inbox notifications, creators and initial comments are demo content. The app's interface is in Spanish.

## Tech stack

Kotlin 2.5 · Compose Multiplatform and Material 3 · Navigation 3 · Room 3 · DataStore · Koin · Coil 3 · Coroutines and Flow · Gradle with a version catalog.

## Structure

| Folder | Contents |
|---|---|
| `shared` | Everything both apps have in common, including the screens |
| `androidApp` | Android application: activity, splash screen and icon |
| `iosApp` | Xcode project that hosts the shared UI |

Inside `shared`, the `core` packages hold models, data, design system, navigation and player, and each `feature` package holds one screen or flow. Features do not depend on each other; the `app` package wires them together.

Only what depends on the system is written twice:

| | Android | iOS |
|---|---|---|
| Playback | Media3 ExoPlayer | AVQueuePlayer and AVPlayerLooper |
| Recording | CameraX | AVCaptureSession |
| Posters | MediaMetadataRetriever | AVAssetImageGenerator |
| Sharing | `ACTION_SEND` | UIActivityViewController |

The database stores file names instead of full paths, because iOS can move the app's folder on every update. `MediaLocator` turns them into addresses the player understands.

The player shares three instances between the visible page and its neighbours (`SlotPool`), so moving forward one video only loads one new one.

## Build

Requires JDK 17 or later and Android SDK 37. The Android app runs on Android 8 (API 26) and above.

```bash
./gradlew :androidApp:installDebug
```

For iOS, open `iosApp/iosApp.xcodeproj` in Xcode 27 on a Mac and run the `iosApp` scheme. Xcode builds the shared framework through Gradle. The iOS app runs on iOS 18 and above, on a device or an Apple silicon simulator.

## Tests

```bash
./gradlew :shared:testAndroidHostTest              # shared unit tests
./gradlew :shared:iosSimulatorArm64Test            # the same tests on iOS, requires a Mac
./gradlew :shared:connectedAndroidDeviceTest       # database tests, requires an emulator
./gradlew :androidApp:connectedDebugAndroidTest    # end-to-end tests, requires an emulator
./gradlew :androidApp:lintDebug
```

## Branches

The project uses GitFlow: `main` holds the released versions, `develop` is the integration branch, and work happens in `feature/*` and `release/*` branches.
