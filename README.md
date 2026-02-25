# Standalone CMake Build for ART

This directory contains a standalone CMake build system for building Android's ART runtime
(`dalvikvm64`, `libart.so`, `dex2oat`, and JNI libraries) without the Android Soong build
system, targeting both a Linux x86_64 host and OpenHarmony OS (OHOS) x86_64.

---

## What Gets Built

### Executables

| Binary | Description |
|--------|-------------|
| `bin/dalvikvm64` | VM launcher — loads `libart.so` via `dlopen` and starts the JVM |
| `bin/dex2oat` | Ahead-of-time compiler — converts DEX bytecode to native OAT/ELF images |

### Shared Libraries

| Library | Description |
|---------|-------------|
| `lib/libart.so` | Combined ART runtime + optimizing compiler (statically absorbs all ART components) |
| `lib/libjavacore.so` | Core Java native methods (ICU bindings, ZIP, math, memory) |
| `lib/libopenjdk.so` | OpenJDK native methods (sockets, file I/O, network, compression) |
| `lib/libopenjdkjvm.so` | JVM interface bridge between OpenJDK and ART internals |
| `lib/libandroidio.so` | Asynchronous close monitor for blocking I/O thread management |

### Static Libraries (internal, linked into the above)

`liblog`, `libbase`, `libziparchive`, `libvixl`, `libartpalette`, `libartbase`,
`libdexfile`, `libprofile`, `libelffile`, `libunwindstack`, `libsigchain`,
`libnativehelper`, `libnativebridge`, `libnativeloader`, `libart-runtime`,
`libart-compiler`, and six third-party libraries (`zlib`, `lz4`, `lzma`, `fmtlib`,
`cpu_features`, `zstd`) all built from source.

---

## Requirements

### Host (Linux) Build

- **Clang** (required — GCC is not supported; ART uses Clang-specific C++ features)
- **CMake 3.16+**
- **C++20**

All other dependencies (zlib, lz4, lzma, fmtlib, cpu_features, zstd) are built from
sources in `external/`. No system development headers are needed beyond Clang itself.

**Fedora/RHEL:**
```bash
sudo dnf install clang cmake
```

**Ubuntu/Debian:**
```bash
sudo apt install clang cmake
```

### OHOS Cross-Build (additional)

- OHOS SDK at `/opt/ohos-sdk/` (contains `ohos.toolchain.cmake`, clang-15, sysroot)

---

## Building

### Linux Host Build

```bash
cd cmake
./build.sh          # Release build → build/
./build.sh debug    # Debug build
./build.sh clean    # Remove build/
```

Manual equivalent:
```bash
cd cmake && mkdir -p build && cd build
cmake .. -DCMAKE_C_COMPILER=clang -DCMAKE_CXX_COMPILER=clang++
cmake --build . --parallel $(nproc)
```

### OHOS x86_64 Cross-Build

```bash
cd cmake
./build_ohos.sh     # Cross-compiles → build_ohos/
```

Manual equivalent:
```bash
cd cmake && mkdir -p build_ohos && cd build_ohos
cmake .. \
    -DCMAKE_TOOLCHAIN_FILE=/opt/ohos-sdk/sdk/default/openharmony/native/build/cmake/ohos.toolchain.cmake \
    -DOHOS_ARCH=x86_64
cmake --build . --parallel $(nproc)
```

Verify the result:
```bash
file build_ohos/bin/dalvikvm64        # ELF 64-bit LSB executable, x86-64
readelf -d build_ohos/lib/libart.so | grep NEEDED   # no glibc-specific deps
```

---

## Running

```bash
# Linux host
LD_LIBRARY_PATH=cmake/build/lib cmake/build/bin/dalvikvm64 -help

# Run a class (requires boot image and core DEX files — see art/tools/dalvikvm.sh)
LD_LIBRARY_PATH=cmake/build/lib cmake/build/bin/dalvikvm64 \
    -Xbootclasspath:... -cp classes.dex com.example.Main
```

---

## Directory Layout

