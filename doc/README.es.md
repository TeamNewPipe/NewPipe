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

*Leer este documento en otros idiomas: [Deutsch](/doc/README.de.md), [English](/doc/README.md),
[Español](/doc/README.es.md), [Français](/doc/README.fr.md), [हिन्दी](/doc/README.hi.md),
[Italiano](/doc/README.it.md), [한국어](/doc/README.ko.md), [Português Brasil](/doc/README.pt_BR.md),
[Português Portugal](/doc/README.pt_PT.md), [Polski](/doc/README.pl.md), [ਪੰਜਾਬੀ
](/doc/README.pa.md), [日本語](/doc/README.ja.md), [Română](/doc/README.ro.md),
[Soomaali](/doc/README.so.md), [Türkçe](/doc/README.tr.md), [正體中文](/doc/README.zh_TW.md),
[অসমীয়া](/doc/README.asm.md), [Српски](/doc/README.sr.md), [العربية](/doc/README.ar.md)*

> [!warning] <b>ESTA APLICACIÓN SE ENCUENTRA EN FASE BETA, POR LO QUE PUEDES ENCONTRAR ERRORES. SI
> ES ASÍ, ABRE UNA INCIDENCIA EN NUESTRO REPOSITORIO DE GITHUB RELLENANDO LA PLANTILLA DE
> INCIDENCIAS.</b>
> 
> <b>COLOCAR NEWPIPE O CUALQUIER FORK DE NEWPIPE EN LA GOOGLE PLAY STORE VIOLARÁ SUS TÉRMINOS Y
> CONDICIONES.</b>
> 
> <b>«NewPipe» ES UNA MARCA DENOMINATIVA REGISTRADA SUJETA A [SU POLÍTICA DE
> MARCAS](https://newpipe-ev.de/policy/trademark/). NO SE TOLERARÁN LOS USOS INFRACTORES.</b>

## Capturas de Pantalla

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

### Servicios soportados

Actualmente, NewPipe soporta estos servicios:

<!-- We link to the service websites separately to avoid people accidentally opening a website they didn't want to. -->
* YouTube ([website](https://www.youtube.com/)) y YouTube Music
  ([website](https://music.youtube.com/)) ([wiki](https://en.wikipedia.org/wiki/YouTube))
* PeerTube ([website](https://joinpeertube.org/)) y todas sus instancias (¡Entra al sitio web para
  saber qué significa eso!) ([wiki](https://en.wikipedia.org/wiki/PeerTube))
* Bandcamp ([website](https://bandcamp.com/)) ([wiki](https://en.wikipedia.org/wiki/Bandcamp))
* SoundCloud ([website](https://soundcloud.com/)) ([wiki](https://en.wikipedia.org/wiki/SoundCloud))
* media.ccc.de ([website](https://media.ccc.de/))
  ([wiki](https://en.wikipedia.org/wiki/Chaos_Computer_Club))

Como puedes ver, NewPipe es compatible con múltiples servicios de vídeo y audio. Aunque empezó con
YouTube, otros usuarios han ido añadiendo más servicios a lo largo de los años, ¡lo que ha hecho que
NewPipe sea cada vez más versátil!

En parte por las circunstancias y en parte por su popularidad, YouTube es el servicio más compatible
de entre todos estos. Si utilizas o conoces alguno de estos otros servicios, ¡Ayúdanos a mejorar la
compatibilidad con ellos! Buscamos mantenedores para SoundCloud y PeerTube.

Si tienes pensado añadir un nuevo servicio, ¡ponte primero en contacto con nosotros! En nuestra
[documentación](https://teamnewpipe.github.io/documentation/) encontrarás más información sobre cómo
añadir un nuevo servicio a la aplicación y al [NewPipe
Extractor](https://github.com/TeamNewPipe/NewPipeExtractor).

## Descripción

NewPipe funciona obteniendo los datos necesarios de la API oficial (por ejemplo, PeerTube) del
servicio que estés utilizando. Si la API oficial tiene restricciones (por ejemplo, YouTube) para
nuestros fines, o es de código cerrado, la aplicación analiza el sitio web o utiliza una API interna
en su lugar. Esto significa que no necesitas tener una cuenta en ningún servicio para utilizar
NewPipe.

Además, al tratarse de software libre y de código abierto, ni la aplicación ni el Extractor utilizan
bibliotecas o marcos de trabajo propietarios, como Google Play Services. Esto significa que puedes
utilizar NewPipe en dispositivos o ROM personalizadas que no tengan instaladas las aplicaciones de
Google.

### Características

* Disfruta de vídeos con resoluciones de hasta 4K
* Escucha el audio en segundo plano, cargando solo la reproducción de audio para ahorrar datos
* Modo emergente (reproductor flotante, también conocido como «imagen en imagen»)
* Ver retransmisiones en vivo
* Mostrar/ocultar subtítulos/subtítulos para personas sordas
* Buscar vídeos y archivos de audio (en YouTube también puedes especificar el idioma del contenido)
* Añadir vídeos a la cola (y, si se desea, guardarlos como listas de reproducción locales)
* Mostrar u ocultar información general sobre los vídeos (como la descripción y las etiquetas)
* Mostrar/ocultar vídeos siguientes/relacionados
* Mostrar/ocultar comentarios
* Buscar vídeos, archivos de audio, canales, listas de reproducción y álbumes
* Explora los vídeos y archivos de audio de un canal
* Suscríbete a canales (¡sí, sin tener que iniciar sesión en ninguna cuenta!)
* Recibe notificaciones sobre los nuevos vídeos de los canales a los que estás suscrito
* Crear y editar grupos de canales (para facilitar la navegación y la gestión)
* Explora los flujos de vídeo generados a partir de tus grupos de canales
* Ver y buscar en tu historial de visualizaciones
* Buscar y ver listas de reproducción (se trata de listas de reproducción remotas, lo que significa
  que se obtienen del servicio en el que estás navegando)
* Crear y editar listas de reproducción locales (estas se crean y se guardan dentro de la
  aplicación, y no tienen nada que ver con ningún servicio)
* Descargar vídeos, archivos de audio y subtítulos (subtítulos para personas sordas)
* Abrir en Kodi
* Ver/bloquear contenidos con restricción de edad

<!-- Hidden span to keep old links compatible. You should remove this span if you're translating the README into another language.-->
<span id="updates"></span>

## Instalación y actualizaciones
Puedes instalar NewPipe mediante uno de los siguientes métodos:
 1. Añade nuestro repositorio personalizado a F-Droid e instálalo desde allí. Las instrucciones
    están aquí: https://newpipe.net/FAQ/tutorials/install-add-fdroid-repo/
 2. Descarga el APK desde [GitHub Releases](https://github.com/TeamNewPipe/NewPipe/releases),
    [comprueba la clave de firma](#apk-info) e instálalo.
 3. Actualización a través de F-Droid. Este es el método más lento para obtener actualizaciones, ya
    que F-Droid debe detectar los cambios, compilar el APK por sí mismo, firmarlo y, a continuación,
    enviar la actualización a los usuarios.
 4. Crea tú mismo un APK de depuración. Esta es la forma más rápida de disfrutar de las nuevas
    funciones en tu dispositivo, pero resulta mucho más complicada, por lo que te recomendamos que
    utilices alguno de los otros métodos.
 5. Si te interesa una función concreta o una corrección de errores incluida en una solicitud de
    incorporación de cambios (Pull Request) de este repositorio, también puedes descargar su APK
    directamente desde la propia solicitud. Lee la descripción de la solicitud para ver las
    instrucciones. Lo mejor de los APK específicos de cada solicitud es que se instalan junto a la
    aplicación oficial, por lo que no tienes que preocuparte por perder tus datos ni por estropear
    nada.

Recomendamos el método 1 para la mayoría de los usuarios. Los APK instalados mediante el método 1 o
el 2 son compatibles entre sí (lo que significa que, si has instalado NewPipe mediante el método 1 o
el 2, también puedes actualizar NewPipe utilizando el otro), pero no con los instalados mediante el
método 3. Esto se debe a que para los métodos 1 y 2 se utiliza la misma clave de firma (la nuestra),
mientras que para el método 3 se utiliza una clave de firma diferente (la de F-Droid). La
compilación de un APK de depuración mediante el método 4 excluye por completo el uso de una clave.
Las claves de firma ayudan a garantizar que no se engañe al usuario para que instale una
actualización maliciosa de una aplicación. Al utilizar el método 5, cada APK se firma con una clave
aleatoria diferente proporcionada por GitHub Actions, por lo que ni siquiera es posible
actualizarlo. Tendrás que hacer una copia de seguridad y restaurar los datos de la aplicación cada
vez que desees utilizar un nuevo APK.

Mientras tanto, si por cualquier motivo quieres cambiar de fuente (por ejemplo, si la funcionalidad
principal de NewPipe deja de funcionar y F-Droid aún no dispone de la última actualización), te
recomendamos que sigas este procedimiento:
1. Haz una copia de seguridad de tus datos a través de Ajustes > Copia de seguridad y restauración >
   Exportar base de datos para conservar tu historial, tus suscripciones y tus listas de
   reproducción
2. Desinstalar NewPipe
3. Descarga el APK de la nueva fuente e instálalo
4. Importa los datos del paso 1 a través de Configuración > Copia de seguridad y restauración >
   Importar base de datos

> [!Note] Cuando importes una base de datos a la aplicación oficial, asegúrate siempre de que sea la
> que has exportado _desde_ la aplicación oficial. Si importas una base de datos exportada desde un
> APK que no sea la aplicación oficial, podrías provocar errores. Esta acción no está soportada, y
> solo debes realizarla si estás absolutamente seguro de lo que estás haciendo.

### Información de APK

Esta es la huella SHA de la clave de firma de NewPipe, que sirve para verificar los archivos APK
descargados que han sido firmados por nosotros. La huella también está disponible en [la página web
de NewPipe](https://newpipe.net#download). Esto es relevante para el método 2.
```
CB:84:06:9B:D6:81:16:BA:FA:E5:EE:4E:E5:B0:8A:56:7A:A6:D8:98:40:4E:7C:B1:2F:9E:75:6D:F5:CF:5C:AB
```

## Contribución
Tanto si tienes ideas, traducciones, cambios de diseño, limpieza de código o incluso modificaciones
importantes en el código, tu ayuda siempre es bienvenida. ¡La aplicación mejora cada vez más con
cada aportación, sea grande o pequeña! Si quieres participar, consulta nuestras [notas para
colaboradores](/.github/CONTRIBUTING.md).

<a href="https://hosted.weblate.org/engage/newpipe/">
<img src="https://hosted.weblate.org/widgets/newpipe/-/287x66-grey.png" alt="Translation status" />
</a>

## Donar
Si te gusta NewPipe, puedes enviarnos una donación. Preferimos Liberapay, ya que es de código
abierto y sin ánimo de lucro. Para obtener más información sobre cómo hacer donaciones a NewPipe,
visita nuestra [página web](https://newpipe.net/donate).

<table>
  <tr>
    <td><a href="https://liberapay.com/TeamNewPipe/"><img src="https://upload.wikimedia.org/wikipedia/commons/2/27/Liberapay_logo_v2_white-on-yellow.svg" alt="Liberapay" width="80px" ></a></td>
    <td><a href="https://liberapay.com/TeamNewPipe/"><img src="/assets/liberapay_qr_code.png" alt="Visit NewPipe at liberapay.com" width="100px"></a></td>
    <td><a href="https://liberapay.com/TeamNewPipe/donate"><img src="/assets/liberapay_donate_button.svg" alt="Donate via Liberapay" height="35px"></a></td>
  </tr>
</table>

## Política de privacidad

El proyecto NewPipe tiene como objetivo ofrecer una experiencia privada y anónima a la hora de
utilizar servicios multimedia en línea. Por ello, la aplicación no recopila ningún dato sin tu
consentimiento. La política de privacidad de NewPipe explica detalladamente qué datos se envían y
almacenan cuando envías un informe de error o dejas un comentario en nuestro blog. Puedes consultar
el documento [aquí](https://newpipe.net/legal/privacy/).

## Licencia
[![GNU GPLv3
Image](https://www.gnu.org/graphics/gplv3-127x51.png)](https://www.gnu.org/licenses/gpl-3.0.en.html)

NewPipe es software libre: puedes utilizarlo, estudiarlo, compartirlo y mejorarlo como desees. En
concreto, puedes redistribuirlo y/o modificarlo según los términos de la [Licencia Pública General
de GNU](https://www.gnu.org/licenses/gpl.html), tal y como la ha publicado la Free Software
Foundation, ya sea la versión 3 de la licencia o (a tu elección) cualquier versión posterior.
