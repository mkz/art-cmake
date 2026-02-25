# CMakeLists.txt - Standalone build for dalvikvm and libart.so
#
# This CMake project builds dalvikvm, libart.so, and all required dependencies
# without using the Android Soong build system.
#
# Usage:
#   mkdir build && cd build
#   cmake ../cmake -DCMAKE_BUILD_TYPE=Release
#   make -j$(nproc)
#
# Output:
#   build/bin/dalvikvm64    - The VM launcher
#   build/lib/libart.so     - The ART runtime library

cmake_minimum_required(VERSION 3.16)
project(art_standalone C CXX ASM)

set(CMAKE_C_STANDARD 11)
set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Root of the ART source tree (parent of cmake directory)
get_filename_component(ART_ROOT "${CMAKE_CURRENT_SOURCE_DIR}/../.." ABSOLUTE)

# Build type
if(NOT CMAKE_BUILD_TYPE)
    set(CMAKE_BUILD_TYPE "Release" CACHE STRING "Build type" FORCE)
endif()

# Options
option(BUILD_SHARED_LIBS "Build shared libraries" OFF)

# Compiler flags - be more permissive for compatibility.
# The ART Soong build uses -Werror, but for the standalone CMake build we disable
# warnings-as-errors since the host toolchain differs from Android's.
set(COMMON_WARN_FLAGS "-Wno-error -Wno-macro-redefined -Wno-sign-compare -Wno-sign-conversion -Wno-unused-function -Wno-unused-variable -Wno-unused-const-variable -Wno-deprecated-declarations -Wno-c99-designator")
set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -Wall -Wextra -fPIC ${COMMON_WARN_FLAGS}")
# Warning flags that differ between clang versions. The OHOS SDK ships clang-15
# which lacks -Wno-packed-non-pod and -Wno-vla-cxx-extension (added in clang-16).
if(CMAKE_SYSTEM_NAME STREQUAL "OHOS")
    set(PACKED_WARN_FLAG "-Wno-packed")
    set(VLA_WARN_FLAG "-Wno-vla-extension")
else()
    set(PACKED_WARN_FLAG "-Wno-packed-non-pod")
    set(VLA_WARN_FLAG "-Wno-vla-cxx-extension")
endif()
set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -Wall -Wextra -fPIC -stdlib=libc++ ${COMMON_WARN_FLAGS} -Wno-invalid-offsetof ${PACKED_WARN_FLAG} ${VLA_WARN_FLAG} -Wno-deprecated-enum-enum-conversion -Wno-deprecated-anon-enum-enum-conversion -Wno-align-mismatch -Wno-deprecated-copy")
# Use libc++ (LLVM) instead of libstdc++ (GCC) for ABI compatibility with
# Soong-built libraries (libopenjdkjvm.so, libjavacore.so, etc.)
# On OHOS, the toolchain handles libc++ linking automatically; only linker
# flags need to be skipped (CXX_FLAGS must include -stdlib=libc++ to avoid
# picking up host libstdc++ headers).
if(NOT CMAKE_SYSTEM_NAME STREQUAL "OHOS")
    set(CMAKE_EXE_LINKER_FLAGS "${CMAKE_EXE_LINKER_FLAGS} -stdlib=libc++")
    set(CMAKE_SHARED_LINKER_FLAGS "${CMAKE_SHARED_LINKER_FLAGS} -stdlib=libc++")
endif()

