# Pelispedia Latino Fix | Repositorio instalable CloudStream (experimental)

Este proyecto **prepara el enlace de repositorio automáticamente** después de compilar en GitHub Actions. No es una extensión funcional comprobada: faltan pruebas contra la página y contra el reproductor real.

## Pasos para generar el enlace

1. Crea un repositorio **público** y vacío de GitHub llamado `PelispediaLatinoFix`.
2. Sube **el contenido de este ZIP** (no el ZIP sin extraer) manteniendo las carpetas `.github`, `PelispediaLatinoFix` y los archivos de raíz.
3. En GitHub entra a **Actions → Compilar y publicar repositorio CloudStream**. Ejecuta *Run workflow* si no se inició al hacer el primer commit.
4. Si la acción termina en verde, el repositorio de CloudStream estará disponible como:

   `https://raw.githubusercontent.com/TU_USUARIO/PelispediaLatinoFix/builds/repo.json`

   Sustituye `TU_USUARIO` por tu nombre de usuario de GitHub. La acción escribe el enlace real en su resumen.
5. En CloudStream: **Ajustes → Extensiones → Añadir repositorio**. Pega la URL publicada e instala la extensión.

### Qué hace realmente

- Mantiene el provider escrito en Kotlin, con búsqueda, episodios y búsqueda básica de reproductores embebidos.
- Intenta delegar enlaces de Fastream en los extractores que soporte CloudStream.
- No incluye contenido ni archivos multimedia.
- **NO se ha comprobado** el HTML actual de Pelispedia, que los enlaces se extraigan, ni el audio latino, ni la reproducción real.
- No se salta DRM, accesos ni protecciones de autenticación.

### Si falla la compilación

Abre **Actions**, expande la etapa «Validar y compilar» y revisa el error específico. No agregues un repositorio a CloudStream si falla. El proceso **no publica archivos incompletos**.

### Para darlo por terminado

Tras construir, probar *Un trabajo maldito*, T1E1, y un episodio de otra serie, identificar qué devuelve la opción Latino, comprobar si devuelve enlaces, y validar en CloudStream. Solamente después marcarlo como estable.

Referencia técnica: https://recloudstream.github.io/csdocs/devs/create-your-own-json-repository/
