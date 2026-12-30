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

*Leggi questo documento in altre lingue: [Deutsch](/doc/README.de.md), [English](/doc/README.md),
[Español](/doc/README.es.md), [Français](/doc/README.fr.md), [हिन्दी](/doc/README.hi.md),
[Italiano](/doc/README.it.md), [한국어](/doc/README.ko.md), [Português Brasil](/doc/README.pt_BR.md),
[Português Portugal](/doc/README.pt_PT.md), [Polski](/doc/README.pl.md), [ਪੰਜਾਬੀ
](/doc/README.pa.md), [日本語](/doc/README.ja.md), [Română](/doc/README.ro.md),
[Soomaali](/doc/README.so.md), [Türkçe](/doc/README.tr.md), [正體中文](/doc/README.zh_TW.md),
[অসমীয়া](/doc/README.asm.md), [Српски](/doc/README.sr.md), [العربية](/doc/README.ar.md)*

> [!warning] <b>QUESTA APP È IN BETA, QUINDI POTRESTI INCONTRARE DEGLI ERRORI. SE SUCCEDE, APRI UNA
> SEGNALAZIONE (ISSUE) NEL NOSTRO REPOSITORY GITHUB COMPILANDO IL MODELLO PREVISTO.</b>
> 
> <b>PUBBLICARE NEWPIPE, O QUALSIASI SUO FORK, SUL GOOGLE PLAY STORE VIOLA I LORO TERMINI E
> CONDIZIONI.</b>
> 
> <b>"NewPipe" È UN MARCHIO DENOMINATIVO REGISTRATO SOGGETTO ALLA [SUA POLITICA SUI
> MARCHI](https://newpipe-ev.de/policy/trademark/). LE APPLICAZIONI CHE LA VIOLANO NON SARANNO
> TOLLERATE.</b>

## Screenshot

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

### Servizi supportati

NewPipe supporta, al momento, questi servizi:

<!-- We link to the service websites separately to avoid people accidentally opening a website they didn't want to. -->
* YouTube ([sito](https://www.youtube.com/)) e YouTube Music ([sito](https://music.youtube.com/))
  ([wiki](https://en.wikipedia.org/wiki/YouTube))
* PeerTube ([sito](https://joinpeertube.org/)) e tutte le sue istanze (apri il sito per capire cosa
  significa!) ([wiki](https://en.wikipedia.org/wiki/PeerTube))
* Bandcamp ([sito](https://bandcamp.com/)) ([wiki](https://en.wikipedia.org/wiki/Bandcamp))
* SoundCloud ([sito](https://soundcloud.com/)) ([wiki](https://en.wikipedia.org/wiki/SoundCloud))
* media.ccc.de ([sito](https://media.ccc.de/))
  ([wiki](https://en.wikipedia.org/wiki/Chaos_Computer_Club))

Come puoi vedere, NewPipe supporta molteplici servizi audio e video. Sebbene tutto sia iniziato con
YouTube, altre persone hanno aggiunto altri servizi nel corso degli anni, rendendo NewPipe sempre
più versatile!

In parte per le circostanze e in parte per la sua popolarità, YouTube è il servizio meglio
supportato tra questi. Se usi o hai familiarità con uno degli altri servizi, aiutaci a migliorarne
il supporto! Stiamo cercando manutentori per SoundCloud e PeerTube.

Se vuoi aggiungere un nuovo servizio, contattaci prima! La nostra
[documentazione](https://teamnewpipe.github.io/documentation/) (in inglese) fornisce più
informazioni su come aggiungere un nuovo servizio all'app e a [NewPipe
Extractor](https://github.com/TeamNewPipe/NewPipeExtractor).

## Descrizione

NewPipe funziona recuperando i dati necessari dall'API ufficiale (ad es. PeerTube) del servizio che
stai usando. Se l'API ufficiale è limitata (ad es. YouTube) per i nostri scopi, o è proprietaria,
l'app analizza invece il sito web o usa un'API interna. Questo significa che non hai bisogno di un
account su nessun servizio per usare NewPipe.

Inoltre, poiché sono software libero e open source, né l'app né l'Extractor usano librerie o
framework proprietari, come i Google Play Services. Questo significa che puoi usare NewPipe su
dispositivi o ROM personalizzate che non hanno le app Google installate.

### Funzioni

* Guarda i video a risoluzioni fino a 4K
* Ascolta l'audio in sottofondo, caricando solo il flusso audio per risparmiare dati
* Modalità popup (lettore fluttuante, noto anche come Picture-in-Picture)
* Guarda le dirette
* Mostra/nascondi i sottotitoli (closed caption)
* Cerca video e audio (su YouTube puoi anche specificare la lingua dei contenuti)
* Accoda i video (e salvali facoltativamente come playlist locali)
* Mostra/nascondi le informazioni generali sui video (come descrizione e tag)
* Mostra/nascondi i video successivi o correlati
* Mostra/nascondi i commenti
* Cerca video, audio, canali, playlist e album
* Esplora i video e gli audio all'interno di un canale
* Iscriviti ai canali (sì, senza accedere ad alcun account!)
* Ricevi notifiche sui nuovi video dei canali a cui sei iscritto
* Crea e modifica gruppi di canali (per una navigazione e una gestione più semplici)
* Esplora i feed di video generati dai tuoi gruppi di canali
* Visualizza e cerca nella cronologia delle visualizzazioni
* Cerca e guarda le playlist (sono playlist remote, cioè prese dal servizio che stai esplorando)
* Crea e modifica le playlist locali (vengono create e salvate nell'app e non hanno niente a che
  fare con alcun servizio)
* Scarica video/audio/sottotitoli (closed caption)
* Apri in Kodi
* Guarda o blocca i contenuti soggetti a limiti di età

<!-- Hidden span to keep old links compatible. You should remove this span if you're translating the README into another language.-->
<span id="updates"></span>

## Installazione e aggiornamenti
Puoi installare NewPipe usando uno dei seguenti metodi:
 1. Aggiungi il nostro repo personalizzato a F-Droid e installalo da lì. Le istruzioni sono qui:
    https://newpipe.net/FAQ/tutorials/install-add-fdroid-repo/
 2. Scarica l'APK da [GitHub Releases](https://github.com/TeamNewPipe/NewPipe/releases), [confronta
    la chiave di firma](#apk-info) e installalo.
 3. Aggiorna tramite F-Droid. È il metodo più lento per ricevere gli aggiornamenti, perché F-Droid
    deve riconoscere i cambiamenti, compilare l'APK da solo, firmarlo e poi distribuire
    l'aggiornamento agli utenti.
 4. Compila da solo un APK di debug. È il modo più veloce per ottenere le nuove funzioni sul tuo
    dispositivo, ma è molto più complicato, quindi consigliamo di usare uno degli altri metodi.
 5. Se ti interessa una funzione specifica o una correzione fornita in una Pull Request di questo
    repo, puoi anche scaricare il relativo APK dalla PR stessa. Leggi la descrizione della PR per le
    istruzioni. Il bello degli APK specifici delle PR è che si installano affiancati all'app
    ufficiale, quindi non devi preoccuparti di perdere i tuoi dati o di combinare pasticci.

Consigliamo il metodo 1 per la maggior parte degli utenti. Gli APK installati con il metodo 1 o 2
sono compatibili tra loro (quindi, se hai installato NewPipe con uno dei due metodi, puoi
aggiornarlo anche con l'altro), ma non con quelli installati con il metodo 3. Questo accade perché
per il 1° e il 2° metodo viene usata la stessa chiave di firma (la nostra), mentre per il 3° ne
viene usata un'altra (quella di F-Droid). Compilare un APK di debug con il metodo 4 esclude del
tutto la chiave. Le chiavi di firma aiutano a evitare che un utente venga ingannato e installi un
aggiornamento malevolo di un'app. Con il metodo 5 ogni APK è firmato con una diversa chiave casuale
fornita da GitHub Actions, quindi non puoi nemmeno aggiornarlo. Dovrai fare il backup e il
ripristino dei dati dell'app ogni volta che vorrai usare un nuovo APK.

Nel frattempo, se per qualche motivo vuoi cambiare fonte (ad es. se le funzioni essenziali di
NewPipe smettono di funzionare e F-Droid non ha ancora l'ultimo aggiornamento), consigliamo di
seguire questa procedura:
1. Fai il backup dei tuoi dati da Impostazioni > Backup e ripristino > Esporta database, così
   conservi la cronologia, le iscrizioni e le playlist
2. Disinstalla NewPipe
3. Scarica l'APK dalla nuova fonte e installalo
4. Importa i dati del passo 1 da Impostazioni > Backup e ripristino > Importa database

> [!Note] Quando importi un database nell'app ufficiale, assicurati sempre che sia stato esportato
> _dall'app ufficiale_. Se importi un database esportato da un APK diverso dall'app ufficiale,
> potrebbero verificarsi malfunzionamenti. Questa operazione non è supportata e dovresti farla solo
> se sei assolutamente certo di sapere cosa stai facendo.

### Info APK

Questa è l'impronta SHA della chiave di firma di NewPipe, utile per verificare che gli APK scaricati
siano firmati da noi. L'impronta è disponibile anche sul [sito di
NewPipe](https://newpipe.net#download). È rilevante per il metodo 2.
```
CB:84:06:9B:D6:81:16:BA:FA:E5:EE:4E:E5:B0:8A:56:7A:A6:D8:98:40:4E:7C:B1:2F:9E:75:6D:F5:CF:5C:AB
```

## Contribuire
Che tu abbia idee, traduzioni, modifiche al design, pulizia del codice o addirittura grossi
cambiamenti al codice, l'aiuto è sempre il benvenuto. L'app migliora sempre di più con ogni
contributo, non importa quanto grande o piccolo! Se vuoi partecipare, consulta le nostre [note sui
contributi](/.github/CONTRIBUTING.md).

<a href="https://hosted.weblate.org/engage/newpipe/">
<img src="https://hosted.weblate.org/widgets/newpipe/-/287x66-grey.png" alt="Translation status" />
</a>

## Donare
Se ti piace NewPipe, sei il benvenuto se vuoi fare una donazione. Preferiamo Liberapay, perché è sia
open source sia senza scopo di lucro. Per ulteriori informazioni su come donare a NewPipe, visita il
nostro [sito](https://newpipe.net/donate).

<table>
  <tr>
    <td><a href="https://liberapay.com/TeamNewPipe/"><img src="https://upload.wikimedia.org/wikipedia/commons/2/27/Liberapay_logo_v2_white-on-yellow.svg" alt="Liberapay" width="80px" ></a></td>
    <td><a href="https://liberapay.com/TeamNewPipe/"><img src="/assets/liberapay_qr_code.png" alt="Visit NewPipe at liberapay.com" width="100px"></a></td>
    <td><a href="https://liberapay.com/TeamNewPipe/donate"><img src="/assets/liberapay_donate_button.svg" alt="Donate via Liberapay" height="35px"></a></td>
  </tr>
</table>

## Informativa sulla privacy

Il progetto NewPipe mira a offrire un'esperienza privata e anonima per l'uso di servizi multimediali
basati sul web. Di conseguenza, l'app non raccoglie alcun dato senza il tuo consenso. L'informativa
sulla privacy di NewPipe spiega nel dettaglio quali dati vengono inviati e memorizzati quando invii
una segnalazione di crash o lasci un commento nel nostro blog. Puoi trovare il documento
[qui](https://newpipe.net/legal/privacy/).

## Licenza
[![Immagine GNU
GPLv3](https://www.gnu.org/graphics/gplv3-127x51.png)](https://www.gnu.org/licenses/gpl-3.0.en.html)

NewPipe è software libero: puoi usarlo, studiarlo, condividerlo e migliorarlo a tuo piacimento. In
particolare, puoi ridistribuirlo e/o modificarlo secondo i termini della [GNU General Public
License](https://www.gnu.org/licenses/gpl.html) come pubblicata dalla Free Software Foundation,
nella versione 3 della licenza o (a tua scelta) in qualsiasi versione successiva.