# Check if glibc provides strlcpy (glibc 2.38+)
include(CheckCSourceCompiles)
check_c_source_compiles("
    #include <string.h>
    int main() { char d[4]; strlcpy(d, \"hi\", 4); return 0; }
" HAVE_STRLCPY)
if(HAVE_STRLCPY)
    # Prevent ART's static strlcpy shim from conflicting with glibc's
    add_definitions(-DANDROID_HOST_MUSL)
endif()

# ART global defines matching Soong build system
add_definitions(
    # Default GC type (Soong default is CMC)
    -DART_DEFAULT_GC_TYPE_IS_CMC=1
    # Clang path for host stack dump support
    -DART_CLANG_PATH="/usr/bin/clang"
    # Image base address and relocation deltas (from build/soong/android/config.go)
    -DART_BASE_ADDRESS=0x70000000
    "-DART_BASE_ADDRESS_MIN_DELTA=(-0x1000000)"
    -DART_BASE_ADDRESS_MAX_DELTA=0x1000000
    # Read barrier configuration (Soong default: Baker read barriers)
    # This MUST match the build that produced the boot classpath JARs/images.
    -DART_USE_READ_BARRIER=1
    -DART_READ_BARRIER_TYPE_IS_BAKER=1
    # Thread Local Allocation Buffer (Soong default: enabled)
    -DART_USE_TLAB=1
    # Page size agnostic mode (Soong: always set for consistent object layout)
    -DART_PAGE_SIZE_AGNOSTIC=1
    # D8 desugaring (Soong default: enabled) - affects vtable entry counts
    # for classes like String (CharSequence lambda methods become direct)
    -DUSE_D8_DESUGAR=1
    # libart.so is loaded via dlopen() in standalone builds, so initial-exec
    # TLS model cannot be used (it requires static TLS allocation at startup).
    -DART_DLOPEN_LIBART=1
    # Enable all code generator backends
    -DART_ENABLE_CODEGEN_arm
    -DART_ENABLE_CODEGEN_arm64
    -DART_ENABLE_CODEGEN_riscv64
    -DART_ENABLE_CODEGEN_x86
    -DART_ENABLE_CODEGEN_x86_64
)
# Fix nullptr_t not in global namespace with newer libstdc++, ensure _GNU_SOURCE
# and signal types are available. Force-included before all other headers.
set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -include ${CMAKE_CURRENT_SOURCE_DIR}/compat/global_nullptr_t.h")
set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -include ${CMAKE_CURRENT_SOURCE_DIR}/compat/global_nullptr_t.h")

if(CMAKE_BUILD_TYPE STREQUAL "Debug")
    set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -g -O0")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -g -O0")
else()
    set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -O2 -DNDEBUG")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -O2 -DNDEBUG")
endif()

# Platform detection
if(CMAKE_SYSTEM_NAME STREQUAL "OHOS")
    set(HOST_OHOS TRUE)
    set(HOST_LINUX FALSE)
    include(${CMAKE_CURRENT_SOURCE_DIR}/ohos.cmake)
elseif(CMAKE_SYSTEM_NAME STREQUAL "Linux")
    set(HOST_LINUX TRUE)
    add_definitions(-D__linux__)
elseif(CMAKE_SYSTEM_NAME STREQUAL "Darwin")
    set(HOST_DARWIN TRUE)
    add_definitions(-D__APPLE__)
elseif(CMAKE_SYSTEM_NAME STREQUAL "Windows")
    set(HOST_WINDOWS TRUE)
    add_definitions(-D_WIN32)
endif()

# Output directories
set(CMAKE_ARCHIVE_OUTPUT_DIRECTORY ${CMAKE_BINARY_DIR}/lib)
set(CMAKE_LIBRARY_OUTPUT_DIRECTORY ${CMAKE_BINARY_DIR}/lib)
set(CMAKE_RUNTIME_OUTPUT_DIRECTORY ${CMAKE_BINARY_DIR}/bin)

# =============================================================================
# External Dependencies
# =============================================================================

# Use Android's bundled zlib (has ZLIB_CONST support)
set(ZLIB_ROOT "${ART_ROOT}/external/zlib")
add_library(z STATIC
    ${ZLIB_ROOT}/adler32.c
    ${ZLIB_ROOT}/compress.c
    ${ZLIB_ROOT}/crc32.c
    ${ZLIB_ROOT}/deflate.c
    ${ZLIB_ROOT}/gzclose.c
    ${ZLIB_ROOT}/gzlib.c
    ${ZLIB_ROOT}/gzread.c
    ${ZLIB_ROOT}/gzwrite.c
    ${ZLIB_ROOT}/infback.c
    ${ZLIB_ROOT}/inffast.c
    ${ZLIB_ROOT}/inflate.c
    ${ZLIB_ROOT}/inftrees.c
    ${ZLIB_ROOT}/trees.c
    ${ZLIB_ROOT}/uncompr.c
    ${ZLIB_ROOT}/zutil.c
)
target_include_directories(z PUBLIC ${ZLIB_ROOT})
target_compile_definitions(z PUBLIC ZLIB_CONST)
target_compile_options(z PRIVATE -Wno-unused-parameter -O2)

# Use Android's bundled lz4
set(LZ4_ROOT "${ART_ROOT}/external/lz4/lib")
add_library(lz4 STATIC
    ${LZ4_ROOT}/lz4.c
    ${LZ4_ROOT}/lz4hc.c
    ${LZ4_ROOT}/lz4frame.c
    ${LZ4_ROOT}/xxhash.c
)
target_include_directories(lz4 PUBLIC ${LZ4_ROOT})
target_compile_options(lz4 PRIVATE -Wno-unused-parameter -O2)

# Use Android's bundled LZMA/XZ SDK (build all .c files to avoid missing symbols)
set(LZMA_ROOT "${ART_ROOT}/external/lzma/C")
file(GLOB LZMA_SOURCES "${LZMA_ROOT}/*.c")
add_library(lzma STATIC ${LZMA_SOURCES})
target_include_directories(lzma PUBLIC ${LZMA_ROOT})
target_compile_options(lzma PRIVATE -Wno-unused-parameter -Wno-unused-variable -O2)
target_link_libraries(lzma PRIVATE pthread)

# Use Android's bundled fmtlib
set(FMTLIB_ROOT "${ART_ROOT}/external/fmtlib")
add_library(fmt STATIC
    ${FMTLIB_ROOT}/src/format.cc
    ${FMTLIB_ROOT}/src/os.cc
)
target_include_directories(fmt PUBLIC ${FMTLIB_ROOT}/include)
target_compile_options(fmt PRIVATE -Wno-unused-parameter -O2)
set_target_properties(fmt PROPERTIES CXX_STANDARD 20 CXX_STANDARD_REQUIRED ON)

# Use Android's bundled cpu_features (x86 Linux-kernel platforms including OHOS)
set(CPU_FEATURES_ROOT "${ART_ROOT}/external/cpu_features")
add_library(cpu_features STATIC
    ${CPU_FEATURES_ROOT}/src/filesystem.c
    ${CPU_FEATURES_ROOT}/src/hwcaps.c
    ${CPU_FEATURES_ROOT}/src/stack_line_reader.c
    ${CPU_FEATURES_ROOT}/src/string_view.c
    ${CPU_FEATURES_ROOT}/src/impl_x86_linux_or_android.c
)
target_include_directories(cpu_features PUBLIC ${CPU_FEATURES_ROOT}/include)
target_compile_definitions(cpu_features PRIVATE STACK_LINE_READER_BUFFER_SIZE=1024 HAVE_STRONG_GETAUXVAL)
target_compile_options(cpu_features PRIVATE -Wno-unused-parameter -O2)

# =============================================================================
# Include Sub-projects (order matters for dependencies)
# =============================================================================

# Base libraries (no ART dependencies)
add_subdirectory(liblog)
add_subdirectory(libbase)
add_subdirectory(libziparchive)

# VIXL assembler (no ART dependencies)
add_subdirectory(libvixl)

# ART base libraries
add_subdirectory(libartpalette)
add_subdirectory(libartbase)

# ART higher-level libraries
add_subdirectory(libdexfile)
add_subdirectory(libprofile)
add_subdirectory(libelffile)

# Stack unwinding library
add_subdirectory(libunwindstack)

# Signal chain library
add_subdirectory(libsigchain)

# JNI helper library
add_subdirectory(libnativehelper)

# Native bridge and native loader
add_subdirectory(libnativebridge)
add_subdirectory(libnativeloader)

# Core ART runtime and compiler
add_subdirectory(libart-runtime)
add_subdirectory(libart-compiler)

# Combined libart.so
add_subdirectory(libart)

# dalvikvm executable
add_subdirectory(dalvikvm)

# dex2oat - ahead-of-time compiler
add_subdirectory(dex2oat)

# JNI shared libraries (loaded by the runtime via dlopen)
#
# OHOS setup: create ICU imported targets that point to OHOS's unified libicu.so
# (which bundles both libicuuc and libicui18n into one library).  The individual
# find_package(ICU REQUIRED COMPONENTS uc i18n) calls in libjavacore and libopenjdk
# are guarded with if(NOT HOST_OHOS) so they don't run when these targets exist.
if(HOST_OHOS)
    # libicu.so in the OHOS sysroot is a link-time stub; the full library lives on device.
    find_library(OHOS_ICU_LIB icu REQUIRED)
    if(NOT OHOS_ICU_LIB)
        message(FATAL_ERROR "Could not find libicu.so in OHOS sysroot")
    endif()

    # ICU::uc and ICU::i18n are link-only targets pointing to the device's libicu.so.
    # The C++ ICU headers (char16ptr.h etc.) are added directly in libjavacore and
    # libopenjdk via if(EXISTS ...) so they don't depend on CMake find-cache state.
    if(NOT TARGET ICU::uc)
        add_library(ICU::uc INTERFACE IMPORTED)
        target_link_libraries(ICU::uc INTERFACE ${OHOS_ICU_LIB})
        target_include_directories(ICU::uc INTERFACE ${CMAKE_SYSROOT}/usr/include)
    endif()
    if(NOT TARGET ICU::i18n)
        add_library(ICU::i18n INTERFACE IMPORTED)
        target_link_libraries(ICU::i18n INTERFACE ${OHOS_ICU_LIB})
    endif()
    set(ICU_FOUND TRUE)

    # BoringSSL crypto — provides BN (BigInteger) for libjavacore on OHOS.
    # On Linux the system libcrypto (OpenSSL) is used instead.
    add_subdirectory(libboringssl)
endif()

add_subdirectory(libexpat)
add_subdirectory(libfdlibm)
add_subdirectory(libandroidio)
add_subdirectory(libopenjdkjvm)
add_subdirectory(libjavacore)
add_subdirectory(libopenjdk)

# =============================================================================
# Summary
# =============================================================================

message(STATUS "")
message(STATUS "ART standalone build configuration:")
message(STATUS "  ART_ROOT:         ${ART_ROOT}")
message(STATUS "  CMAKE_BUILD_TYPE: ${CMAKE_BUILD_TYPE}")
message(STATUS "  Host platform:    ${CMAKE_SYSTEM_NAME}")
message(STATUS "  Host arch:        ${CMAKE_SYSTEM_PROCESSOR}")
message(STATUS "")
message(STATUS "Libraries to build:")
message(STATUS "  - liblog (logging)")
message(STATUS "  - libvixl (ARM assembler)")
message(STATUS "  - libartpalette (platform abstraction)")
message(STATUS "  - libartbase (base utilities)")
message(STATUS "  - libdexfile (DEX file handling)")
message(STATUS "  - libprofile (profiling)")
message(STATUS "  - libelffile (ELF file handling)")
message(STATUS "  - libsigchain (signal handling)")
message(STATUS "  - libnativehelper (JNI helpers)")
message(STATUS "  - libart-runtime (ART runtime)")
message(STATUS "  - libart-compiler (ART compiler)")
message(STATUS "  - libart.so (combined)")
message(STATUS "")
message(STATUS "JNI libraries:")
message(STATUS "  - libopenjdkjvm.so (JVM interface bridge)")
message(STATUS "  - libandroidio.so (async close monitor)")
message(STATUS "  - libjavacore.so (core JNI methods)")
message(STATUS "  - libopenjdk.so (OpenJDK native methods)")
message(STATUS "")
message(STATUS "Executables:")
message(STATUS "  - dalvikvm64")
message(STATUS "  - dex2oat")
message(STATUS "")
