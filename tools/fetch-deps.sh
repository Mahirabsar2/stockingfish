#!/usr/bin/env bash
# Download a pinned, hash-verified official ONNX Runtime Android dependency.
set -euo pipefail
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
DEST="$ROOT/.deps/onnxruntime-1.22.0"
AAR="$DEST/runtime.aar"
URL='https://repo.maven.apache.org/maven2/com/microsoft/onnxruntime/onnxruntime-android/1.22.0/onnxruntime-android-1.22.0.aar'
EXPECTED='04a4617a9c797cf49225595e45b5546081cb34c86ac817581141577d3b7dbfe2'
mkdir -p "$DEST"
if [ ! -f "$AAR" ]; then
    curl --fail --location --retry 3 "$URL" -o "$AAR.download"
    mv "$AAR.download" "$AAR"
fi
printf '%s  %s\n' "$EXPECTED" "$AAR" | sha256sum --check --status || {
    echo 'ONNX Runtime checksum mismatch. Remove the invalid cache file and try again.' >&2
    exit 1
}
python3 - "$DEST" <<'PY'
from pathlib import Path
import sys, zipfile
root = Path(sys.argv[1])
with zipfile.ZipFile(root / 'runtime.aar') as archive:
    for name in ['classes.jar', 'jni/arm64-v8a/libonnxruntime.so',
                 'jni/arm64-v8a/libonnxruntime4j_jni.so']:
        path = root / name
        path.parent.mkdir(parents=True, exist_ok=True)
        if not path.exists() or path.stat().st_size != archive.getinfo(name).file_size:
            path.write_bytes(archive.read(name))
print('ONNX Runtime 1.22.0: verified official AAR and extracted ARM64 build inputs')
PY
