# PDF Reader

PDF Reader is an offline Android app built with Kotlin, Jetpack Compose, and Material 3. It uses Android's `PdfRenderer` and Storage Access Framework (SAF) for document access.

## Features

- Open and read PDF documents through SAF
- Navigate pages, zoom, restore the last page, and manage bookmarks
- Search PDF text offline
- Use light, dark, or system theme
- Add local highlight and pen overlays without changing the source PDF
- Merge PDFs and extract a selected page range
- Export a selected page range as separate PNG files

Local annotation overlays are stored by the app and are not embedded in source PDFs or included in merge, split, or image-export output.

## Requirements

- Android 9 (API 28) or newer
- JDK 21
- Android SDK Platform 35 and Build Tools 35.0.0
- Gradle Wrapper 8.14.8

## Build

From the project directory on Windows:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:assembleRelease
```

Generated APKs:

- Debug: `app\build\outputs\apk\debug\app-debug.apk`
- Signed release: `app\build\outputs\apk\release\app-release.apk`

The signed release APK is 4,200,483 bytes.

Release builds use R8 minification and resource shrinking. Signing settings are read locally from the ignored `key.properties` file and `keystore\pdf-reader-release.jks`. Never commit the keystore or signing passwords.

## Verification

Debug and signed release APK builds have succeeded. `apksigner` verified the release APK with APK Signature Scheme v2. The release APK metadata reports minimum SDK 28 and target SDK 35. Runtime testing on physical devices or emulators has not been completed because no Android device or emulator is currently available.
