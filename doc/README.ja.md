<p align="center"><a href="https://newpipe.net"><img src="/assets/new_pipe_icon_5.png" width="150" alt="NewPipe website"></a></p> 
<h2 align="center"><b>NewPipe</b></h2>
<h4 align="center">A libre lightweight streaming front-end for Android.</h4>

<p align="center"><a href="https://f-droid.org/packages/org.schabi.newpipe/"><img src="https://fdroid.gitlab.io/artwork/badge/get-it-on-en.svg" alt="Get it on F-Droid" width=206/></a></p>

<p align="center">
<a href="https://github.com/TeamNewPipe/NewPipe/releases"><img src="https://img.shields.io/github/release/TeamNewPipe/NewPipe.svg"  alt="GitHub NewPipe releases"></a>
<a href="https://github.com/TeamNewPipe/NewPipe-nightly/releases"><img src="https://img.shields.io/github/release/TeamNewPipe/NewPipe-nightly.svg?labelColor=purple&label=dev%20nightly" alt="GitHub NewPipe nightly releases"></a>
<a href="https://www.gnu.org/licenses/gpl-3.0"><img src="https://img.shields.io/badge/License-GPL%20v3-blue.svg" alt="License: GPLv3"></a>
<a href="https://github.com/TeamNewPipe/NewPipe/actions"><img src="https://github.com/TeamNewPipe/NewPipe/actions/workflows/ci.yml/badge.svg?branch=dev&event=push" alt="Build Status"></a>
<a href="https://hosted.weblate.org/engage/newpipe/"><img src="https://hosted.weblate.org/widgets/newpipe/-/svg-badge.svg" alt="Translation Status"></a>
</p>

<p align="center">
<a href="https://web.libera.chat/#newpipe"><img src="https://img.shields.io/badge/IRC%20chat-%23newpipe-brightgreen.svg" alt="IRC channel: #newpipe"></a>
<a href="https://matrix.to/#/#newpipe:matrix.newpipe-ev.de"><img src="https://img.shields.io/badge/Matrix%20chat-%23newpipe-blue" alt="Matrix channel: #newpipe"></a>
</p>

<hr>
<p align="center"><a href="#screenshots">Screenshots</a> &bull; <a href="#supported-services">Supported Services</a> &bull; <a href="#description">Description</a> &bull; <a href="#features">Features</a> &bull; <a href="#installation-and-updates">Installation and updates</a> &bull; <a href="#contribution">Contribution</a> &bull; <a href="#donate">Donate</a> &bull; <a href="#license">License</a></p>
<p align="center"><a href="https://newpipe.net">Website</a> &bull; <a href="https://newpipe.net/blog/">Blog</a> &bull; <a href="https://newpipe.net/FAQ/">FAQ</a> &bull; <a href="https://newpipe.net/press/">Press</a></p>
<hr>

*このドキュメントを他の言語で読む: [Deutsch](/doc/README.de.md), [English](/doc/README.md),
[Español](/doc/README.es.md), [Français](/doc/README.fr.md), [हिन्दी](/doc/README.hi.md),
[Italiano](/doc/README.it.md), [한국어](/doc/README.ko.md), [Português Brasil](/doc/README.pt_BR.md),
[Português Portugal](/doc/README.pt_PT.md), [Polski](/doc/README.pl.md), [ਪੰਜਾਬੀ
](/doc/README.pa.md), [日本語](/doc/README.ja.md), [Română](/doc/README.ro.md),
[Soomaali](/doc/README.so.md), [Türkçe](/doc/README.tr.md), [正體中文](/doc/README.zh_TW.md),
[অসমীয়া](/doc/README.asm.md), [Српски](/doc/README.sr.md), [العربية](/doc/README.ar.md)*

