# Architecture

## Product boundary

OOT AI Toolkit is an Android companion for preparing and inspecting visual resources. Citra MMJ remains responsible for emulation and rendering. The app does not patch game code, alter save data, or assume a remote-control API exists.

## Layers

- UI: Jetpack Compose screens and user actions.
- Data: private app storage and the Android Storage Access Framework.
- Domain: image metadata inspection, safe file names, performance guidance, and enhancement contracts.
- Export: portable ZIP bundle plus JSON manifest.
- Future AI: an interchangeable enhancement interface for an on-device or desktop-assisted model.

## Import pipeline (0.1)

1. User selects PNG, JPEG, or WebP files through Android's document picker.
2. The repository copies each source into the app-private files/textures/originals directory.
3. Files larger than 64 MB are skipped.
4. Android BitmapFactory reads image dimensions without decoding the full bitmap.
5. The UI displays file name, dimensions, MIME type, and size.

## Export pipeline (0.1)

The user selects imported items and chooses a destination with the Android document picker. The app writes manifest.json and copies the selected images into a textures/ folder inside a ZIP archive.

The ZIP is a portable work bundle. It is deliberately not described as a Citra-ready texture pack because title IDs, hashes, directory conventions, and supported formats must be confirmed against the exact emulator build first.

## Future image enhancement

TextureEnhancementEngine defines the future boundary for 2x and 4x upscaling. Version 0.1 ships with ModelNotConfiguredEngine, which reports that no inference model is installed. Original files are never overwritten.

## Citra integration

The first integration path is user-mediated file exchange. A later adapter may add a verified destination picker or supported import route after inspecting the installed Citra MMJ build. No private app directory or emulator-specific folder is hardcoded.
