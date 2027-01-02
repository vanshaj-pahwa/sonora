<div align="center">

<img src="docs/readme/banner.jpg" alt="Sonora. Play anything. Skip the ads. Free and open source for Android. No account needed." width="100%">

<br>

**Press play. That is the whole setup.**<br>
No ads, no account, no subscription. Just YouTube Music, on Android, free and open source.

<a href="https://github.com/vanshaj-pahwa/sonora/releases/latest"><img src="docs/readme/download-button.png" alt="Download APK" width="240"></a>

<a href="https://github.com/vanshaj-pahwa/sonora/releases/latest"><img src="https://img.shields.io/github/v/release/vanshaj-pahwa/sonora?label=release&color=00A4FF" alt="Latest release"></a>
<img src="https://img.shields.io/badge/Android-8.0%2B-00A4FF" alt="Android 8.0 or newer">
<a href="LICENSE"><img src="https://img.shields.io/github/license/vanshaj-pahwa/sonora?color=00A4FF" alt="Licence: GPL-3.0"></a>

<sub>Music comes from YouTube. Sonora is not affiliated with YouTube or Google.</sub>

<br>

<p align="center">
<img src="docs/readme/panel-home.jpg" alt="Home with mixes and songs from the artists you picked." width="32%">
<img src="docs/readme/panel-player.jpg" alt="The player, with the current lyric line and the next song." width="32%">
<img src="docs/readme/panel-downloads.jpg" alt="A list of songs downloaded to the phone." width="32%">
</p>

</div>

## Why you'll like it

**The music doesn't stop.** Your queue runs out, and Sonora keeps going with songs like it.

**No awkward silence.** Crossfade between songs, or let them blend like a DJ set.

**Every word, on time.** Lyrics follow the song, often word by word. Tap a line to jump to it.

**Works on a plane.** Tap Get ready for a flight, pick your lists, and Sonora saves the songs with
their covers and lyrics before you lose signal.

**Straight to the song.** SponsorBlock can skip the talking, the intros and the sponsors.

**It dresses like your music.** The player takes its colours from the cover. Pick liquid glass or
classic, light or dark.

<div align="center">

<p align="center">
<img src="docs/readme/panel-lyrics.jpg" alt="Full screen synced lyrics with the current line highlighted." width="32%">
<img src="docs/readme/panel-artist.jpg" alt="An artist page with a list of popular songs." width="32%">
<img src="docs/readme/panel-library.jpg" alt="The Library, with downloads, most played songs, favourites and followed artists." width="32%">
</p>

<p align="center">
<img src="docs/readme/panel-widgets.jpg" alt="Sonora widgets on a home screen, showing the song that is playing." width="32%">
<img src="docs/readme/panel-look.jpg" alt="The Appearance page, with the theme, accent colour and player styles." width="32%">
<img src="docs/readme/panel-glass.jpg" alt="Home in the liquid glass look and in the classic look, side by side." width="32%">
</p>

</div>

<details>
<summary><b>Everything it does</b></summary>

<br>

**Listen**

- Play any song, album, playlist, video or podcast from YouTube Music, with no ads.
- Music keeps playing in the background and with the screen off.
- Switch a song between audio and video without losing your place.
- When a queue ends, similar songs keep playing. You can switch that off.
- Reorder the queue by dragging, or save it as a playlist.
- Your song, place and queue are still there when you reopen the app.
- When the signal drops, the song waits and goes on from the same spot by itself.
- A song that cannot be played is skipped, and Sonora tells you.
- Big controls: a black screen with a few very large buttons, for the gym, the kitchen or while driving.

**Sound**

- Crossfade between songs, with an optional DJ style blend.
- Change speed and pitch, even out the volume, or skip silence.
- Use your phone's equalizer.
- Skip sponsors and other non-music parts with SponsorBlock.
- Set a sleep timer, by minutes or until the song ends.
- See which device is playing, and switch to another one.

**Lyrics**

- Synced lyrics, full screen or inside the player, word by word where available.
- Several sources: Sonora Lyrics, LRCLIB, BetterLyrics, YouTube, and Spotify if you log in.
- Translate lyrics with your own OpenAI or Gemini key.
- Read Hindi and Punjabi lyrics in English letters. This needs no key.
- Correct lyrics yourself, or write them when a song has none.

**Find music**

- Pick a few artists on first start, and Home fills with their music.
- Search by typing or by voice, with songs from your own library included.
- Search your library on its own, also offline: playlists, songs, albums and artists as you type.
- Browse charts, new releases, moods and genres.
- Follow artists and get one alert a day when they release something new, with buttons to play it or add it to the queue.

**Your library**

- Download songs, albums and playlists, and play them without internet. Albums you save can download
  by themselves.
- Get ready for a flight: pick several lists at once, see how much space they need, and download
  them together. It carries on if you close the app or restart the phone.
- Songs you have played in full are kept too, and play offline without downloading them.
- Save a song to your phone as a normal music file, to play it in another app or send it to someone.
- With no internet, Home shows only the music you can play.
- Downloads wait for Wi-Fi unless you allow mobile data.
- Play music files that are already on your phone.
- Make your own playlists, or bring playlists, albums and Liked Songs over from Spotify: log in and
  paste or share a link, or use your Spotify data file without a login. Playlists from other apps
  can be imported with a converted file.
- See your most played songs, artists and albums, and your listening time.
- Back up and restore everything, by hand or automatically.

**Make it yours**

- Liquid glass or the classic look, in light or dark.
- Your own accent colour, or one from your wallpaper.
- Choose the artwork shape and the seek bar style in the player.
- Three home screen widgets, and app shortcuts.

**In the car and beyond**

- Android Auto, with Home, Favourites, Playlists and Downloaded.
- Show what you are playing on Discord, once you log in to it.
- With a Spotify login, see Canvas, the short looping videos, behind the player.
- Use a proxy if music is blocked where you are.

**Private by default**

- No account needed. Sign in only if you want your YouTube playlists and library.
- Listening stats and history stay on your phone, unless you turn on sending history to YouTube.
- Free and open source, so anyone can read the code.

</details>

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
| Run at startup | Finishing downloads and keeping scheduled tasks, such as auto backup, running after a reboot |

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

Sonora tells you when a new release is out. Tap Update to download and install it. On Android 12 and
newer it installs without asking again in most cases: Sonora closes, and a notification opens the new
version. You can also download the new APK and install it over the old one. Your library is kept.

**Why do some features ask me to log in to Spotify or add an API key?**

Spotify lyrics, Canvas and importing from Spotify links or Liked Songs need a Spotify login. Spotify
does not support using it this way, so use it at your own risk. AI lyric translation needs your own
OpenAI or Gemini key. The login and the key are both optional, and nothing uses them until you add
them.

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
