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

*Read this document in other languages: [Deutsch](/doc/README.de.md), [English](/doc/README.md),
[Español](/doc/README.es.md), [Français](/doc/README.fr.md), [हिन्दी](/doc/README.hi.md),
[Italiano](/doc/README.it.md), [한국어](/doc/README.ko.md), [Português Brasil](/doc/README.pt_BR.md),
[Português Portugal](/doc/README.pt_PT.md), [Polski](/doc/README.pl.md), [ਪੰਜਾਬੀ
](/doc/README.pa.md), [日本語](/doc/README.ja.md), [Română](/doc/README.ro.md),
[Soomaali](/doc/README.so.md), [Türkçe](/doc/README.tr.md), [正體中文](/doc/README.zh_TW.md),
[অসমীয়া](/doc/README.asm.md), [Српски](/doc/README.sr.md), [العربية](/doc/README.ar.md)*

> [!warning] <b>THIS APP IS IN BETA, SO YOU MAY ENCOUNTER BUGS. IF YOU DO, OPEN AN ISSUE IN OUR
> GITHUB REPOSITORY BY FILLING OUT THE ISSUE TEMPLATE.</b>
> 
> <b>СТАВАЊЕТО НА NEWPIPE, ИЛИ НА КОЈА БИЛО НЕГОВА ГРАНКА, НА GOOGLE PLAY STORE ГИ КРШИ НИВНИТЕ
> ОДРЕДБИ И УСЛОВИ.</b>
> 
> <b>„NewPipe“ Е РЕГИСТРИРАН ЗБОРОВЕН ЖИГ ШТО ПОДЛЕЖИ НА [НЕГОВАТА ПОЛИТИКА ЗА ЗАШТИТНИ
> ЗНАЦИ](https://newpipe-ev.de/policy/trademark/). АПЛИКАЦИИТЕ ШТО ГО ПОВРЕДУВААТ НЕМА ДА БИДАТ
> ТОЛЕРИРАНИ.</b>

## Слики од екранот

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

### Поддржани услуги

NewPipe моментално ги поддржува овие услуги:

<!-- We link to the service websites separately to avoid people accidentally opening a website they didn't want to. -->
* YouTube ([веб-страница](https://www.youtube.com/)) и YouTube Music
  ([веб-страница](https://music.youtube.com/)) ([вики](https://en.wikipedia.org/wiki/YouTube))
* PeerTube ([веб-страница](https://joinpeertube.org/)) и сите негови инстанци (отворете ја
  веб-страницата за да дознаете што значи тоа!) ([вики](https://en.wikipedia.org/wiki/PeerTube))
* Bandcamp ([веб-страница](https://bandcamp.com/)) ([вики](https://en.wikipedia.org/wiki/Bandcamp))
* SoundCloud ([веб-страница](https://soundcloud.com/))
  ([вики](https://en.wikipedia.org/wiki/SoundCloud))
* media.ccc.de ([веб-страница](https://media.ccc.de/))
  ([вики](https://en.wikipedia.org/wiki/Chaos_Computer_Club))

Како што гледате, NewPipe поддржува повеќе видео и аудио услуги. Иако почна со YouTube, со текот на
годините други луѓе додадоа уште услуги, па NewPipe станува сè поразновиден!

Делумно поради околностите, а делумно поради неговата популарност, YouTube е најдобро поддржан од
овие услуги. Ако користите или ги познавате другите услуги, помогнете ни да ја подобриме нивната
поддршка! Бараме одржувачи за SoundCloud и PeerTube.

Ако планирате да додадете нова услуга, прво јавете ни се! Нашата
[документација](https://teamnewpipe.github.io/documentation/) дава повеќе информации за тоа како
може да се додаде нова услуга во апликацијата и во [NewPipe
Extractor](https://github.com/TeamNewPipe/NewPipeExtractor).

## Опис

NewPipe работи така што ги презема потребните податоци од официјалниот API (на пр. PeerTube) на
услугата што ја користите. Ако официјалниот API е ограничен за нашите потреби (на пр. YouTube) или е
сопственички, апликацијата наместо тоа ја анализира веб-страницата или користи внатрешен API. Тоа
значи дека не ви треба сметка на ниедна услуга за да го користите NewPipe.

Исто така, бидејќи се слободен софтвер со отворен код, ниту апликацијата ниту Extractor не користат
сопственички библиотеки или рамки, како Google Play Services. Тоа значи дека NewPipe можете да го
користите на уреди или прилагодени ROM-ови на кои не се инсталирани апликации од Google.

### Можности

* Гледајте видеа во резолуција до 4K
* Слушајте аудио во позадина, со вчитување само на аудио стримот за да заштедите податоци
* Режим на прозорче (лебдечки плеер, т.е. слика во слика)
* Гледајте преноси во живо
* Прикажете/скријте титлови
* Пребарувајте видеа и аудио (на YouTube можете да го одредите и јазикот на содржината)
* Додавајте видеа во редослед (и по желба зачувајте ги како локални плејлисти)
* Прикажете/скријте општи информации за видеата (како опис и ознаки)
* Прикажете/скријте следни/сродни видеа
* Прикажете/скријте коментари
* Пребарувајте видеа, аудио, канали, плејлисти и албуми
* Прелистувајте видеа и аудио во рамките на канал
* Претплатете се на канали (да, без најавување на која било сметка!)
* Добивајте известувања за нови видеа од каналите на кои сте претплатени
* Создавајте и уредувајте групи канали (за полесно прелистување и управување)
* Прелистувајте ленти со видеа создадени од вашите групи канали
* Прегледувајте и пребарувајте ја историјата на гледање
* Пребарувајте и гледајте плејлисти (ова се далечински плејлисти, што значи дека се преземаат од
  услугата што ја прелистувате)
* Создавајте и уредувајте локални плејлисти (тие се создаваат и зачувуваат во апликацијата и немаат
  никаква врска со ниедна услуга)
* Преземајте видеа/аудио/титлови
* Отворете во Kodi
* Гледајте/блокирајте материјали со возрасно ограничување

<!-- Hidden span to keep old links compatible. You should remove this span if you're translating the README into another language.-->
<span id="updates"></span>

## Инсталација и ажурирања
NewPipe можете да го инсталирате на еден од следниве начини:
 1. Додајте го нашето складиште во F-Droid и инсталирајте го оттаму. Упатствата се тука:
    https://newpipe.net/FAQ/tutorials/install-add-fdroid-repo/
 2. Преземете го APK од [GitHub Releases](https://github.com/TeamNewPipe/NewPipe/releases),
    [споредете го клучот за потпишување](#apk-info) и инсталирајте го.
 3. Ажурирајте преку F-Droid. Ова е најбавниот начин за добивање ажурирања, бидејќи F-Droid мора да
    ги препознае промените, сам да го изгради APK, да го потпише и потоа да им го испрати
    ажурирањето на корисниците.
 4. Сами изградете debug APK. Ова е најбрзиот начин да добиете нови можности на уредот, но е многу
    посложен, па препорачуваме да користите некој од другите начини.
 5. Ако ве интересира одредена можност или поправка од Pull Request во ова складиште, можете да го
    преземете и неговиот APK од самиот PR. Прочитајте го описот на PR за упатства. Најдоброто кај
    APK за одреден PR е што се инсталираат покрај официјалната апликација, па не мора да се грижите
    дека ќе ги изгубите податоците или дека ќе расипете нешто.

За повеќето корисници го препорачуваме начинот 1. APK инсталирани со начинот 1 или 2 се меѓусебно
компатибилни (што значи дека ако сте го инсталирале NewPipe со начинот 1 или 2, можете да го
ажурирате и со другиот), но не и со оние инсталирани со начинот 3. Тоа е затоа што за 1 и 2 се
користи истиот клуч за потпишување (нашиот), а за 3 друг клуч (на F-Droid). Кај debug APK изграден
со начинот 4 воопшто нема клуч. Клучевите за потпишување помагаат корисникот да не биде измамен да
инсталира злонамерно ажурирање на апликацијата. Со начинот 5 секој APK е потпишан со различен
случаен клуч од GitHub Actions, па не можете ни да го ажурирате. Ќе треба да правите резервна копија
и да ги враќате податоците на апликацијата секој пат кога сакате да користите нов APK.

Во меѓувреме, ако поради некоја причина сакате да го промените изворот (на пр. основната
функционалност на NewPipe не работи, а F-Droid сè уште го нема најновото ажурирање), препорачуваме
да ја следите оваа постапка:
1. Направете резервна копија од податоците преку Поставки > Резервна копија и враќање > Извези база
   на податоци за да ги зачувате историјата, претплатите и плејлистите
2. Деинсталирајте го NewPipe
3. Преземете го APK од новиот извор и инсталирајте го
4. Увезете ги податоците од чекорот 1 преку Поставки > Резервна копија и враќање > Увези база на
   податоци

> [!Note] Кога увезувате база на податоци во официјалната апликација, секогаш проверете дали е онаа
> што сте ја извезле _од_ официјалната апликација. Ако увезете база на податоци извезена од друг
> APK, а не од официјалната апликација, може нешто да се расипе. Таквото дејство не е поддржано и
> треба да го правите само ако сте сосема сигурни дека знаете што правите.

### Информации за APK

Ова е SHA отпечатокот на клучот за потпишување на NewPipe, за проверка на преземените APK што ги
потпишуваме ние. Отпечатокот е достапен и на [веб-страницата на
NewPipe](https://newpipe.net#download). Ова е важно за начинот 2.
```
CB:84:06:9B:D6:81:16:BA:FA:E5:EE:4E:E5:B0:8A:56:7A:A6:D8:98:40:4E:7C:B1:2F:9E:75:6D:F5:CF:5C:AB
```

## Придонес
Без разлика дали имате идеи, преводи, промени во дизајнот, чистење на кодот или дури и големи
промени во кодот, помошта е секогаш добредојдена. Апликацијата станува сè подобра со секој придонес,
без разлика колку е голем или мал! Ако сакате да се вклучите, погледнете ги нашите [белешки за
придонесување](/.github/CONTRIBUTING.md).

<a href="https://hosted.weblate.org/engage/newpipe/">
<img src="https://hosted.weblate.org/widgets/newpipe/-/287x66-grey.png" alt="Translation status" />
</a>

## Донирајте
Ако ви се допаѓа NewPipe, добредојдени сте да донирате. Претпочитаме Liberapay, бидејќи е и со
отворен код и непрофитен. За повеќе информации за донирање на NewPipe, посетете ја нашата
[веб-страница](https://newpipe.net/donate).

<table>
  <tr>
    <td><a href="https://liberapay.com/TeamNewPipe/"><img src="https://upload.wikimedia.org/wikipedia/commons/2/27/Liberapay_logo_v2_white-on-yellow.svg" alt="Liberapay" width="80px" ></a></td>
    <td><a href="https://liberapay.com/TeamNewPipe/"><img src="/assets/liberapay_qr_code.png" alt="Visit NewPipe at liberapay.com" width="100px"></a></td>
    <td><a href="https://liberapay.com/TeamNewPipe/donate"><img src="/assets/liberapay_donate_button.svg" alt="Donate via Liberapay" height="35px"></a></td>
  </tr>
</table>

## Политика за приватност

Проектот NewPipe има за цел да овозможи приватно, анонимно користење на веб-базираните медиумски
услуги. Затоа апликацијата не собира никакви податоци без ваша согласност. Политиката за приватност
на NewPipe детално објаснува кои податоци се испраќаат и чуваат кога испраќате извештај за паѓање
или оставате коментар на нашиот блог. Документот можете да го најдете
[тука](https://newpipe.net/legal/privacy/).

## Лиценца
[![Слика GNU
GPLv3](https://www.gnu.org/graphics/gplv3-127x51.png)](https://www.gnu.org/licenses/gpl-3.0.en.html)

NewPipe е слободен софтвер: можете по своја волја да го користите, проучувате, споделувате и
подобрувате. Поточно, можете да го редистрибуирате и/или менувате според условите на [GNU General
Public License](https://www.gnu.org/licenses/gpl.html), објавена од Free Software Foundation,
верзија 3 на лиценцата или (по ваш избор) која било подоцнежна верзија.
