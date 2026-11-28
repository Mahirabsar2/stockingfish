#!/usr/bin/env bash
# Build the vendored official Stockfish 19 sources/embedded NNUE as an Android ARM64 PIE.
# Desktop/CI: ANDROID_NDK_HOME=<NDK>. On this phone: use AndroidHarness PREFIX/toolchain.
set -euo pipefail
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
SRC="$ROOT/vendor/stockfish/stockfish/src"
OUT="${HARNESS_SCRATCH:-$ROOT/build}/stockingfish-engine-build"
mkdir -p "$OUT" "$ROOT/native/arm64-v8a"
FLAGS=(-std=c++17 -O2 -DNDEBUG -DIS_64BIT -DUSE_NEON -DUSE_POPCNT -DUSE_PTHREADS
       -DARCH=armv8 -march=armv8-a -fPIE -pthread -fno-exceptions -I"$SRC")
if [ -n "${ANDROID_NDK_HOME:-}" ]; then
    TOOLCHAIN="$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/linux-x86_64"
    CXX="$TOOLCHAIN/bin/aarch64-linux-android26-clang++"
    STRIP="$TOOLCHAIN/bin/llvm-strip"
    FLAGS+=(-static-libstdc++)
elif [ -n "${PREFIX:-}" ] && [ -f "$PREFIX/include/android/api-level.h" ]; then
    CXX=clang++
    STRIP=llvm-strip
    RESOURCE=$(clang++ -print-resource-dir)
    FLAGS+=(-no-canonical-prefixes -ccc-install-dir "$PREFIX/bin" -resource-dir "$RESOURCE"
            --sysroot="$PREFIX" -isystem "$PREFIX/include/c++/v1" -isystem "$PREFIX/include"
            -isystem "$PREFIX/include/aarch64-linux-android" -B"$PREFIX/bin" -L"$PREFIX/lib")
else
    echo 'Set ANDROID_NDK_HOME to an Android NDK or build in AndroidHarness with clang installed.' >&2
    exit 1
fi
cd "$SRC"
SOURCES=(main.cpp attacks.cpp benchmark.cpp bitboard.cpp evaluate.cpp misc.cpp movegen.cpp
         movepick.cpp position.cpp search.cpp thread.cpp timeman.cpp tt.cpp uci.cpp
         ucioption.cpp tune.cpp syzygy/tbprobe.cpp nnue/nnue_accumulator.cpp nnue/nnue_misc.cpp
         nnue/network.cpp nnue/features/half_ka_v2_hm.cpp nnue/features/full_threats.cpp
         nnue/features/pp_3wide.cpp engine.cpp score.cpp memory.cpp)
OBJECTS=()
for source in "${SOURCES[@]}"; do
    object="$OUT/${source//\//_}.o"
    # Rebuild for the selected toolchain; do not reuse objects from another NDK.
    echo "Compiling $source"
    "$CXX" "${FLAGS[@]}" -c "$source" -o "$object"
    OBJECTS+=("$object")
done
"$CXX" "${FLAGS[@]}" -pie -Wl,-z,max-page-size=16384 -Wl,-rpath,'$ORIGIN' \
    "${OBJECTS[@]}" -o "$OUT/libstockfish.so"
"$STRIP" --strip-unneeded "$OUT/libstockfish.so"
cp "$OUT/libstockfish.so" "$ROOT/native/arm64-v8a/libstockfish.so"
if [ -n "${PREFIX:-}" ] && [ -z "${ANDROID_NDK_HOME:-}" ]; then
    cp "$PREFIX/lib/libc++_shared.so" "$ROOT/native/arm64-v8a/libc++_shared.so"
else
    # Included for compatibility with a phone-built dynamic engine; CI's engine is static C++.
    cp "$TOOLCHAIN/sysroot/usr/lib/aarch64-linux-android/libc++_shared.so" "$ROOT/native/arm64-v8a/libc++_shared.so"
fi
printf 'Engine: %s\n' "$ROOT/native/arm64-v8a/libstockfish.so"
