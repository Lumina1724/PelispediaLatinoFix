# Verificación de la versión 1

Fecha: 2026-11-01.

- Compilación local: `gradlew.bat testDebugUnitTest make makePluginsJson --stacktrace` → BUILD SUCCESSFUL.
- Herramientas: JDK 17, Gradle 8.13, Android Gradle Plugin 8.13.2, Kotlin 2.3.0 y Android SDK 35.
- Pruebas JVM: 3 ejecutadas, 0 fallos, 0 errores y 0 omitidas.
- Las pruebas cubren opciones diferidas, correspondencia de idioma, orden latino, exclusión de iframes ajenos, URLs inválidas/con credenciales y ausencia de reproductores.
- Archivo .cs3 generado: contiene manifest.json y classes.dex con cabecera DEX válida.
- La publicación comprueba la clase de entrada, el tamaño y SHA-256 contra plugins.json antes de preparar los archivos.
- `adb devices -l`: ningún dispositivo conectado.
- Navegación y reproducción dentro de CloudStream Android: NO verificadas.
- Audio real, subtítulos y disponibilidad de vídeos de Fastream: NO verificados.
- Este informe recoge la compilación local. El resultado de la compilación remota se consulta en GitHub Actions.

Las comprobaciones HTTP y sus límites constan en INVESTIGACION.md. No se afirma que la extensión resuelva la reproducción real ni que sea estable.
