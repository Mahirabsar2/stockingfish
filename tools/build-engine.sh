#!/usr/bin/env bash
# Build the selected full Stockfish 19 or Stockfish.js 19.0.1 Lite as Android ARM64 PIE.
# Desktop/CI: ANDROID_NDK_HOME=<NDK>. On this phone: use AndroidHarness PREFIX/toolchain.
set -euo pipefail
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
ROLE=${1:-lite}
case "$ROLE" in
    full)
        SRC="$ROOT/vendor/stockfish/stockfish/src"
        NET=nn-1a298aa575a0.nnue
        EXPECTED_NET=1a298aa575a085434d29027978dc36867fe9c5bcea9376654b7a8eba1e52dfc2
        LIBRARY=libstockfish.so
        ;;
    lite)
        SRC="$ROOT/vendor/stockfish-lite/src"
        NET=nn-61e7af4bb97d.nnue
        EXPECTED_NET=61e7af4bb97d51eeeb25d322916f86513b5cd3a827ce189c98c6e31946f99e5b
        LIBRARY=libstockfish-lite.so
        ;;
    *) echo 'Expected engine role: full or lite' >&2; exit 1 ;;
esac
ACTUAL_NET=$(python3 -c 'import hashlib,sys;print(hashlib.sha256(open(sys.argv[1],"rb").read()).hexdigest())' "$SRC/$NET")
[ "$ACTUAL_NET" = "$EXPECTED_NET" ] || { echo "$ROLE NNUE checksum mismatch" >&2; exit 1; }
OUT="${HARNESS_SCRATCH:-$ROOT/build}/stockingfish-$ROLE-engine-build"
mkdir -p "$OUT" "$ROOT/native/arm64-v8a"
FLAGS=(-std=c++17 -O3 -DNDEBUG -DIS_64BIT -DUSE_NEON=8 -DUSE_POPCNT -DUSE_PTHREADS
       -DARCH=armv8 -march=armv8-a -fPIE -pthread -fno-exceptions -fconstexpr-steps=500000000 -I"$SRC")
if [ "$ROLE" = lite ]; then FLAGS+=(-DUSE_LITE_NET '-D__ENGINE_VERSION__="19 Lite"'); fi
if [ -n "${ANDROID_NDK_HOME:-}" ]; then
    TOOLCHAIN="$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/linux-x86_64"
    CXX="$TOOLCHAIN/bin/aarch64-linux-android26-clang++"
    STRIP="$TOOLCHAIN/bin/llvm-strip"
    FLAGS+=(-static-libstdc++)
elif [ -n "${PREFIX:-}" ] && [ -f "$PREFIX/include/android/api-level.h" ]; then
    CXX=clang++
    STRIP=llvm-strip
    RESOURCE=$(clang++ -print-resource-dir)
    if [ ! -f "$RESOURCE/include/stddef.h" ]; then
        RESOURCE=$(find "$PREFIX/lib/clang" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -1)
    fi
    [ -f "$RESOURCE/include/stddef.h" ] || { echo 'Clang builtin headers missing' >&2; exit 1; }
    FLAGS+=(-no-canonical-prefixes -ccc-install-dir "$PREFIX/bin" -resource-dir "$RESOURCE"
            --sysroot="$PREFIX" -isystem "$PREFIX/include/c++/v1" -isystem "$PREFIX/include"
            -isystem "$PREFIX/include/aarch64-linux-android" -B"$PREFIX/bin" -L"$PREFIX/lib" -Wno-unused-command-line-argument)
else
    echo 'Set ANDROID_NDK_HOME to an Android NDK or build in AndroidHarness with clang installed.' >&2
    exit 1
fi
cd "$SRC"
SOURCES=(main.cpp attacks.cpp benchmark.cpp bitboard.cpp evaluate.cpp misc.cpp movegen.cpp
         movepick.cpp position.cpp search.cpp thread.cpp timeman.cpp tt.cpp uci.cpp
         ucioption.cpp tune.cpp syzygy/tbprobe.cpp nnue/nnue_accumulator.cpp nnue/nnue_misc.cpp
         nnue/network.cpp engine.cpp score.cpp memory.cpp)
if [ "$ROLE" = full ]; then
    SOURCES+=(nnue/features/half_ka_v2_hm.cpp nnue/features/full_threats.cpp nnue/features/pp_3wide.cpp)
else
    SOURCES+=(nnue/features/p_hm.cpp)
fi
OBJECTS=()
for source in "${SOURCES[@]}"; do
    object="$OUT/${source//\//_}.o"
    # Rebuild for the selected toolchain; do not reuse objects from another NDK.
    echo "Compiling $source"
    "$CXX" "${FLAGS[@]}" -c "$source" -o "$object"
    OBJECTS+=("$object")
done
"$CXX" "${FLAGS[@]}" -pie -Wl,-z,max-page-size=16384 -Wl,-rpath,'$ORIGIN' \
    "${OBJECTS[@]}" -o "$OUT/$LIBRARY"
"$STRIP" --strip-unneeded "$OUT/$LIBRARY"
cp "$OUT/$LIBRARY" "$ROOT/native/arm64-v8a/$LIBRARY"
if [ -n "${PREFIX:-}" ] && [ -z "${ANDROID_NDK_HOME:-}" ]; then
    cp "$PREFIX/lib/libc++_shared.so" "$ROOT/native/arm64-v8a/libc++_shared.so"
else
    # Included for compatibility with a phone-built dynamic engine; CI's engine is static C++.
    cp "$TOOLCHAIN/sysroot/usr/lib/aarch64-linux-android/libc++_shared.so" "$ROOT/native/arm64-v8a/libc++_shared.so"
fi
printf 'Engine (%s): %s\n' "$ROLE" "$ROOT/native/arm64-v8a/$LIBRARY"
