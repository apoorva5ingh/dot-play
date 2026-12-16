# dot(.)music · Android

A native Kotlin + Compose music discovery app inspired by [Dot-Play](https://github.com/ansh-logics/Dot-Play). Independent project; not affiliated with Google or YouTube.

## Install
Open [Android APK builds](https://github.com/apoorva5ingh/dot-play/actions). Select a successful run and download the `dot-music-android-debug` artifact. Unzip it and install the APK on Android 8 or newer.

## Features
- Official visible YouTube IFrame playback; paste a video URL or ID.
- Search with your own YouTube Data API v3 key (enter in Settings or set `YOUTUBE_API_KEY` in local.properties).
- Room-based local history and favorites, queue, shuffle, repeat, sleep timer.
- Four basic player styles, animated vinyl, line-synced LRCLIB lyrics, dark/light mode.

## Build locally
JDK 17, SDK 35, Gradle 8.9. Open in Android Studio or run `gradle assembleDebug`. For a wrapper run `gradle wrapper --gradle-version 8.9`. For release run `./gradlew assembleRelease` and sign the unsigned APK.

## Limits
No background or hidden playback, no audio extraction or bypassing video restrictions. Google sign-in/library synchronization, playlist import, listening rooms, true word-timed and kinetic lyrics, widget and Media3 service are not implemented. This is an initial Android build, not desktop parity. Search requires a user-provided key; stored keys are not guaranteed confidential on a compromised device. Playback and lyric availability depend on providers.

Android implementation prepared for Apoorva Deep Singh. Original desktop project credited above.
