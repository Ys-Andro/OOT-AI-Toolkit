# OOT AI Toolkit

Aplicacion Android para preparar, analizar y administrar recursos visuales de The Legend of Zelda: Ocarina of Time 3D, con Citra MMJ como emulador objetivo.

> Estado: desarrollo inicial. Esta version no modifica el emulador ni aplica perfiles graficos automaticamente. El flujo inicial importa imagenes, inspecciona sus dimensiones, conserva copias locales y exporta un paquete ZIP portatil.

## Objetivos de la version 0.1

- Importar imagenes desde el selector de archivos de Android.
- Inspeccionar nombre, formato, dimensiones y peso.
- Mantener los recursos dentro del almacenamiento privado de la aplicacion.
- Exportar los elementos seleccionados a un ZIP con manifiesto.
- Mostrar perfiles graficos como recomendaciones, sin alterar Citra.
- Preparar contratos de software para integrar un motor de superresolucion posteriormente.

## Tecnologias

- Kotlin
- Android Gradle Plugin
- Jetpack Compose y Material 3
- Android Storage Access Framework
- JUnit para pruebas locales

## Requisitos de desarrollo

- Android Studio reciente.
- JDK 17.
- Android SDK Platform 36.
- Gradle 8.13 o compatible con Android Gradle Plugin 8.13.2.

Abre la carpeta del repositorio desde Android Studio y permite que Gradle sincronice las dependencias. Si tu entorno no genera el wrapper automaticamente, ejecuta `gradle wrapper --gradle-version 8.13` desde la raiz una vez que tengas Gradle instalado.

## Estructura

- `app/`: aplicacion Android.
- `docs/`: arquitectura, alcance y hoja de ruta.
- `tools/`: utilidades auxiliares previstas para procesamiento externo.

## Limites de integracion con Citra

La aplicacion no presupone una API de control remoto de Citra MMJ ni una ruta universal para paquetes de texturas. La ubicacion de recursos y el formato de identificadores se deben verificar contra la compilacion concreta del emulador y la region del juego antes de automatizar instalaciones.

El ZIP generado en 0.1 es un archivo de trabajo con manifiesto, no un paquete que se instala automaticamente en Citra.

## Licencias y recursos

No se incluyen ROMs, firmware, texturas extraidas ni otros recursos protegidos. Utiliza solamente archivos que tengas derecho a usar.

## Estado

Consulta [ROADMAP.md](docs/ROADMAP.md) y [ARCHITECTURE.md](docs/ARCHITECTURE.md).
