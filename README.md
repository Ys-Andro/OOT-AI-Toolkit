# OOT AI Toolkit

Aplicacion Android companion para preparar, mejorar y empaquetar texturas de The Legend of Zelda: Ocarina of Time 3D para Citra MMJ.

## Estado de esta version

**0.2.0 - pipeline de superresolucion local.**

- Importa PNG, JPEG y WebP y conserva los nombres originales de los archivos.
- Detecta contenido duplicado por SHA-256.
- Descarga una vez el modelo Real-ESRGAN x4 Anime 6B y verifica el archivo mediante SHA-256.
- Ejecuta inferencia ONNX local en el telefono, sin enviar tus imagenes a un servidor.
- Procesa texturas en bloques solapados para limitar la memoria temporal.
- Conserva el canal alfa y nunca sobrescribe las imagenes originales.
- Exporta un ZIP con la estructura `load/textures/<TITLE_ID>/` que usa Citra para texturas personalizadas.
- El workflow de GitHub Actions compila, ejecuta pruebas y publica el APK debug como artefacto descargable.

La aceleracion NNAPI/GPU no se fuerza en esta version: se usa el backend CPU de ONNX Runtime para priorizar compatibilidad. El rendimiento y la temperatura deben medirse en el telefono real.

## Obtener el APK

1. Abre la pestana **Actions** del repositorio.
2. Entra en la ejecucion mas reciente de **Android build** que haya terminado en verde.
3. En **Artifacts**, descarga `oot-ai-toolkit-debug-apk`.
4. Extrae el ZIP de artefacto y abre `app-debug.apk` en Android para instalarlo.

Es una compilacion debug firmada con la clave temporal de GitHub Actions. No es una distribucion Play Store ni una compilacion de lanzamiento firmada con una clave privada del proyecto.

## Primer uso

1. Abre **Texture Lab**.
2. Importa texturas PNG volcadas desde Citra MMJ. Mantener los nombres de archivo originales es importante: suelen identificar la textura que el emulador debe reemplazar.
3. Pulsa **Descargar IA 18.4 MB**. La descarga se guarda en el espacio privado de la app y su SHA-256 se comprueba antes de activarla.
4. Selecciona las texturas PNG originales y pulsa **Mejorar x4**.
5. La app genera las versiones mejoradas en una biblioteca separada. Las imagenes fuente no se modifican.
6. Selecciona las salidas **SALIDA REAL-ESRGAN x4**, confirma el Title ID y pulsa **Exportar ZIP**.

El modelo indicado esta orientado a ilustracion/anime. Puede alterar detalles de texturas de videojuego y no se debe asumir que cada salida es mejor. Compara el resultado dentro del juego y conserva siempre los originales.

## Conexion con Citra MMJ

La app no se conecta al proceso de emulacion ni cambia los ajustes de Citra. La integracion es mediante archivos:

1. En Citra, activa el volcado de texturas y juega hasta que se hayan guardado las texturas que deseas editar.
2. Importa esos PNG en OOT AI Toolkit. La app conserva sus nombres.
3. Exporta el ZIP. Dentro tendras `load/textures/<TITLE_ID>/<archivo>.png`.
4. Extrae el contenido del ZIP en la carpeta de usuario de Citra, de modo que los PNG queden dentro de `load/textures/<TITLE_ID>/`.
5. Activa **Use Custom Textures** en los ajustes graficos de Citra MMJ y reinicia el juego si fuera necesario.

Para Ocarina of Time 3D USA, el Title ID es `0004000000033500`. Cambialo si tu copia pertenece a otra region. El nombre del archivo debe coincidir con el nombre del PNG original volcado por Citra: cambiar el nombre impide que el emulador encuentre la sustitucion.

**Limitacion de Android:** Android restringe el acceso de una app a la carpeta privada de otra. Por eso el Toolkit no copia directamente a `Android/data` de Citra MMJ ni promete instalacion silenciosa. El ZIP debe colocarse en la carpeta de usuario real del emulador usando un metodo de archivos al que el dispositivo conceda acceso (por ejemplo, el gestor de archivos compatible o un PC). La ruta efectiva puede variar entre compilaciones/forks de Citra.

## Motor de IA

- Runtime: ONNX Runtime Android.
- Modelo: RealESRGAN x4plus Anime 6B, exportado a ONNX.
- Factor: 4x.
- Entrada: RGB NCHW, float normalizado a 0..1.
- Salida: RGB NCHW; el alfa se reconstruye a partir de la imagen fuente escalada.
- Procesamiento: CPU, lotes individuales, mosaicos de 96 px con margen de 12 px.
- Limite actual: texturas de hasta 512 x 512 px. Para imagenes mayores se debe usar un flujo de escritorio o implementar mosaicos configurables.
- Requiere internet solamente para descargar el modelo por primera vez; la inferencia posterior es local.

Detalles y atribucion: [docs/MODEL_ATTRIBUTION.md](docs/MODEL_ATTRIBUTION.md).

## Requisitos de desarrollo

- Android Studio reciente.
- JDK 17.
- Android SDK Platform 36.
- Gradle 8.13.
- Android 8.0 o posterior (minSdk 26).

Compilar localmente:

```bash
gradle --no-daemon :app:assembleDebug :app:testDebugUnitTest
```

## Alcance y limites

No se incluyen ROMs, firmware ni texturas del juego. Utiliza tus propios volcados y los recursos que tengas derecho a usar. OOT AI Toolkit mejora imagenes y crea paquetes; no altera la ROM, el guardado ni la ejecucion del emulador. El paquete exportado sigue necesitando una prueba en tu compilacion concreta de Citra MMJ.