```
cmake/
├── CMakeLists.txt              # Top-level build (platform detection, global flags, subdirs)
├── ohos.cmake                  # OHOS platform configuration module
├── build.sh                    # Linux host build script
├── build_ohos.sh               # OHOS cross-compilation script
├── README.md                   # This file
│
├── compat/                     # Compatibility headers and stubs
│   ├── global_nullptr_t.h      # Force-included in all TUs: _GNU_SOURCE, nullptr_t, siginfo_t
│   ├── com_android_art_flags.h # Stub for aconfig-generated ART feature flags (all → false)
│   └── icu/unicode/            # OHOS-only: minimal ICU C++ stubs (char16ptr.h, uversion.h, ulocdata.h)
│
├── liblog/                     # Android logging API
│   ├── log_stub.cpp            # Linux: routes to stdout/stderr
│   └── log_stub_ohos.cpp       # OHOS: routes to HiLog via OH_LOG_Print()
│
├── libbase/                    # System base utilities (system/libbase)
├── libziparchive/              # ZIP archive handling (system/libziparchive)
├── libvixl/                    # ARM/ARM64 macro assembler (external/vixl)
├── libartpalette/              # Platform abstraction (art/libartpalette, stub implementation)
├── libartbase/                 # ART base utilities (art/libartbase)
├── libdexfile/                 # DEX file parsing (art/libdexfile)
├── libprofile/                 # Profile data handling (art/libprofile)
├── libelffile/                 # ELF file reading/writing (art/libelffile)
├── libunwindstack/             # Stack unwinding (system/unwinding/libunwindstack)
├── libsigchain/                # Signal interception (art/sigchainlib)
├── libnativehelper/            # JNI helper functions (libnativehelper/)
├── libnativebridge/            # Native bridge abstraction (libnativebridge/)
├── libnativeloader/            # Native library loader (libnativeloader/)
│
├── libart-runtime/             # ART runtime engine (~600 sources; GC, JIT, interpreter, JNI)
├── libart-compiler/            # Optimizing compiler (~100 sources; all target architectures)
├── libart/                     # Combined libart.so (--whole-archive links above two)
│
├── dalvikvm/                   # dalvikvm64 executable
├── dex2oat/                    # dex2oat executable + libdex2oat.a
│
├── libboringssl/               # BoringSSL (OHOS only — replaces system libcrypto)
├── libandroidio/               # AsynchronousCloseMonitor JNI library
├── libopenjdkjvm/              # JVM interface bridge JNI library
├── libjavacore/                # Core Java native methods JNI library
│   ├── boringssl_compat.c      # Linux only: BN_le2bn / BN_bn2le_padded extensions
│   └── icu_compat_ohos.c       # OHOS only: hidden-visibility ICU version fallbacks
└── libopenjdk/                 # OpenJDK native methods JNI library
```

---

## Dependency Graph

Subdirectory order in `CMakeLists.txt` encodes the build dependency graph:

```
[external] z, lz4, lzma, fmt, cpu_features (Linux only), zstd, procinfo
     │
     ▼
liblog ──────────────────────────────────────────────────────────────┐
     │                                                               │
     ▼                                                               │
libbase ──► libziparchive                                            │
     │                                                               │
     ▼                                                               │
libvixl   libartpalette                                              │
     │          │                                                    │
     └──────────┴──► libartbase ──► libdexfile ──► libprofile       │
                                         │                           │
                                    libelffile                       │
                                    libunwindstack                   │
                                    libsigchain ◄────────────────────┘
                                    libnativehelper
                                    libnativebridge
                                    libnativeloader
                                         │
                          ┌──────────────┴──────────────┐
                          ▼                             ▼
                   libart-runtime            libart-compiler
                          │                             │
                          └──────────────┬──────────────┘
                                         ▼
                                     libart.so  ◄── (--whole-archive of all above)
                                         │
                              ┌──────────┴──────────┐
                              ▼                     ▼
                         dalvikvm64              dex2oat
                              │
                     (dlopen at runtime)
                              │
                    ┌─────────┼──────────┐
                    ▼         ▼          ▼
             libjavacore  libopenjdk  libopenjdkjvm
```

