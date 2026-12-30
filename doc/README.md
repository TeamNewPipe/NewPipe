<p align="center"><a href="https://github.com/TeamNewPipe/NewPipe"><img src="/assets/new_pipe_icon_5.png" width="150" alt="NewPipe Fork"></a></p> 
<h2 align="center"><b>NewPipe Fork</b></h2>
<h4 align="center">Unofficial personal fork of NewPipe, maintained by <a href="https://github.com/JanDziaslo">JanDziaslo</a>.</h4>

<p align="center">
<a href="https://www.gnu.org/licenses/gpl-3.0" alt="License: GPLv3"><img src="https://img.shields.io/badge/License-GPL%20v3-blue.svg"></a>
<a href="https://github.com/JanDziaslo/NewPipe/actions/workflows/ci.yml" alt="Build Status"><img src="https://github.com/JanDziaslo/NewPipe/actions/workflows/ci.yml/badge.svg" ></a>
</p>

<hr>
<p align="center"><a href="#about-this-fork">About this fork</a> &bull; <a href="#screenshots">Screenshots</a> &bull; <a href="#supported-services">Supported Services</a> &bull; <a href="#description">Description</a> &bull; <a href="#installation-and-updates">Installation and updates</a> &bull; <a href="#license">License</a></p>
<hr>

## About this fork

