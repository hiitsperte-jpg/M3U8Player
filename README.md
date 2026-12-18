# M3U8 Player

A lean Android video player for streaming links: HLS (`.m3u8`), DASH (`.mpd`) and progressive (`.mp4`). Paste any stream you have rights to, or tap one of the built-in free channels.

## Features

- Plays HLS, DASH and MP4 with ExoPlayer (Media3 1.3.1), HLS and DASH modules included
- Saved stream library in Room, seeded with free public channels: NASA TV Public, DW English, France 24 English, Red Bull TV
- Opens `.m3u8` / `.mpd` / `.mp4` links straight from the browser (VIEW intent filter)
- Full-screen player with controls, subtitle toggle, buffering indicator and a Retry button on playback errors
- Back button closes the player back to the library
- Material You dynamic colour (Material 3)

The built-in list is free channels whose operators publish their live HLS feeds openly; BBC and Sky are deliberately absent (their live streams are DRM/subscription or iPlayer-only).

## Build

```
./gradlew assembleDebug
```

JDK 17, Android SDK 34 (AGP 8.5.2, Kotlin 1.9.24, KSP for Room). minSdk 26, targetSdk 34.

## Releases

Push a commit to `main` whose message contains `[release]` and CI builds the debug APK, packages a source zip and publishes both to a GitHub release.

MIT License, (c) 2026 Matthew.
