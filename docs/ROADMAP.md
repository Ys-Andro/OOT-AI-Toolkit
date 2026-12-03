# Roadmap

## 0.1.0 - Foundation (completed)
- [x] Android app shell and Spanish Compose UI.
- [x] Texture library, import and metadata inspection.
- [x] Safe filename handling and size cap.
- [x] Portable ZIP export.

## 0.2.0 - AI texture pipeline (implemented; device validation pending)
- [x] ONNX Runtime Android integration.
- [x] Pinned Real-ESRGAN x4 Anime 6B model download with SHA-256 verification.
- [x] Local 4x inference with overlapped tiles.
- [x] Preserve source alpha and originals.
- [x] Citra-oriented ZIP layout and editable Title ID.
- [x] GitHub Actions APK artifact publishing.
- [x] Duplicate-content detection and original-name preservation.
- [ ] Verify inference quality and thermal behaviour on a physical Adreno 610 device.
- [ ] Add a before/after visual comparison screen.

## 0.3.0 - Citra workflow hardening
- [ ] Verify the exact Citra MMJ package/user-folder location on supported builds.
- [ ] Add a guided folder handoff for Android storage locations that the user can grant.
- [ ] Validate texture dump naming, pack metadata and region/title ID.
- [ ] Add backups and restore for generated texture packs.
- [ ] Add import history, job queue and cancellation.

## 0.4.0 - Performance and diagnostics
- [ ] Benchmark CPU versus NNAPI on supported chipsets.
- [ ] Add device-aware tile size and memory estimates.
- [ ] Add repeatable image and in-game comparison reports.
- [ ] Add optional FPS logging from user-provided captures or supported telemetry.

## 1.0.0 - Release quality
- [ ] Physical-device QA on multiple Android versions.
- [ ] Signed release APK with a project-managed signing key.
- [ ] Verified package compatibility with Citra MMJ.
