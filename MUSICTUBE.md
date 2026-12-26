# MusicTube

MusicTube is a personal, open-source Android media player project based on [NewPipe](https://github.com/TeamNewPipe/NewPipe).

## Project identity

- Android application ID: `com.alcides990.musictube`
- Display name: `MusicTube`
- Gradle root project: `MusicTube`
- Upstream project: TeamNewPipe/NewPipe
- License: GPL-3.0-or-later (see [LICENSE](LICENSE))

## Features inherited from NewPipe

- Search and stream supported video/audio services.
- Background playback and picture-in-picture / popup playback where supported.
- Play queues, playlists, subscriptions, bookmarks and history.
- Download audio and video streams where supported by the source.
- Local playback and offline access to downloaded files.
- Dark and fully black AMOLED theme options in Appearance settings.

## Build

Open the repository in Android Studio and let Gradle sync. The project uses the Gradle wrapper included in the repository and requires the JDK version configured by the project (Java 21 toolchain).

To build the debug APK from a terminal:

```bash
./gradlew assembleDebug
```

The APK is generated under `app/build/outputs/apk/debug/`.

## Important

MusicTube is an independent fork. It is not affiliated with YouTube or TeamNewPipe. Service compatibility can change when upstream services change. Respect the terms and rights applicable to content you access.

This project is distributed under GPL-3.0-or-later. Source code and notices from the upstream project are retained; derivative distributions must comply with the license.
