#!/usr/bin/env bash
set -euo pipefail
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
SRC="$ROOT/vendor/stockfish-400/src";NET=nn-684d0e60e71d.nnue;HASH=684d0e60e71dc6a995cc5026fa623d46b96ae52931894609e981914cf3dd3d94
[[ $(sha256sum "$SRC/$NET"|cut -d' ' -f1) == "$HASH" ]]
OUT=${HARNESS_SCRATCH:-$ROOT/build}/engine-400;mkdir -p "$OUT" "$ROOT/native/arm64-v8a"
FLAGS=(-std=c++17 -O3 -DNDEBUG -DIS_64BIT -DUSE_NEON=8 -DUSE_POPCNT -DUSE_PTHREADS -DARCH=armv8 -march=armv8-a -fPIE -pthread -fno-exceptions -fconstexpr-steps=500000000 -I"$SRC" -DGIT_DATE=20261130 -DGIT_SHA=39a2bc72)
if [[ -n ${ANDROID_NDK_HOME:-} ]];then TC="$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/linux-x86_64";CXX="$TC/bin/aarch64-linux-android26-clang++";STRIP="$TC/bin/llvm-strip";FLAGS+=(-static-libstdc++);else CXX=clang++;STRIP=llvm-strip;RESOURCE=$(clang++ -print-resource-dir);[[ -f "$RESOURCE/include/stddef.h" ]] || RESOURCE=$(find "$PREFIX/lib/clang" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -1);[[ -f "$RESOURCE/include/stddef.h" ]];FLAGS+=(-no-canonical-prefixes -ccc-install-dir "$PREFIX/bin" -stdlib=libc++ -resource-dir "$RESOURCE" --sysroot="$PREFIX" -isystem "$PREFIX/include/c++/v1" -isystem "$PREFIX/include" -isystem "$PREFIX/include/aarch64-linux-android" -B"$PREFIX/bin" -L"$PREFIX/lib");fi
JNI_FLAGS=();if [[ -n ${ANDROID_NDK_HOME:-} ]];then JNI_FLAGS=(-I"$TC/sysroot/usr/include");else JNI_FLAGS=(-I"$JAVA_HOME/include" -I"$JAVA_HOME/include/linux" -isystem "$PREFIX/include" -L"$PREFIX/lib" -Wl,-llog);fi
FILES=(main.cpp attacks.cpp benchmark.cpp bitboard.cpp evaluate.cpp misc.cpp movegen.cpp movepick.cpp position.cpp search.cpp thread.cpp timeman.cpp tt.cpp uci.cpp ucioption.cpp tune.cpp syzygy/tbprobe.cpp nnue/nnue_accumulator.cpp nnue/nnue_misc.cpp nnue/network.cpp engine.cpp score.cpp memory.cpp nnue/features/k32h3.cpp nnue/features/full_threats.cpp nnue/features/pp_3wide.cpp)
cd "$SRC"
OBJ=();for f in "${FILES[@]}";do o="$OUT/${f//\//_}.o";echo "Compile $f";"$CXX" "${FLAGS[@]}" -c "$f" -o "$o";OBJ+=("$o");done
"$CXX" "${FLAGS[@]}" -pie -Wl,-z,max-page-size=16384 -Wl,-rpath,'$ORIGIN' "${OBJ[@]}" -o "$ROOT/native/arm64-v8a/libstockfish.so"
"$CXX" "${FLAGS[@]}" -O2 -fPIC -shared "${JNI_FLAGS[@]}" "$ROOT/native-src/engine_pipe.cpp" -o "$ROOT/native/arm64-v8a/libenginepipe.so" -llog
"$STRIP" --strip-unneeded "$ROOT/native/arm64-v8a/libstockfish.so" "$ROOT/native/arm64-v8a/libenginepipe.so"
if [[ -z ${ANDROID_NDK_HOME:-} ]];then cp "$PREFIX/lib/libc++_shared.so" "$ROOT/native/arm64-v8a/";else cp "$TC/sysroot/usr/lib/aarch64-linux-android/libc++_shared.so" "$ROOT/native/arm64-v8a/";fi
printf 'FULL 4.0.0 engine: %s\n' "$ROOT/native/arm64-v8a/libstockfish.so"
