# README research for Sonora

Method: read the raw README of 25 GitHub repos through the API (15 Android apps, 6 of them music players, and 10 projects known for good READMEs), and noted the order of elements, badges, screenshots, download links, disclaimers and what could be cut.

## What makes a visitor understand the app in 10 seconds

- Icon, name and a one line tagline that names the category and the platform, all centred, before anything else. The tagline does the work: "a YouTube Music client for Android" in some form. See [InnerTune](https://github.com/z-huang/InnerTune), [ViMusic](https://github.com/vfsfitvnm/ViMusic), [Auxio](https://github.com/OxygenCobalt/Auxio), [NewPipe](https://github.com/TeamNewPipe/NewPipe), [RootlessJamesDSP](https://github.com/timschneeb/RootlessJamesDSP).
- One picture that shows the product before any prose. A wide banner or a framed device shot works better than a logo alone: [Excalidraw](https://github.com/excalidraw/excalidraw) (light and dark banner via `<picture>`), [Lawnchair](https://github.com/LawnchairLauncher/lawnchair) (one framed phone), [fzf](https://github.com/junegunn/fzf) and [ripgrep](https://github.com/BurntSushi/ripgrep) (a single screenshot right under the intro).
- A short paragraph of two or three sentences after the tagline, saying what it does and what it does not need. [LocalSend](https://github.com/localsend/localsend), [Insomnia](https://github.com/Kong/insomnia) and [Obtainium](https://github.com/ImranR98/Obtainium) each get the idea across in one paragraph.
- Screenshots high on the page. [ViMusic](https://github.com/vfsfitvnm/ViMusic) puts six screenshots directly under the tagline, before features, and reads instantly. [Metrolist](https://github.com/MetrolistGroup/Metrolist) and [Auxio](https://github.com/OxygenCobalt/Auxio) also show screens before the feature list.
- A row of jump links under the header (Features, Download, FAQ) helps on long pages: [bat](https://github.com/sharkdp/bat), [NewPipe](https://github.com/TeamNewPipe/NewPipe), [RootlessJamesDSP](https://github.com/timschneeb/RootlessJamesDSP).

## What makes them download it

- Store badges near the top, two or three of them, all the same height. Android apps converge on the same set: GitHub releases, IzzyOnDroid, F-Droid, sometimes Obtainium. [InnerTune](https://github.com/z-huang/InnerTune), [NewPipe](https://github.com/TeamNewPipe/NewPipe), [Auxio](https://github.com/OxygenCobalt/Auxio), [AntennaPod](https://github.com/AntennaPod/AntennaPod), [LibreTube](https://github.com/libre-tube/LibreTube).
- For a GitHub-only app, a badge that links straight to the APK file of the latest release, not to the releases page. [Metrolist](https://github.com/MetrolistGroup/Metrolist) does this, with a small line under it giving the minimum Android version.
- An Obtainium deep link gives GitHub-only apps an update path, since there is no store to auto-update from: [Metrolist](https://github.com/MetrolistGroup/Metrolist), [OuterTune](https://github.com/OuterTune/OuterTune).
- The minimum Android version written once, next to the download: [mihon](https://github.com/mihonapp/mihon) ("requires Android 8.0"), [Auxio](https://github.com/OxygenCobalt/Auxio) (an API 24+ badge), [LocalSend](https://github.com/localsend/localsend) (a compatibility table).
- Signing certificate hashes for people who verify APKs: [FlorisBoard](https://github.com/florisboard/florisboard), [Droid-ify](https://github.com/Droid-ify/client), [Obtainium](https://github.com/ImranR98/Obtainium).
- A short "why this one" section helps a skeptical visitor more than a longer feature list: [ripgrep](https://github.com/BurntSushi/ripgrep) has both "why should I use it" and "why shouldn't I"; [RootlessJamesDSP](https://github.com/timschneeb/RootlessJamesDSP) has "differences to other apps" and lists its limitations up front.

## What people skip

- Long badge walls. [Lawnchair](https://github.com/LawnchairLauncher/lawnchair) opens with nine badges and [Tauri](https://github.com/tauri-apps/tauri) with eight; most of them (CI, FOSSA, commit activity) mean nothing to someone deciding whether to install. Three or four is the norm on the clearest pages: [InnerTune](https://github.com/z-huang/InnerTune) (release, license, downloads, translation), [Auxio](https://github.com/OxygenCobalt/Auxio), [ripgrep](https://github.com/BurntSushi/ripgrep).
- A wall of text in the header. [Ventoy](https://github.com/ventoy/Ventoy) packs eight lines of capability claims into a centred heading and follows with long lists of tested systems; [Appwrite](https://github.com/appwrite/appwrite) opens with a full width console image and a long table of contents before saying much.
- "Powered by" sponsor logos and promo blocks above the fold: [Metrolist](https://github.com/MetrolistGroup/Metrolist) has four, [SimpMusic](https://github.com/maxrave-dev/SimpMusic) shows a Product Hunt badge and a banner for another app, [fzf](https://github.com/junegunn/fzf) puts merchandise before the description.
- Feature lists past about 20 bullets. [SimpMusic](https://github.com/maxrave-dev/SimpMusic) lists about 55, with "(NEW)" tags, and nothing stands out. The readable lists run 5 to 20: [Lawnchair](https://github.com/LawnchairLauncher/lawnchair) 5, [mihon](https://github.com/mihonapp/mihon) 8, [InnerTune](https://github.com/z-huang/InnerTune) 14, [ViMusic](https://github.com/vfsfitvnm/ViMusic) 16, [Metrolist](https://github.com/MetrolistGroup/Metrolist) 17.
- Screenshot dumps. [SimpMusic](https://github.com/maxrave-dev/SimpMusic) shows 19 images; [Metrolist](https://github.com/MetrolistGroup/Metrolist) shows 15 across three platforms. Three to six phone shots in one row, then a link to a gallery, is enough: [LibreTube](https://github.com/libre-tube/LibreTube), [OuterTune](https://github.com/OuterTune/OuterTune).
- Build instructions in the README. [Auxio](https://github.com/OxygenCobalt/Auxio) walks through Android Studio setup at length; [AntennaPod](https://github.com/AntennaPod/AntennaPod) and [mihon](https://github.com/mihonapp/mihon) point to CONTRIBUTING in one line instead.
- Install instructions for every platform inline. [bat](https://github.com/sharkdp/bat) runs to about 950 lines, mostly package managers. [Rustlings](https://github.com/rust-lang/rustlings) is the other extreme: seven lines that send you to a website.

## How music apps handle the YouTube disclaimer

- Standard wording, at the very bottom, under a "Disclaimer" heading: not affiliated with, funded, authorized or endorsed by YouTube or Google LLC, and trademarks belong to their owners. [ViMusic](https://github.com/vfsfitvnm/ViMusic), [InnerTune](https://github.com/z-huang/InnerTune), [Metrolist](https://github.com/MetrolistGroup/Metrolist). Nobody puts the affiliation line at the top.
- Terms of Service risk, separately and near the top, collapsed. [Metrolist](https://github.com/MetrolistGroup/Metrolist) puts a `[!WARNING]` callout under the header whose visible line is the one sentence ("use may violate YouTube's terms"), with the details in a `<details>` block.
- Region availability as its own warning: YouTube Music is not available in every country, so a VPN may be needed. [InnerTune](https://github.com/z-huang/InnerTune), [OuterTune](https://github.com/OuterTune/OuterTune), [Metrolist](https://github.com/MetrolistGroup/Metrolist).
- The long form: [SimpMusic](https://github.com/maxrave-dev/SimpMusic) has a five part legal section (non-commercial, no hosted media, user responsibility, a DMCA contact) and encourages users to pay for YouTube Premium to support artists. Thorough, but long enough that most visitors will not read it.
- Neighbouring apps state the same idea in their own domain: [mihon](https://github.com/mihonapp/mihon) says it has no affiliation with content providers and hosts nothing; [NewPipe](https://github.com/TeamNewPipe/NewPipe) warns about its trademark and Play Store terms in a callout.

## Patterns to use for Sonora

- Order: icon and name, one line tagline, three or four badges, download badges, one hero image or a row of three to five screenshots, a two or three sentence intro, features, then everything else. This matches [ViMusic](https://github.com/vfsfitvnm/ViMusic), [InnerTune](https://github.com/z-huang/InnerTune) and [Auxio](https://github.com/OxygenCobalt/Auxio).
- Badges: latest release, downloads, licence (GPL-3.0), minimum Android version. Skip CI and stars. [Auxio](https://github.com/OxygenCobalt/Auxio) uses almost exactly this set.
- Download: a GitHub badge linking to the latest APK directly, plus an Obtainium link, with one line under them for minimum Android version. Add F-Droid or IzzyOnDroid badges only once the app is actually listed. Model: [Metrolist](https://github.com/MetrolistGroup/Metrolist).
- Features: 8 to 15 bullets, grouped, each starting with a bold lead of two or three words, the way [Excalidraw](https://github.com/excalidraw/excalidraw), [Insomnia](https://github.com/Kong/insomnia) and [fzf](https://github.com/junegunn/fzf) do it. Put the things that set Sonora apart first. If the full list is long, put the rest in a `<details>` block.
- Use `<details>` for what only some readers need: the full feature list, the ToS note, build steps, credits. [Metrolist](https://github.com/MetrolistGroup/Metrolist), [LibreTube](https://github.com/libre-tube/LibreTube) (credits), [Insomnia](https://github.com/Kong/insomnia) (per-OS dev setup), [OuterTune](https://github.com/OuterTune/OuterTune) (the whole old README).
- A one line `[!NOTE]` under the downloads for region availability, and a short affiliation disclaimer at the bottom. Leave the long legal essay out.
- An honest "what it does not do" or "known limitations" section, after [RootlessJamesDSP](https://github.com/timschneeb/RootlessJamesDSP) and [ripgrep](https://github.com/BurntSushi/ripgrep). It builds trust quickly for a fork.
- One line naming SimpMusic as the upstream near the top, with full attribution in `## Credits`, the way [OuterTune](https://github.com/OuterTune/OuterTune) names InnerTune in its features intro.
- Contributing and build steps in one or two lines that link to a separate file, as [mihon](https://github.com/mihonapp/mihon) and [AntennaPod](https://github.com/AntennaPod/AntennaPod) do. Any sponsor or star ask goes once, near the end, never above the fold.
- Supply a dark variant for the banner with `<picture>` and `prefers-color-scheme`, as [Excalidraw](https://github.com/excalidraw/excalidraw) and [Lawnchair](https://github.com/LawnchairLauncher/lawnchair) do, since many GitHub visitors use dark mode.

## Sources

Android apps:
[SimpMusic](https://github.com/maxrave-dev/SimpMusic),
[InnerTune](https://github.com/z-huang/InnerTune),
[Metrolist](https://github.com/MetrolistGroup/Metrolist),
[OuterTune](https://github.com/OuterTune/OuterTune),
[ViMusic](https://github.com/vfsfitvnm/ViMusic),
[Auxio](https://github.com/OxygenCobalt/Auxio),
[RootlessJamesDSP](https://github.com/timschneeb/RootlessJamesDSP),
[NewPipe](https://github.com/TeamNewPipe/NewPipe),
[LibreTube](https://github.com/libre-tube/LibreTube),
[mihon](https://github.com/mihonapp/mihon),
[AntennaPod](https://github.com/AntennaPod/AntennaPod),
[FlorisBoard](https://github.com/florisboard/florisboard),
[Droid-ify](https://github.com/Droid-ify/client),
[Obtainium](https://github.com/ImranR98/Obtainium),
[Lawnchair](https://github.com/LawnchairLauncher/lawnchair)

Great READMEs:
[LocalSend](https://github.com/localsend/localsend),
[Excalidraw](https://github.com/excalidraw/excalidraw),
[Ventoy](https://github.com/ventoy/Ventoy),
[Rustlings](https://github.com/rust-lang/rustlings),
[bat](https://github.com/sharkdp/bat),
[fzf](https://github.com/junegunn/fzf),
[ripgrep](https://github.com/BurntSushi/ripgrep),
[Insomnia](https://github.com/Kong/insomnia),
[Tauri](https://github.com/tauri-apps/tauri),
[Appwrite](https://github.com/appwrite/appwrite)
