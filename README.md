# Slide (Android Sliding Puzzle)

Jetpack Compose sliding puzzle with **3×3 / 4×4**, built-in photos, **gallery image picker**, scoring, auto-solver, and replay.

## Requirements

- Android Studio (latest stable recommended)
- JDK 17
- Android SDK / build tools (Gradle will guide you)

## Run (Debug)

Open the project in Android Studio and press **Run**, or from the project root:

```bash
./gradlew :app:assembleDebug
```

APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Release (Google Play)

This project is configured to build an **App Bundle (AAB)** for Play.

### 1) Create a keystore (one-time)

Example (you can choose your own values):

```bash
keytool -genkeypair \
  -v \
  -keystore release.keystore \
  -alias release \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

Store `release.keystore` somewhere safe (back it up).

### 2) Create `keystore.properties` (do not commit)

Copy the example and fill in your secrets:

```bash
cp keystore.properties.example keystore.properties
```

`keystore.properties` format:

```properties
storeFile=release.keystore
storePassword=CHANGE_ME
keyAlias=release
keyPassword=CHANGE_ME
```

> `keystore.properties` is ignored by `.gitignore`.

### 3) Build the AAB

```bash
./gradlew :app:bundleRelease
```

AAB output:

```text
app/build/outputs/bundle/release/app-release.aab
```

Upload that `app-release.aab` to Google Play Console.

### 4) Versioning for updates

Before every Play upload, bump these in `app/build.gradle.kts`:

- `versionCode` (must increase every release)
- `versionName` (user-visible)

## Features

- **3×3 / 4×4** board sizes
- **Difficulty** (shuffle distance): Easy / Normal / Hard
- **Pictures**:
  - Built-in real photos (bundled)
  - Pick any image from your phone (**gallery picker**)
- **Auto-solve** + **Cancel**
  - Shows elapsed solve time and expanded node count
  - May show a “Hard board” pop-up (does not stop unless you choose)
- **Replay** after solving (replays the move sequence slowly)
- **Solvable shuffle only** (parity check + random-walk shuffle)

## Photo licensing / attribution

Built-in photos are downloaded from Wikimedia Commons and included in:

```text
app/src/main/res/drawable-nodpi/
```

If you publish on Google Play, ensure you comply with the license terms of each image (attribution requirements, etc.).