---

## Architecture Details

### `libart.so` — Single Combined Shared Library

`libart-runtime` and `libart-compiler` are kept as static libraries, then combined into
`libart.so` using `--whole-archive` to ensure no internal symbols are stripped. All
transitive static dependencies (libartbase, libvixl, libdexfile, etc., plus all six
external libraries) are absorbed the same way. The result is a single self-contained
`.so` with no link-time dependency on other ART libraries.

`dalvikvm64` links `libart.so` statically for TLS layout allocation at program startup,
then also loads it via `dlopen` through `JniInvocation`.

### Generated Sources

Two categories of sources are generated at build time via custom CMake commands:

1. **`asm_defines.h`** — `asm_defines.cc` is compiled to assembly (`-S`), then
   `make_header.py` extracts numeric constants that the assembler needs. Mimics what
   Soong's codegen step does.

2. **`operator<<` files** — `generate_operator_out.py` generates `ostream` overloads for
   ~35 enum types across the ART codebase.

3. **`mterp_x86_64ng.S`** — The hand-optimised interpreter is assembled from
   per-opcode `.S` fragments in `art/runtime/interpreter/mterp/x86_64ng/` by
   `gen_mterp.py`.

### Key Global Defines (matching Soong values)

| Define | Value | Purpose |
|--------|-------|---------|
| `ART_DEFAULT_GC_TYPE_IS_CMC` | 1 | Concurrent Mark-Compact GC |
| `ART_USE_READ_BARRIER` | 1 | Baker read barriers enabled |
| `ART_READ_BARRIER_TYPE_IS_BAKER` | 1 | |
| `ART_USE_TLAB` | 1 | Thread-local allocation buffers |
| `ART_PAGE_SIZE_AGNOSTIC` | 1 | |
| `ART_DLOPEN_LIBART` | 1 | JNI invocation via `dlopen` |
| `ART_BASE_ADDRESS` | `0x70000000` | Image load address |
| `ART_STACK_OVERFLOW_GAP_*` | `8192` | All architectures |
| `ART_FRAME_SIZE_LIMIT` | `1744` | |
| `ZIPARCHIVE_DISABLE_CALLBACK_API` | 1 | Avoids `incfs_support` dependency |
| `ZLIB_CONST` | — | Makes `z_stream.next_in` const-correct |
| `ART_ENABLE_CODEGEN_{arm,arm64,riscv64,x86,x86_64}` | — | All codegen backends enabled |

---

## OHOS Platform Support

### What Changes on OHOS

| Aspect | Linux | OHOS |
|--------|-------|------|
| Logging backend | `log_stub.cpp` → stdout/stderr | `log_stub_ohos.cpp` → `OH_LOG_Print()` (HiLog) |
| Logging link | — | `-lhilog_ndk.z` |
| libcap (capabilities) | Linked | Omitted (`ART_NO_LIBCAP`) |
| libcrypto (OpenSSL) | Linked (SHA-1 build IDs) | Omitted (`ART_NO_OPENSSL`) |
| BoringSSL | `boringssl_compat.c` for missing symbols | Full `libboringssl` built from source |
| `-stdlib=libc++` | Passed | Omitted (OHOS clang bundles its own libc++) |
| `cpu_features` | Built from source | Empty `INTERFACE` stub |
| `libc.so` name (sigchain) | `libc.so.6` | `libc.so` (musl) |
| ICU C++ headers | Host `/usr/include/unicode/` | `cmake/compat/icu/unicode/` stubs |
| ICU version symbols | Provided by system libicu | `icu_compat_ohos.c` hidden-visibility fallbacks |
| `__OHOS__` define | — | Defined |

### OHOS ICU Handling

The OHOS NDK ships only 29 minimal ICU C-API headers, and its sysroot `utypes.h`
unconditionally defines `U_SHOW_CPLUSPLUS_API 0`, suppressing all ICU C++ classes.
The OHOS cross-compiler also re-roots `/usr/include` into the sysroot, so host ICU
headers cannot be added via a normal include path.