> [!warning]
> <b>このアプリはベータ版のため、不具合が発生する可能性があります。不具合が発生した場合は、Issueテンプレートに必要事項を記入し、GitHubリポジトリにIssueを作成してください。</b>
> 
> <b>NewPipe またはそのフォークを Google Play ストアに公開することは、Google Play の利用規約に違反します。</b>
> 
> <b>「NewPipe」は、[商標ポリシー](https://newpipe-ev.de/policy/trademark/)の対象となる登録商標です。商標権を侵害するアプリケーションは容認されません。</b>

## スクリーンショット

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

### 対応サービス

現在、NewPipeは以下のサービスに対応しています:

<!-- We link to the service websites separately to avoid people accidentally opening a website they didn't want to. -->
* YouTube ([ウェブサイト](https://www.youtube.com/)) と YouTube Music
  ([ウェブサイト](https://music.youtube.com/)) ([Wiki](https://en.wikipedia.org/wiki/YouTube))
* PeerTube ([ウェブサイト](https://joinpeertube.org/))
  とそのすべてのインスタンス（意味についてはウェブサイトをご覧ください！）([Wiki](https://en.wikipedia.org/wiki/PeerTube))
* Bandcamp ([ウェブサイト](https://bandcamp.com/)) ([Wiki](https://en.wikipedia.org/wiki/Bandcamp))
* SoundCloud ([ウェブサイト](https://soundcloud.com/)) ([Wiki](https://en.wikipedia.org/wiki/SoundCloud))
* media.ccc.de ([ウェブサイト](https://media.ccc.de/))
  ([Wiki](https://en.wikipedia.org/wiki/Chaos_Computer_Club))

このように、NewPipeは複数の動画・音声サービスに対応しています。当初はYouTubeへの対応から始まりましたが、その後さまざまな人が長年にわたってサービスを追加し、NewPipeはますます多用途になっています！

事情による部分もありますが、その人気もあって、これらのサービスの中ではYouTubeへの対応が最も充実しています。ほかのサービスを利用している方や詳しい方は、対応の改善にぜひご協力ください！現在、SoundCloudとPeerTubeのメンテナーを募集しています。

新しいサービスを追加する場合は、まず私たちにご連絡ください！新しいサービスをアプリと[NewPipe
Extractor](https://github.com/TeamNewPipe/NewPipeExtractor)に追加する方法については、[ドキュメント](https://teamnewpipe.github.io/documentation/)をご覧ください。

## 説明

NewPipe は、利用するサービスの公式 API (例: PeerTube) から必要なデータを取得することで動作します。公式 API が NewPipe の用途に対して制限されている場合 (例:
YouTube) や、プロプライエタリな場合は、代わりにウェブサイトを解析するか、内部 API を使用します。つまり、NewPipe を使用するために、どのサービスのアカウントも必要ありません。

また、アプリとExtractorはいずれも自由でオープンソースのソフトウェアであるため、Google
Play開発者サービスなどのプロプライエタリなライブラリやフレームワークを一切使用していません。そのため、Googleアプリがインストールされていない端末やカスタムROMでもNewPipeを使用できます。

### 機能

* 最大4Kの解像度で動画を視聴
* 音声ストリームのみを読み込んでデータ通信量を節約しながら、バックグラウンドで音声を再生
* ポップアップモード (フローティングプレーヤー、別名ピクチャーインピクチャー)
* ライブ配信の視聴
* 字幕/クローズドキャプションの表示・非表示
* 動画や音声の検索 (YouTubeではコンテンツの言語も指定可能)
* 動画を再生キューに追加 (必要に応じてローカルプレイリストとして保存)
* 動画の基本情報 (説明やタグなど) の表示・非表示
* 次の動画や関連動画の表示・非表示
* コメントの表示・非表示
* 動画、音声、チャンネル、プレイリスト、アルバムの検索
* チャンネル内の動画や音声の閲覧
* チャンネルの登録 (アカウントへのログインは不要！)
* 登録チャンネルの新着動画の通知を受け取る
* チャンネルグループの作成・編集 (閲覧や管理を容易にするため)
* チャンネルグループから生成された動画フィードの閲覧
* 視聴履歴の表示・検索
* プレイリストの検索・視聴 (リモートプレイリスト、つまり閲覧中のサービスから取得したプレイリスト)
* ローカルプレイリストの作成・編集 (アプリ内で作成・保存され、どのサービスにも依存しないプレイリスト)
* 動画/音声/字幕 (クローズドキャプション) のダウンロード
* Kodiで開く
* 年齢制限のあるコンテンツの視聴/ブロック

<!-- Hidden span to keep old links compatible. You should remove this span if you're translating the README into another language.-->
<span id="updates"></span>

## インストールと更新
以下の方法のいずれかに従うことによって NewPipe をインストールできます。
 1. カスタムリポジトリを F-Droid に追加し、そこからインストールする。手順はこちら:
    https://newpipe.net/FAQ/tutorials/install-add-fdroid-repo/
 2. [GitHub の Releases](https://github.com/TeamNewPipe/NewPipe/releases)から APK
    をダウンロードし、[署名鍵を照合](#apk-info)してインストールする。
 3. F-Droid から更新する。これは更新を手にする上で最も遅い方法です。F-Droid が変更を検知して、APK をビルドし、署名、そしてユーザーに更新を届ける必要があるためです。
 4. 自分でデバッグ APK をビルドする。これは新しい機能を使用する上で最も早い方法ですが、他と比べてとても複雑なので、他の方法の使用を推奨します。
 5. このリポジトリのプルリクエストで提供されている特定の機能やバグ修正に関心がある場合は、そのPR内からAPKをダウンロードすることもできます。手順についてはPRの説明をお読みください。PR専用APKの優れた点は、公式アプリと並行してインストールされるため、データを失ったり、何かを壊したりする心配がないことです。

ほとんどのユーザーには方法1を推奨します。方法1または2でインストールした APK には互換性があります (つまり、方法1または2で NewPipe をインストールした場合、もう一方の方法でも
NewPipe を更新できます) が、方法3でインストールした APK とは互換性がありません。これは、方法1と2では同じ署名鍵 (私たちの署名鍵) が使用され、方法3では異なる署名鍵
(F-Droid の署名鍵) が使用されるためです。方法4でデバッグ APK
をビルドする場合は、署名鍵を使用しません。署名鍵は、ユーザーが騙されて悪意のあるアプリの更新をインストールすることを防ぐために役立ちます。方法5では、各 APK が GitHub Actions
によって提供される異なるランダムな鍵で署名されるため、更新することもできません。新しい APK を使用するたびに、アプリデータのバックアップと復元が必要になります。

もし、何かしらの理由によりソースを切り替えたい場合 (例: NewPipe のコア機能が壊れてしまったが F-Droid はまだ更新をしていない) は、この手順を推奨します。
1. 設定 > バックアップと復元 > データベースをエクスポートからデータをバックアップし、履歴、登録チャンネル、プレイリストを保存します
2. NewPipeをアンインストール
3. 新しい配布元からAPKをダウンロードしてインストールします
4. 手順1のデータを、設定 > バックアップと復元 > データベースをインポートからインポートします

> [!Note] 公式アプリにデータベースをインポートする場合は、必ず公式アプリ _から_
> エクスポートしたデータベースを使用してください。公式アプリ以外のAPKからエクスポートしたデータベースをインポートすると、問題が発生する可能性があります。この操作はサポート対象外です。何をしているのかを十分に理解していると確信できる場合にのみ行ってください。

### APK情報

これは、NewPipeが署名したダウンロード済みAPKを検証するための、NewPipeの署名鍵のSHAフィンガープリントです。このフィンガープリントは[NewPipeのウェブサイト](https://newpipe.net#download)でも確認できます。これは方法2に関係します。
```
CB:84:06:9B:D6:81:16:BA:FA:E5:EE:4E:E5:B0:8A:56:7A:A6:D8:98:40:4E:7C:B1:2F:9E:75:6D:F5:CF:5C:AB
```

## 貢献
アイデア、翻訳、デザインの変更、コードの整理、さらには大規模なコード変更まで、どのような協力もいつでも歓迎します。貢献の大小にかかわらず、参加するたびにアプリはより良くなっていきます！参加したい方は、[貢献に関する注意事項](/.github/CONTRIBUTING.md)をご確認ください。

<a href="https://hosted.weblate.org/engage/newpipe/">
<img src="https://hosted.weblate.org/widgets/newpipe/-/287x66-grey.png" alt="Translation status" />
</a>

## 寄付
NewPipe を気に入っていただけたら、ぜひ寄付をお願いします。オープンソースかつ非営利である Liberapay を推奨しています。NewPipe
への寄付について詳しくは、[ウェブサイト](https://newpipe.net/donate)をご覧ください。

<table>
  <tr>
    <td><a href="https://liberapay.com/TeamNewPipe/"><img src="https://upload.wikimedia.org/wikipedia/commons/2/27/Liberapay_logo_v2_white-on-yellow.svg" alt="Liberapay" width="80px" ></a></td>
    <td><a href="https://liberapay.com/TeamNewPipe/"><img src="/assets/liberapay_qr_code.png" alt="Visit NewPipe at liberapay.com" width="100px"></a></td>
    <td><a href="https://liberapay.com/TeamNewPipe/donate"><img src="/assets/liberapay_donate_button.svg" alt="Donate via Liberapay" height="35px"></a></td>
  </tr>
</table>

## プライバシーポリシー

NewPipe プロジェクトはメディアウェブサービスを使用する上でのプライベートで匿名の体験を提供することを目的としています。
そのため、アプリはあなたの同意なしで一切のデータを収集しません。NewPipe
のプライバシーポリシーはあなたがクラッシュレポートまたは、私たちのブログでコメントを送信した場合にどのようなデータが送信され、保存されるのかを詳細に説明しています。そのドキュメントは[こちら](https://newpipe.net/legal/privacy/)から見つけることができます。

## ライセンス
[![GNU GPLv3
のロゴ](https://www.gnu.org/graphics/gplv3-127x51.png)](https://www.gnu.org/licenses/gpl-3.0.en.html)

NewPipe は自由ソフトウェアです。自由に使用、学習、共有、改善できます。具体的には、フリーソフトウェア財団が公開した [GNU General Public
License](https://www.gnu.org/licenses/gpl.html) のバージョン3、または (任意で)
それ以降のバージョンの条項に従って、再配布および/または改変することができます。
