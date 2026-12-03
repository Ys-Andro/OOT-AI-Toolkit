# Model attribution and licensing

OOT AI Toolkit can download the Real-ESRGAN x4plus Anime 6B ONNX model on request. The model is not embedded in the APK or committed to this repository.

## Model

- Architecture: Real-ESRGAN x4plus Anime 6B (RRDBNet, 6 blocks).
- Original upstream project: https://github.com/xinntao/Real-ESRGAN
- Original model notes: https://github.com/xinntao/Real-ESRGAN/blob/master/docs/anime_model.md
- ONNX conversion used by the app: https://huggingface.co/mhmtaufiq/realesrgan-onnx
- File: RealESRGAN_x4plus_anime_6B.onnx
- Published size: approximately 18.4 MB.
- Pinned SHA-256: `82f458db35dd94f2200f9a32fd0232c581da861c1b2e5c956d5574b0e9c5aea2`

The upstream project describes the 6-block model as optimized for anime/illustration images. The upstream project/model distribution identifies the model as BSD 3-Clause. Preserve the upstream copyright and license notices when redistributing model weights or derivatives. The ONNX-converted file is downloaded at runtime rather than redistributed with this source tree.

## Runtime

ONNX Runtime Android is distributed as `com.microsoft.onnxruntime:onnxruntime-android` and has its own MIT license. See https://github.com/microsoft/onnxruntime.

## Attribution notice

Real-ESRGAN is an independent third-party project. OOT AI Toolkit is not affiliated with or endorsed by its authors. Results may change visual details and should be reviewed before use.
