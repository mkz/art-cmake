# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What This Is

A partial checkout of the Android Runtime (ART) source tree (from `master-art` branch), with a custom standalone CMake build system in `cmake/` that builds `dalvikvm64` and `libart.so` without the Android Soong build system.

The original Soong build is invoked via `./art/tools/buildbot-build.sh --host`. The CMake build is the focus of active development in this repo.

## Build Commands

```bash
# CMake build (primary workflow)
cd cmake && ./build.sh          # Release build
cd cmake && ./build.sh debug    # Debug build
cd cmake && ./build.sh clean    # Clean build directory

# Manual CMake (equivalent)
cd cmake && mkdir -p build && cd build
cmake .. -DCMAKE_C_COMPILER=clang -DCMAKE_CXX_COMPILER=clang++
cmake --build . --parallel $(nproc)

# Original Soong build (requires full Android tree + envsetup)
source build/envsetup.sh
export SOONG_ALLOW_MISSING_DEPENDENCIES=true
lunch silvermont-aosp_current-eng
./art/tools/buildbot-build.sh --host

# Run tests (Soong build only)
./art/test.py --host -r -g
```

**Dependencies:** Clang (required, GCC won't work), CMake 3.16+, C++20. On Fedora: `dnf install clang cmake zlib-devel lz4-devel xz-devel`. On Debian: `apt install clang cmake zlib1g-dev liblz4-dev liblzma-dev`.

## Build Output

- `cmake/build/bin/dalvikvm64` - The VM launcher
- `cmake/build/lib/libart.so` - Combined ART runtime (runtime + compiler)

To run: `LD_LIBRARY_PATH=cmake/build/lib cmake/build/bin/dalvikvm64 -help`

Running Java code also requires boot images and core library DEX files (see `dalvikvm.sh` for example invocations).

## Architecture

### Source Tree Layout

- `art/` - ART source (runtime, compiler, dex2oat, tools, tests)
- `cmake/` - **Standalone CMake build system** (the main work area)
- `system/libbase/`, `system/libziparchive/`, `system/logging/` - Android platform libraries
- `external/` - Third-party: vixl (ARM assembler), fmtlib, zlib, lz4, lzma, tinyxml2, googletest, dlmalloc
- `libnativehelper/` - JNI helper library
- `out/` - Soong build output (if Soong was used)

### CMake Build System (`cmake/`)

The CMake build mirrors the Soong dependency chain. **Subdirectory order in `cmake/CMakeLists.txt` matters** - it encodes the dependency graph:

```
liblog → libbase → libziparchive → libvixl → libartpalette → libartbase
→ libdexfile → libprofile → libelffile → libsigchain → libnativehelper
→ libart-runtime → libart-compiler → libart (shared .so) → dalvikvm
```

`libart.so` statically links libart-runtime + libart-compiler with `--whole-archive`, then dynamically links at runtime via `dlopen` from dalvikvm's JniInvocation.

### Key Build Compatibility Details

These are hard-won solutions to toolchain differences between Android's build environment and standard Linux hosts:

- **`cmake/compat/global_nullptr_t.h`** - Force-included in all C++ files. Fixes `nullptr_t` not in global namespace (newer libstdc++) and ensures `siginfo_t`/`struct sigaction` are always available (newer glibc).
- **Android's bundled zlib** (`external/zlib`) is built instead of system zlib, because it defines `ZLIB_CONST` making `z_stream.next_in` const-correct. System zlib without this causes const pointer assignment errors in libziparchive.
- **`ANDROID_HOST_MUSL`** define - Detected via CMake check; prevents ART's `strlcpy` shim from conflicting with glibc 2.38+ which added its own `strlcpy`.
- **`ZIPARCHIVE_DISABLE_CALLBACK_API=1`** - Avoids dependency on `incfs_support` (not available outside full Android tree).
- **`asm_defines.h` generation** - Custom CMake commands compile `art/tools/cpp-define-generator/asm_defines.cc` to assembly (`-S`), then `make_header.py` extracts defines. This mimics what Soong does.

### Key Global Defines (matching Soong)

Set in `cmake/CMakeLists.txt`: `ART_DEFAULT_GC_TYPE_IS_CMC=1`, `ART_CLANG_PATH`, `ART_ENABLE_CODEGEN_{arm,arm64,riscv64,x86,x86_64}`, `ART_STACK_OVERFLOW_GAP_*=8192`, `ART_FRAME_SIZE_LIMIT=1744`. These values come from `art/build/art.go`.

## When Fixing Build Errors

The CMake build is still being brought up. When encountering missing headers or link errors:

1. **Check how Soong handles it** - Look in the relevant `Android.bp` file for include paths, defines, and dependencies. The goal is to match Soong's behavior.
2. **Missing headers** usually mean an include path needs adding to the appropriate `cmake/*/CMakeLists.txt`.
3. **Generated headers** (like `asm_defines.h`, `com_android_art_flags.h`) need stub files or custom generation commands since Soong's code generators aren't available.
4. **Soong config values** live in `art/build/art.go` and `art/build/flags/`.
5. **Warning flags** - ART code triggers many warnings with newer Clang. Add `-Wno-*` flags to the specific target first; make them global only if the warning appears across many targets.
