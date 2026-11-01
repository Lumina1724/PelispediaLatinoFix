# Pelispedia Latino Fix

Extensión experimental de CloudStream para Android. No contiene vídeos, credenciales, anuncios propios ni analítica. Usa la API y los extractores de CloudStream.

## Instalación

Una compilación correcta publica este repositorio:

https://raw.githubusercontent.com/Lumina1724/PelispediaLatinoFix/builds/repo.json

En CloudStream: Ajustes → Extensiones → Añadir repositorio. Pegar la URL e instalar PelispediaLatinoFix. Requiere una versión reciente de CloudStream; la compilación usa su biblioteca actual. El estado inicial es experimental (beta-only).

## Implementación

- Catálogo de películas y series, búsqueda y categorías; paginación en portada.
- Temporadas mediante el endpoint público action_select_season de ToroFilm.
- Opciones de vídeo delimitadas por #aa-options, incluyendo carga diferida data-src.
- Resolución de las páginas públicas trembed antes de delegar en los extractores de CloudStream.
- Etiquetas Latino, Castellano y VOSE conservadas en los enlaces. Latino se procesa primero. La selección automática final depende de CloudStream.
- Cada servidor falla independientemente; no se reenvían enlaces DRM.

Los idiomas se infieren de las etiquetas de la web: no se han inspeccionado pistas de audio. No se implementa inicio de sesión ni evasión de CAPTCHA, DRM u otras restricciones. La compatibilidad de cada servidor depende de CloudStream y del proveedor.

## Desarrollo

JDK 17 y Android SDK 35:

```
python3 verificar-proyecto.py
./gradlew testDebugUnitTest make makePluginsJson
GITHUB_REPOSITORY=Lumina1724/PelispediaLatinoFix python3 preparar-publicacion.py
```

Actions publica únicamente después de compilar y validar el ZIP .cs3 y su índice. La rama builds contiene el .cs3, plugins.json y repo.json; el artefacto de Actions contiene los mismos archivos. No hace falta una release para instalar por URL.

Consulta [INVESTIGACION.md](INVESTIGACION.md) para los hallazgos y las pruebas pendientes. No se afirma compatibilidad ni reproducción real en Android sin comprobarlas.