Solution: `cmake/compat/icu/unicode/` provides three minimal project-local stubs
(`char16ptr.h`, `uversion.h`, `ulocdata.h`) that never include `utypes.h` and are
found at a non-`/usr` path that bypasses sysroot re-rooting.

Additionally, four ICU functions absent from the OHOS NDK's `libicu.so` stub
(`u_versionToString`, `u_getVersion`, `u_getUnicodeVersion`, `ulocdata_getCLDRVersion`)
are provided as `__attribute__((visibility("hidden")))` fallbacks in
`libjavacore/icu_compat_ohos.c` so they are satisfied internally in `libjavacore.so`
without being re-exported.

### OHOS HiLog Mapping

`log_stub_ohos.cpp` maps Android log priorities to HiLog levels, using domain `0x0A27`:

| Android | HiLog |
|---------|-------|
| VERBOSE, DEBUG | `LOG_DEBUG` |
| INFO | `LOG_INFO` |
| WARN | `LOG_WARN` |
| ERROR | `LOG_ERROR` |
| FATAL | `LOG_FATAL` |

---

## Android Compatibility Shim (`android-compat/`)

A minimal Android API surface implemented in pure Java, enabling Android app code to
compile and execute on OHOS-hosted ART without the full Android framework.

### Purpose

ART can run any valid DEX bytecode, but provides no `android.*` classes. The shim
supplies enough of the `android.*` namespace for a basic Activity + View + TextView
app to compile and run, with all rendering and system calls either logging to stdout
(Phase 3b) or later routed to OHOS native APIs via JNI (Phase 3c).

### Entry Point

Apps are launched via `ActivityThread.main(String[])`, which `dalvikvm64` can call
directly:

```bash
dalvikvm64 -cp classes.dex android.app.ActivityThread com.example.hello.MainActivity
```

`ActivityThread.main()` reflectively instantiates the named `Activity` subclass and
drives the full Android lifecycle synchronously:
`onCreate` → `onStart` → `onResume` → `[Looper.loop()]` → `onPause` → `onStop` → `onDestroy`

### Shim Classes

| Package | Class | Notes |
|---------|-------|-------|
| `android.app` | `ActivityThread` | Entry point — `main(String[])` |
| `android.app` | `Activity` | Full lifecycle; `setContentView()` triggers measure/layout/draw |
| `android.app` | `Application` | `onCreate()` hook |
| `android.content` | `Context` | Abstract base; 3 abstract methods |
| `android.content` | `ContextWrapper` | Delegates to `mBase` |
| `android.content` | `Intent` | Action, flags, extras; `ACTION_*` constants |
| `android.content.res` | `Resources` | Stub resolver + `DisplayMetrics` |
| `android.content.res` | `AssetManager` | Stub (Phase 3c: real asset loading) |
| `android.graphics` | `Canvas` | All draw methods are no-ops (Phase 3b) |
| `android.graphics` | `Paint` | Color, textSize, style; `measureText()` stub |
| `android.graphics` | `Color` | ARGB constants + helpers |
| `android.graphics` | `Rect` | Integer axis-aligned rectangle |
| `android.graphics` | `Bitmap` | Stub |
| `android.net` | `Uri` | String URI wrapper |
| `android.os` | `Bundle` | Key-value store (`HashMap<String,Object>`) |
| `android.os` | `Looper` | Stub; `loop()` is a no-op |
| `android.os` | `Handler` | Stub; `post(Runnable)` runs immediately |
| `android.util` | `Log` | `i/d/w/e/v()` → stdout/stderr |
| `android.view` | `View` | id, visibility, geometry, measure/layout/draw, `MeasureSpec` |
| `android.view` | `ViewGroup` | Child management; delegates measure/layout/draw |
| `android.view` | `ViewParent` | Interface |
| `android.view` | `Gravity` | Layout gravity constants |
| `android.widget` | `TextView` | `setText()` logs via `Log.i`; `onDraw()` calls canvas stub |

