# Tailender

Group ride app for motorcycle clubs. Product, design and stack docs are in [docs/](docs/); the build plan is in [docs/superpowers/plans/](docs/superpowers/plans/).

## Layout
- `shared/`: Kotlin Multiplatform core used by both apps
- `androidApp/`: Android app (Jetpack Compose)
- `iosApp/`: iOS app (SwiftUI)

Started from JetBrains' [KMP-App-Template-Native](https://github.com/Kotlin/KMP-App-Template-Native) (Apache-2.0, license in [docs/licenses](docs/licenses/)).

## Setup
- JDK 21, Android SDK, Xcode.
- Copy `local.properties.example` → `local.properties` and `iosApp/Configuration/Secrets.xcconfig.example` → `Secrets.xcconfig`, and fill in the keys.

## Build and test
```bash
./gradlew :shared:jvmTest :androidApp:assembleDebug
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'generic/platform=iOS Simulator' ARCHS=arm64 build
```