> [!warning]
> **This is an unofficial fork made for personal use. It is NOT affiliated with, sponsored by, or endorsed by the NewPipe project, TeamNewPipe, or NewPipe e.V.**
>
> "NewPipe" is a registered word mark of NewPipe e.V. (see [its trademark policy](https://newpipe-ev.de/policy/trademark/)), and the NewPipe name and logo belong to the NewPipe project. They are used in this repository only to describe which upstream project this fork is based on — not to claim ownership of, or any connection to, the original project.
>
> The original project lives at **https://github.com/TeamNewPipe/NewPipe**. If you want the official app, get it there, from [newpipe.net](https://newpipe.net), or from F-Droid. Please report bugs in upstream functionality to the upstream tracker, not here. Only this fork's own changes (see below) are supported in this repository.

This fork is periodically synced with upstream's `dev` branch and exists mainly for its maintainer's personal use. Upstream changes may be picked up with a delay, and fork-specific changes may occasionally be dropped when they conflict with upstream.

### Differences from upstream

- **SponsorBlock** — optional, off by default. When enabled in *Settings → Video and audio → SponsorBlock*, YouTube segments (sponsor, self-promo, interaction, intro, outro, …) are automatically skipped, shown as markers on the seek bar, and announced with a toast. Categories are configurable per type; segment data comes from the SponsorBlock server (`https://sponsor.ajay.app` by default, changeable in settings) using its privacy-preserving hash-prefix API.
- **Personal release builds** — APKs built by GitHub Actions (`.github/workflows/build-release-apk.yml`) and published as Releases in this repository. The release tag is derived automatically from the app version in the repo (`v<version>-personal`, e.g. `v0.29.3-personal` for version 0.29.3): after syncing a newer upstream version, the next build creates the matching Release on its own. Builds run from this fork's `dev` branch (synced with upstream `dev`), not from upstream's `master` release branch, so a personal build tagged e.g. `v0.29.3-personal` carries version name 0.29.3 but may already contain fixes and changes that landed on upstream `dev` after the official 0.29.3 tag — i.e. it can be slightly ahead of the official release of the same version. Rebuilding the same version replaces the APK in the existing Release instead of creating a new one: if a build turns out to be broken, push a fix and rerun the workflow — the Release notes (including the fork-changes list and the built-from commit) are regenerated and the APK asset is replaced in place. Signed with this fork's own key when configured, otherwise with the debug key of the `continuous` build type.
  - Each Release's notes are generated automatically and consist of two parts: the **upstream changelog** for that NewPipe version (from `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`, falling back to the upstream release notes), followed by **this fork's own changes** — the list of commits that exist in this fork but not on upstream's `dev` branch (e.g. the SponsorBlock commits), so you can see exactly what a personal build adds on top of the official release.

Everything else is upstream NewPipe — see the upstream [website](https://newpipe.net), [blog](https://newpipe.net/blog/), [FAQ](https://newpipe.net/FAQ/) and [documentation](https://teamnewpipe.github.io/documentation/).

## Screenshots

[<img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/00.png" width=160>](/fastlane/metadata/android/en-US/images/phoneScreenshots/00.png)
[<img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/01.png" width=160>](/fastlane/metadata/android/en-US/images/phoneScreenshots/01.png)
[<img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/02.png" width=160>](/fastlane/metadata/android/en-US/images/phoneScreenshots/02.png)
[<img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/03.png" width=160>](/fastlane/metadata/android/en-US/images/phoneScreenshots/03.png)
[<img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/04.png" width=160>](/fastlane/metadata/android/en-US/images/phoneScreenshots/04.png)
[<img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/05.png" width=160>](/fastlane/metadata/android/en-US/images/phoneScreenshots/05.png)
[<img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/06.png" width=160>](/fastlane/metadata/android/en-US/images/phoneScreenshots/06.png)
[<img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/07.png" width=160>](/fastlane/metadata/android/en-US/images/phoneScreenshots/07.png)
[<img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/08.png" width=160>](/fastlane/metadata/android/en-US/images/phoneScreenshots/08.png)
<br/><br/>
[<img src="/fastlane/metadata/android/en-US/images/tenInchScreenshots/09.png" width=405>](/fastlane/metadata/android/en-US/images/tenInchScreenshots/09.png)
[<img src="/fastlane/metadata/android/en-US/images/tenInchScreenshots/10.png" width=405>](/fastlane/metadata/android/en-US/images/tenInchScreenshots/10.png)

### Supported Services

The app currently supports these services:

<!-- We link to the service websites separately to avoid people accidentally opening a website they didn't want to. -->
* YouTube ([website](https://www.youtube.com/)) and YouTube Music ([website](https://music.youtube.com/)) ([wiki](https://en.wikipedia.org/wiki/YouTube))
* PeerTube ([website](https://joinpeertube.org/)) and all its instances (open the website to know what that means!) ([wiki](https://en.wikipedia.org/wiki/PeerTube))
* Bandcamp ([website](https://bandcamp.com/)) ([wiki](https://en.wikipedia.org/wiki/Bandcamp))
* SoundCloud ([website](https://soundcloud.com/)) ([wiki](https://en.wikipedia.org/wiki/SoundCloud))
* media.ccc.de ([website](https://media.ccc.de/)) ([wiki](https://en.wikipedia.org/wiki/Chaos_Computer_Club))

## Description

NewPipe works by fetching the required data from the official API (e.g. PeerTube) of the service you're using. If the official API is restricted (e.g. YouTube) for our purposes, or is proprietary, the app parses the website or uses an internal API instead. This means that you don't need an account on any service to use NewPipe.

Also, since they are free and open source software, neither the app nor the Extractor use any proprietary libraries or frameworks, such as Google Play Services. This means you can use NewPipe on devices or custom ROMs that do not have Google apps installed.

### Features

* Watch videos at resolutions up to 4K
* Listen to audio in the background, only loading the audio stream to save data
* Popup mode (floating player, aka Picture-in-Picture)
* Watch live streams
* Show/hide subtitles/closed captions
* Search videos and audios (on YouTube, you can specify the content language as well)
* Enqueue videos (and optionally save them as local playlists)
* Show/hide general information about videos (such as description and tags)
* Show/hide next/related videos
* Show/hide comments
* Search videos, audios, channels, playlists and albums
* Browse videos and audios within a channel
* Subscribe to channels (yes, without logging into any account!)
* Get notifications about new videos from channels you're subscribed to
* Create and edit channel groups (for easier browsing and management)
* Browse video feeds generated from your channel groups
* View and search your watch history
* Search and watch playlists (these are remote playlists, which means they're fetched from the service you're browsing)
* Create and edit local playlists (these are created and saved within the app, and have nothing to do with any service)
* Download videos/audios/subtitles (closed captions)
* Open in Kodi
* Watch/Block age-restricted material
* *(fork only)* Automatically skip SponsorBlock segments on YouTube (optional, off by default)

## Installation and updates

This fork is **not** available on F-Droid or in the Google Play Store (putting NewPipe, or any fork of it, into the Google Play Store violates their terms). Install it from this repository instead:

1. Download the APK from this fork's [GitHub Releases](https://github.com/JanDziaslo/NewPipe/releases), or build one with the *Build personal APK* action in this repo's Actions tab.
2. Or build it yourself: `./gradlew assembleDebug` (debug-signed) or `./gradlew assembleRelease`.

Signing keys: APKs from this fork are signed with this fork's own key (when configured in CI) or with a debug key — **not** with the official NewPipe signing key. The official fingerprint published by the NewPipe project therefore does not apply to this fork's builds. Because the signing key differs from the official app's, installing this fork over the official app (or vice versa) requires uninstalling first; export your data via *Settings → Backup and Restore → Export Database* beforehand and re-import it afterwards if you want to keep your history, subscriptions and playlists.

> [!Note]
> If you import a database exported from a different build variant, it may break things. Such actions are unsupported — only do so when you're absolutely certain you know what you're doing.

## Contribution

This is a personal fork: issues and pull requests here are handled on a best-effort basis and may be closed without explanation, especially if they only make sense upstream. For contributing to NewPipe itself, please go to the [upstream repository](https://github.com/TeamNewPipe/NewPipe) and follow its [contribution guidelines](https://github.com/TeamNewPipe/NewPipe/blob/dev/.github/CONTRIBUTING.md).

## Support the original project

No donations go to this fork's maintainer. If you like NewPipe, support the people who actually develop it: donations to the upstream project are collected at [newpipe.net/donate](https://newpipe.net/donate) (TeamNewPipe on Liberapay).

## Privacy Policy

This fork inherits upstream NewPipe's privacy posture: the app does not collect your data without your consent; see upstream's [privacy policy](https://newpipe.net/legal/privacy/) for details.

One fork-specific difference: when SponsorBlock is enabled (it is off by default), NewPipe sends a hash prefix of each watched YouTube video's ID to the configured SponsorBlock server (default `https://sponsor.ajay.app`) to fetch skip segments for it. See SponsorBlock's privacy policy: https://wiki.sponsor.ajay.app/w/Privacy_Policy

## License
[![GNU GPLv3 Image](https://www.gnu.org/graphics/gplv3-127x51.png)](https://www.gnu.org/licenses/gpl-3.0.en.html)  

NewPipe is Free Software: You can use, study, share, and improve it at will. Specifically you can redistribute and/or modify it under the terms of the [GNU General Public License](https://www.gnu.org/licenses/gpl.html) as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.

This fork is distributed under the same GPL-3.0-or-later terms. The GPL covers the code; it does not grant any rights to the "NewPipe" name or logo, which remain trademarks of NewPipe e.V. / the NewPipe project (see [trademark policy](https://newpipe-ev.de/policy/trademark/)).
