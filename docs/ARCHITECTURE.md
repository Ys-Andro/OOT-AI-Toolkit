# Architecture

## Product boundary

OOT AI Toolkit is an Android companion. It processes user-provided image assets and prepares a Citra-style custom-texture folder. It does not patch the game, modify save data, attach to the emulator process, or write into another app's private storage.

## Layers

- UI: Jetpack Compose and Android document picker.
- Data: app-private original/enhanced directories and ZIP export.
- Domain: safe names, image metadata and Real-ESRGAN inference.
- AI runtime: ONNX Runtime Android, local CPU execution.
- Citra handoff: user-mediated ZIP extraction into the emulator user folder.

## Image import

1. User selects PNG, JPEG or WebP using Android Storage Access Framework.
2. Copy into `files/textures/originals` with the original base filename preserved.
3. Reject unsupported files, empty files, invalid image bounds and files above 64 MB.
4. Compare SHA-256 against the current library to skip duplicate content.
5. Never overwrite an existing filename.

Citra dump filenames are identifiers used to locate matching textures. Renaming them during import or export would break matching, so names are kept byte-for-byte after conservative filename sanitization.

## Model lifecycle

1. User explicitly selects Download AI Model.
2. The app downloads the pinned ONNX file from Hugging Face using HTTPS.
3. It enforces a 32 MB transfer cap and validates a pinned SHA-256.
4. Only the verified file is atomically moved into `files/models`.
5. Inference is fully local. The image files are not uploaded.

The model source is the Real-ESRGAN x4plus Anime 6B architecture. The app uses ONNX Runtime with the CPU execution provider; it does not currently force NNAPI because provider/operator support and performance vary across Android devices.

## Inference contract

- One RGB input tensor in NCHW layout, batch 1, dynamic width and height.
- Input float range 0..1.
- One RGB output tensor with spatial dimensions exactly 4x input.
- Tiles use 96 px cores and 12 px overlap.
- Alpha is separately scaled from the source and reapplied to model-generated RGB.
- Current safety cap: 512 x 512 source image.
- Output is written as PNG in `files/textures/enhanced` with the same filename as the source.
- Original images remain untouched.

A model whose tensor layout, dimensions or scale do not match this contract is rejected instead of being silently misapplied.

## Citra export

The export ZIP contains:

```
load/
  textures/
    <16-digit-title-id>/
      <original-dump-filename>.png
oot-ai-toolkit-manifest.json
LEEME.txt
```

The Title ID is supplied by the user. Ocarina of Time 3D USA is prefilled as `0004000000033500`. The archive is a Citra-layout handoff, not an auto-installer. Android scoped storage prevents arbitrary writing into another application's private `Android/data` directory. The user must extract into the correct Citra user folder and enable custom textures.

## Security and resilience

- Model download uses HTTPS, explicit size cap and SHA-256 pinning.
- Image import caps each file at 64 MiB.
- ZIP export verifies each file remains inside the expected app-private directory.
- Source files are never overwritten by the enhancement engine.
- Inference uses one tile at a time to reduce peak tensor memory.
