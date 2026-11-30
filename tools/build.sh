#!/usr/bin/env bash
# Native Java APK build for AndroidHarness or desktop Android SDK build-tools.
# UNSIGNED=1 emits CI build output for private, off-runner release signing.
# Signing otherwise requires KEYSTORE, KS_ALIAS and KS_PASS_FILE (all private).
set -euo pipefail
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$ROOT"
ANDROID_HOME=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/android-sdk}}
ANDROID_JAR=${ANDROID_JAR:-$ANDROID_HOME/platforms/android-35/android.jar}
if [ -d "$ANDROID_HOME/build-tools" ]; then
    BUILD_TOOLS=$(find "$ANDROID_HOME/build-tools" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -1)
    export PATH="$BUILD_TOOLS:$PATH"
fi
for tool in aapt2 javac jar d8 python3; do command -v "$tool" >/dev/null; done
[ -f "$ANDROID_JAR" ] || { echo 'API 35 android.jar is required.' >&2; exit 1; }
bash tools/fetch-deps.sh
[ -f native/arm64-v8a/libstockfish.so ] || bash tools/build-full-engine.sh
[ -f native/arm64-v8a/libstockfish-lite.so ] || bash tools/build-engine.sh lite
[ -f native/arm64-v8a/libc++_shared.so ] || { echo 'Missing engine C++ runtime.' >&2; exit 1; }
mkdir -p build/classes build/gen build/dex
# Separate build subdirectories avoid deleting unrelated files or any private material.
python3 - <<'PY'
from pathlib import Path
for name in ['classes', 'gen', 'dex']:
    for path in (Path('build') / name).rglob('*'):
        if path.is_file(): path.unlink()
PY
aapt2 compile --dir res -o build/resources.zip
aapt2 link -I "$ANDROID_JAR" --manifest AndroidManifest.xml -A assets --java build/gen \
    --min-sdk-version 26 --target-sdk-version 35 -o build/base.apk build/resources.zip
find src build/gen -name '*.java' | sort > build/sources.txt
javac -source 8 -target 8 -Xlint:-options \
    -cp "$ANDROID_JAR:.deps/onnxruntime-1.22.0/classes.jar" -d build/classes @build/sources.txt
jar --create --file build/app-classes.jar -C build/classes .
d8 --min-api 26 --lib "$ANDROID_JAR" --output build/dex \
    build/app-classes.jar .deps/onnxruntime-1.22.0/classes.jar
python3 - <<'PY'
from pathlib import Path
import shutil, struct, zipfile
out = Path('build/stockingfish-3.0.0-arm64-unsigned.apk')
shutil.copyfile('build/base.apk', out)
# Append rather than re-zip aapt2 output: preserve its aligned resources.arsc.
with zipfile.ZipFile(out, 'a', compression=zipfile.ZIP_DEFLATED, compresslevel=6) as z:
    for path in sorted(Path('build/dex').glob('classes*.dex')):
        z.write(path, path.name)
    libraries = [Path('native/arm64-v8a/libstockfish.so'), Path('native/arm64-v8a/libstockfish-lite.so'),
                 Path('native/arm64-v8a/libc++_shared.so'),
                 *sorted(Path('.deps/onnxruntime-1.22.0/jni/arm64-v8a').glob('*.so'))]
    for path in libraries:
        z.write(path, 'lib/arm64-v8a/' + path.name)
with zipfile.ZipFile(out) as z, out.open('rb') as raw:
    item = z.getinfo('resources.arsc')
    raw.seek(item.header_offset)
    header = raw.read(30)
    name, extra = struct.unpack_from('<HH', header, 26)
    offset = item.header_offset + 30 + name + extra
    assert item.compress_type == zipfile.ZIP_STORED and offset % 4 == 0, 'resources.arsc alignment'
print('PASS resources.arsc: stored and 4-byte aligned')
PY
UNSIGNED_APK=build/stockingfish-3.0.0-arm64-unsigned.apk
if [ "${UNSIGNED:-0}" = 1 ]; then
    printf 'Unsigned CI APK: %s/%s\n' "$ROOT" "$UNSIGNED_APK"
else
    : "${KEYSTORE:?Set KEYSTORE to a private release keystore}"
    : "${KS_ALIAS:?Set KS_ALIAS}"
    : "${KS_PASS_FILE:?Set KS_PASS_FILE to its private password file}"
    command -v apksigner >/dev/null
    OUT=build/stockingfish-3.0.0-arm64.apk
    # apksigner consumes password-file lines sequentially, even for the same file.
    # Read once into a child environment so the shared store/key password can be reused.
    KS_PASS=$(cat "$KS_PASS_FILE")
    export KS_PASS
    apksigner sign --ks "$KEYSTORE" --ks-key-alias "$KS_ALIAS" \
        --ks-pass env:KS_PASS --key-pass env:KS_PASS \
        --v1-signing-enabled false --v2-signing-enabled true --v3-signing-enabled true \
        --v4-signing-enabled false --out "$OUT" "$UNSIGNED_APK"
    apksigner verify --verbose --print-certs "$OUT"
    printf 'Signed APK: %s/%s\n' "$ROOT" "$OUT"
fi
