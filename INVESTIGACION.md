# Investigación y límites de verificación

Fecha: 2026-11-01.

## Estado inicial

Se revisaron los seis archivos del commit dff43440c272306732f4e98a73b267f5f64d7510. No había código Kotlin, módulo, manifiesto Android, wrapper ni workflow. El README describía archivos ausentes. Se conservaron y completaron la configuración Gradle, el verificador y el ensamblador de publicación.

La dependencia antigua com.lagradost:cloudstream3:pre-release se sustituyó por la biblioteca utilizada actualmente por el repositorio oficial. La configuración sigue recloudstream/extensions (consultado en esta fecha).

## Observaciones HTTP (sin reproducir vídeos)

La página de ejemplo devolvió HTTP 200:
https://pelispedia.is/capitulo/un-trabajo-maldito-temporada-1-capitulo-1/

Contiene #options-0, #options-1 y #options-2. La primera opción tiene src y data-src; las siguientes solo data-src. Las etiquetas enlazadas por fragmento son Latino, Castellano y VOSE.

El primer iframe carga una URL local con trembed, trid y trtype. Esa URL devolvió HTTP 200 y un iframe .Video hacia fastream.to. No se incluye aquí el identificador del vídeo ni un enlace multimedia.

La página /serie/un-trabajo-maldito/ devolvió HTTP 200 y ocho episodios de una temporada. El JavaScript público torofilm-public.js define una petición POST a /wp-admin/admin-ajax.php con action=action_select_season, season y post. Se reproduce ese contrato, sin usar el nonce de otras operaciones ni ninguna credencial.

El código actual de CloudStream registra Fastream y reconoce fastream.to. Su extractor busca scripts empaquetados y delega en JwPlayerHelper. La presencia de un iframe NO demuestra que el extractor reciba una fuente reproducible.

## Interpretación del error

Buscar solo iframe[src] omite opciones diferidas. Delegar una URL trembed directamente al registro de extractores tampoco identifica Fastream: es necesario abrir primero la página intermedia pública. La corrección aborda ambos problemas y conserva la relación opción/idioma. Son causas compatibles con el síntoma, no una demostración de la causa de una extensión ajena: no se identificó el repositorio ni la versión exacta de la extensión instalada por el usuario.

No se visitó el vídeo de Fastream ni se validó su reproducción por carecer de una fuente de prueba autorizada. No se modificó el extractor Fastream ni se añadieron mecanismos para eludir protecciones.

## Pendiente en Android

- Instalación y carga en una versión concreta de CloudStream.
- Navegación, búsqueda, paginación y categorías dentro de la app.
- Serie con múltiples temporadas y fallos del endpoint de temporadas.
- Extracción y reproducción con una fuente autorizada, audio real, subtítulos y casting.
- Selección de servidores, orden final de idioma y comportamiento ante desconexión.

El entorno inicial no incluía JDK ni SDK. Se descargaron herramientas de compilación al espacio local; no hay dispositivo Android ni emulador disponibles. Una compilación correcta no sustituye estas pruebas. Esta versión no debe presentarse como estable ni como solución comprobada de reproducción.

## Referencias primarias

- https://recloudstream.github.io/csdocs/devs/create-your-own-json-repository/
- https://github.com/recloudstream/extensions
- https://github.com/recloudstream/cloudstream/tree/master/library
- https://github.com/recloudstream/cloudstream/blob/master/library/src/commonMain/kotlin/com/lagradost/cloudstream3/extractors/Fastream.kt

## Comprobaciones adicionales de HTML

El análisis local de las respuestas guardadas encontró 24 fichas en portada, ocho episodios y tres opciones en el ejemplo. Una petición adicional al catálogo de películas devolvió HTTP 403; no se intentó eludir esa respuesta. La disponibilidad de catálogo, categorías y búsqueda requiere verificación desde la app.


Los tres wrappers de idioma del ejemplo respondieron y apuntaban a fastream.to. Esto verifica su descubrimiento, sin abrir ni reproducir esos vídeos.

Para compilar con Kotlin 2.3 se actualizó AGP a 8.13.2 y Gradle a 8.13: la combinación de la plantilla (AGP 8.7.3) emitía errores de reescritura de metadatos durante D8 aunque Gradle terminara correctamente. Referencia: https://developer.android.com/build/releases/agp-8-13-0-release-notes
