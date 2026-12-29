#!/usr/bin/env bash
# Rebuilds the bundled Python runtime. Only needed when changing the Python version or bridge.c:
# the outputs are kept in app/src/main/{jniLibs,assets/py}, so a normal Gradle build needs no NDK.
#
#   PY_ARM64, PY_X64  extracted python.org "python-3.14.x-*-linux-android" archives
#   NDK               NDK r27 or later
#   HOST_PY           a host Python 3.14 (bytecode must match the device interpreter)
set -euo pipefail
cd "$(dirname "$0")/.."
: "${PY_ARM64:?}" "${PY_X64:?}" "${NDK:?}" "${HOST_PY:?}"
BIN="$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin"
MODULES="array _bisect cmath _csv _datetime _decimal _heapq _json math _random _statistics _struct binascii resource unicodedata zlib _blake2 _md5 _sha1 _sha2 _sha3 _queue _pickle select fcntl _contextvars"
build() {  # abi triple prefix
  local out="app/src/main/jniLibs/$1"; rm -rf "$out"; mkdir -p "$out"
  "$BIN/clang" --target="$2"26 --sysroot="$NDK/toolchains/llvm/prebuilt/linux-x86_64/sysroot" -O2 -fPIC -shared \
    -I"$3/include/python3.14" runtime/jni/bridge.c -o "$out/libunseen_python.so" \
    -L"$3/lib" -lpython3.14 -llog -Wl,-z,max-page-size=16384 -Wl,--build-id=none -s
  cp "$3/lib/libpython3.14.so" "$out/"
  for m in $MODULES; do
    f=$(ls "$3"/lib/python3.14/lib-dynload/$m.cpython-314-*.so 2>/dev/null || true)
    if [ -n "$f" ]; then cp "$f" "$out/libpy_$m.so"; else echo "note: $m is built in ($1)"; fi
  done
  chmod u+w "$out"/*; "$BIN/llvm-strip" --strip-unneeded "$out"/*.so
}
build arm64-v8a aarch64-linux-android "$PY_ARM64/prefix" & build x86_64 x86_64-linux-android "$PY_X64/prefix" & wait
"$HOST_PY" runtime/pack_stdlib.py "$PY_ARM64/prefix/lib/python3.14" app/src/main/assets/py
du -sh app/src/main/jniLibs/* app/src/main/assets/py
