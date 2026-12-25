<div align="center">

<img src="docs/readme/banner.jpg" alt="Sonora. Play anything. Skip the ads. Free and open source for Android. No account needed." width="100%">

<br>

Sonora is a free, open source music player for Android. No ads, and signing in is optional.

<a href="https://github.com/vanshaj-pahwa/sonora/releases/latest"><img src="docs/readme/download-button.png" alt="Download APK" width="240"></a>

<a href="https://github.com/vanshaj-pahwa/sonora/releases/latest"><img src="https://img.shields.io/github/v/release/vanshaj-pahwa/sonora?label=release&color=00A4FF" alt="Latest release"></a>
<img src="https://img.shields.io/badge/Android-8.0%2B-00A4FF" alt="Android 8.0 or newer">
<a href="LICENSE"><img src="https://img.shields.io/github/license/vanshaj-pahwa/sonora?color=00A4FF" alt="Licence: GPL-3.0"></a>

<sub>Music comes from YouTube. Sonora is not affiliated with YouTube or Google.</sub>

<br>

<p align="center">
<img src="docs/readme/panel-home.jpg" alt="Home with mixes and songs from the artists you picked." width="32%">
<img src="docs/readme/panel-player.jpg" alt="The player, with the current lyric line and the next song." width="32%">
<img src="docs/readme/panel-artist.jpg" alt="An artist page with a list of popular songs." width="32%">
</p>

<p align="center">
<img src="docs/readme/panel-lyrics.jpg" alt="Full screen synced lyrics with the current line highlighted." width="32%">
<img src="docs/readme/panel-downloads.jpg" alt="A list of songs downloaded to the phone." width="32%">
<img src="docs/readme/panel-glass.jpg" alt="Home in the liquid glass look and in the classic look, side by side." width="32%">
</p>

</div>

## Features

- **No ads.** Play any song, album or video from YouTube Music, also in the background.
- **Offline.** Download songs, and play music files already on your phone.
- **Lyrics.** Synced lyrics, word by word, from several sources.
- **Endless queue.** When a playlist ends, Sonora picks what comes next from what you played.
- **Playback tools.** Crossfade, a sleep timer, and SponsorBlock to skip non-music parts.
- **No account needed.** Sign in only if you want your YouTube playlists and library.
- **Backups.** Back up and restore your library. Listening stats stay on your phone.
- **More ways to play.** Android Auto, a home screen widget, and an optional liquid glass look.

## Install

1. Download `sonora-<version>.apk` from the
   [latest release](https://github.com/vanshaj-pahwa/sonora/releases/latest).
2. Open it on your phone. If Android asks, allow installs from that app.
3. Open Sonora and play something.

Sonora needs Android 8.0 or newer on a 64-bit phone.

## Build

You need JDK 21 and the Android SDK. Set `ANDROID_HOME`, or open the project once in Android
Studio so it writes `local.properties`.

```bash
git clone https://github.com/vanshaj-pahwa/sonora.git
cd sonora
./gradlew :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/`. No API keys are needed. Release signing, CI
and the README images are covered in [docs/RELEASING.md](docs/RELEASING.md).

<details>
<summary><b>Permissions</b></summary>

<br>

| Permission | Used for |
|---|---|
| Internet, network state | Streaming, search and lyrics |
| Notifications | Playback controls and download progress |
| Music and audio | Playing music files already on your phone |
| Microphone | Voice search, asked for only when you tap it |
| Install apps | Installing an update you choose to download from inside Sonora |
| Run at startup | Keeping scheduled tasks, such as auto backup, running after a reboot |

</details>

<details>
<summary><b>Common questions</b></summary>

<br>

**Do I need a Google account?**

No. Search, playback, downloads and lyrics all work signed out. Sign in only to see your own YouTube
playlists and library.

**Why does Android warn me when I install it?**

Android warns about any app installed from outside the Play Store. Sonora is published only on
this repository's releases page.

**How do I update?**

Sonora tells you when a new release is out. You can also download the new APK and install it over
the old one. Your library is kept.

**Why do some features ask me to log in to Spotify or add an API key?**

Spotify lyrics and Canvas need a Spotify login. AI lyric translation needs your own OpenAI or
Gemini key. Both are optional and off by default.

</details>

## Contributing

Bug reports and pull requests are welcome. For a larger change, please
[open an issue](https://github.com/vanshaj-pahwa/sonora/issues) first so we can agree on the
approach.

## Support

If Sonora is useful to you, a star helps other people find it. You can also
[sponsor the work](https://github.com/sponsors/vanshaj-pahwa).

## Credits

Sonora is a fork of [SimpMusic](https://github.com/maxrave-dev/SimpMusic) by Tuan Minh Nguyen Duc
([maxrave-dev](https://github.com/maxrave-dev)), licensed under GPL-3.0. It is the foundation this
app is built on, and the work of its author and contributors is gratefully acknowledged.

Sonora also builds on:

- [PipePipeExtractor](https://github.com/maxrave-dev/PipePipeExtractor) and BravePipeExtractor,
  for stream extraction
- [NewPipe Extractor](https://github.com/TeamNewPipe/NewPipeExtractor), upstream of the above
- [SponsorBlock](https://sponsor.ajay.app/), for skipping non-music segments
- [LRCLIB](https://lrclib.net/) and BetterLyrics, for lyrics
- [Auxio](https://github.com/OxygenCobalt/Auxio), for its shuffle order

## Licence

Sonora is licensed under the [GNU General Public License v3.0](LICENSE), inherited from SimpMusic.
You may use, change and share it under the same terms. Any version you distribute must stay
GPL-3.0, keep its source available, and keep the copyright notices of earlier authors.

Copyright (C) 2026 Vanshaj Pahwa, for changes made in this fork.

## Disclaimer

Sonora is not affiliated with, endorsed by, or sponsored by YouTube, Google, Spotify or TIDAL. All
trademarks belong to their owners.