### Building the Shim

```bash
cd cmake/android-compat

./build.sh classes   # javac → .class files (requires javac / JDK 11+)
./build.sh dex       # .class → classes.dex via d8
./build.sh run       # DEX + run on host dalvikvm64
./build.sh clean
```

`d8` is the Android DEX compiler from Android build-tools. The script searches `PATH`
and common SDK locations (`~/Android/Sdk/build-tools`, `~/android-sdk/build-tools`,
`/opt/android-sdk/build-tools`) automatically. If not found:

```bash
# Download Android command-line tools from https://developer.android.com/studio#command-line-tools-only
unzip commandlinetools-linux-*.zip -d ~/android-sdk/cmdline-tools/latest
~/android-sdk/cmdline-tools/latest/cmdline-tools/bin/sdkmanager \
    --sdk_root=~/android-sdk "build-tools;35.0.0"
export PATH="$HOME/android-sdk/build-tools/35.0.0:$PATH"
```

### Hello World Test App

`android-compat/testapp/com/example/hello/MainActivity.java`:

```java
public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView tv = new TextView(this);
        tv.setText("Hello, OpenHarmony!");
        setContentView(tv);
    }
}
```

Expected output on OHOS ART:
```
I/ActivityThread: Starting activity: com.example.hello.MainActivity
I/Activity: MainActivity.onCreate()
I/TextView: setText: "Hello, OpenHarmony!"
I/Activity: setContentView: TextView{text="Hello, OpenHarmony!"}
I/Activity: MainActivity.onStart()
I/Activity: MainActivity.onResume()
```

---

## Compatibility Notes

### `cmake/compat/global_nullptr_t.h`

Force-included in every C++ translation unit (via `-include`). Solves three issues:

1. **`nullptr_t` in global namespace** — newer libstdc++ puts it only in `std::`;
   ART uses it unqualified throughout.
2. **`strlcpy` redefinition** — glibc 2.38+ added `strlcpy`; ART's own shim would
   conflict. Defining `ANDROID_HOST_MUSL` (detected via `check_symbol_exists`) suppresses
   ART's version.
3. **Signal types** — ensures `_GNU_SOURCE` is defined before any system header so
   `siginfo_t` and `struct sigaction` are always available.

### `cmake/compat/com_android_art_flags.h`

Stub for ART's aconfig-generated feature flags. All flags return `false`:
`always_enable_profile_code`, `use_generational_cmc`, `fast_baseline_compiler`,
`virtual_thread_impl_v1`, `art_service_v3`, `executable_method_file_offsets`, `test`.

### Bundled zlib

`external/zlib` is built from source (not the system zlib) because ART's code defines
`ZLIB_CONST` which makes `z_stream.next_in` a `const Bytef*`. System zlib headers
without `ZLIB_CONST` cause const-assignment errors in `libziparchive`.

---

## Troubleshooting

### `Failed to dlopen libart.so`
```bash
export LD_LIBRARY_PATH=$(pwd)/cmake/build/lib:$LD_LIBRARY_PATH
```

### Build fails with template / C++ errors
Ensure you are using Clang, not GCC. Check with `clang++ --version`.

### Build is slow
Building on a VirtualBox shared folder or other network filesystem makes compilation very
slow due to high file-stat overhead. Copy the source tree to a local disk before building.

### Missing `unicode/char16ptr.h` on OHOS
This is handled automatically by `cmake/compat/icu/unicode/`. If it recurs, check that
`cmake/libjavacore/CMakeLists.txt` includes `../compat/icu` for `HOST_OHOS`.

### Duplicate symbol `BN_le2bn` on OHOS
`boringssl_compat.c` must not be compiled on OHOS (it is guarded by `if(NOT HOST_OHOS)`).
Check that `HOST_OHOS` is correctly set (it comes from `ohos.cmake` when
`CMAKE_SYSTEM_NAME=OHOS`).

---

## License

This build system is part of the Android Open Source Project and is licensed
under the Apache License, Version 2.0.
