# Roadmap

## 0.1.0 - Foundation

- [x] Android application shell with Spanish UI.
- [x] Dashboard, Texture Lab, performance profiles, and settings.
- [x] Import PNG, JPEG, and WebP through Android's document picker.
- [x] Store originals in app-private storage.
- [x] Inspect image dimensions and file metadata.
- [x] Export selected assets into a portable ZIP bundle with a manifest.
- [x] Define the future AI enhancement contract.
- [ ] Verify a clean Android build and install on a physical device.

## 0.2.0 - Texture workflow

- [ ] Add image preview and before/after comparison.
- [ ] Add SHA-256 hashes and duplicate detection.
- [ ] Add configurable project folders and import history.
- [ ] Add manifest validation and bundle versioning.
- [ ] Verify Citra MMJ texture folder conventions for the user's exact build and game region.

## 0.3.0 - Enhancement backend

- [ ] Benchmark candidate 2x and 4x super-resolution models.
- [ ] Evaluate mobile memory and thermal limits on Adreno 610.
- [ ] Add a desktop-assisted processing path.
- [ ] Keep an on-device path optional and model-size aware.
- [ ] Preserve alpha channels and source files.

## 0.4.0 - Diagnostics

- [ ] Add screenshot comparison and image-difference reports.
- [ ] Add repeatable performance test notes.
- [ ] Add optional FPS logging from user-provided captures or supported telemetry.
- [ ] Keep recommendations separate from actual emulator settings.

## 1.0.0 - Verified Citra workflow

- [ ] Add a Citra adapter only for verified import paths.
- [ ] Add backup and restore for managed texture resources.
- [ ] Validate packages against known title IDs, hashes, and supported formats.
- [ ] Publish a signed release APK after device testing.
