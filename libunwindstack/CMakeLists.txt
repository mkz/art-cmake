# libunwindstack - Stack unwinding library
#
# Provides stack unwinding support used by ART for backtraces and signal handling.

set(UNWINDSTACK_ROOT "${ART_ROOT}/system/unwinding/libunwindstack")
set(PROCINFO_ROOT "${ART_ROOT}/system/libprocinfo")
set(ZSTD_ROOT "${ART_ROOT}/external/zstd")

# Build zstd (needed by ElfInterface for zstd-compressed debug sections)
file(GLOB ZSTD_COMMON_SOURCES "${ZSTD_ROOT}/lib/common/*.c")
file(GLOB ZSTD_DECOMPRESS_SOURCES "${ZSTD_ROOT}/lib/decompress/*.c")
file(GLOB ZSTD_COMPRESS_SOURCES "${ZSTD_ROOT}/lib/compress/*.c")
# x86_64 assembly for fast Huffman decoding
set(ZSTD_ASM_SOURCES "${ZSTD_ROOT}/lib/decompress/huf_decompress_amd64.S")
add_library(zstd STATIC
    ${ZSTD_COMMON_SOURCES}
    ${ZSTD_DECOMPRESS_SOURCES}
    ${ZSTD_COMPRESS_SOURCES}
    ${ZSTD_ASM_SOURCES}
)
target_include_directories(zstd PUBLIC ${ZSTD_ROOT}/lib)
target_compile_options(zstd PRIVATE -Wno-unused-parameter -O2)

# libprocinfo (just one source file)
add_library(procinfo STATIC ${PROCINFO_ROOT}/process.cpp)
target_include_directories(procinfo PUBLIC ${PROCINFO_ROOT}/include)
target_link_libraries(procinfo PUBLIC base)

# libunwindstack sources (from Android.bp libunwindstack_common_src_files)
set(UNWINDSTACK_SOURCES
    ${UNWINDSTACK_ROOT}/AndroidUnwinder.cpp
    ${UNWINDSTACK_ROOT}/ArmExidx.cpp
    ${UNWINDSTACK_ROOT}/DexFiles.cpp
    ${UNWINDSTACK_ROOT}/DwarfCfa.cpp
    ${UNWINDSTACK_ROOT}/DwarfEhFrameWithHdr.cpp
    ${UNWINDSTACK_ROOT}/DwarfMemory.cpp
    ${UNWINDSTACK_ROOT}/DwarfOp.cpp
    ${UNWINDSTACK_ROOT}/DwarfSection.cpp
    ${UNWINDSTACK_ROOT}/Elf.cpp
    ${UNWINDSTACK_ROOT}/ElfInterface.cpp
    ${UNWINDSTACK_ROOT}/ElfInterfaceArm.cpp
    ${UNWINDSTACK_ROOT}/Global.cpp
    ${UNWINDSTACK_ROOT}/JitDebug.cpp
    ${UNWINDSTACK_ROOT}/MapInfo.cpp
    ${UNWINDSTACK_ROOT}/Maps.cpp
    ${UNWINDSTACK_ROOT}/Memory.cpp
    ${UNWINDSTACK_ROOT}/MemoryMte.cpp
    ${UNWINDSTACK_ROOT}/MemoryXz.cpp
    ${UNWINDSTACK_ROOT}/Regs.cpp
    ${UNWINDSTACK_ROOT}/RegsArm.cpp
    ${UNWINDSTACK_ROOT}/RegsArm64.cpp
    ${UNWINDSTACK_ROOT}/RegsX86.cpp
    ${UNWINDSTACK_ROOT}/RegsX86_64.cpp
    ${UNWINDSTACK_ROOT}/RegsRiscv64.cpp
    ${UNWINDSTACK_ROOT}/Symbols.cpp
    ${UNWINDSTACK_ROOT}/ThreadEntry.cpp
    ${UNWINDSTACK_ROOT}/ThreadUnwinder.cpp
    ${UNWINDSTACK_ROOT}/Unwinder.cpp
    # Host (non-Android) uses LogStdout instead of LogAndroid
    ${UNWINDSTACK_ROOT}/LogStdout.cpp
)

# Stub for rustc_demangle (the Rust crate isn't available in our build)
# Demangle.cpp calls rustc_demangle() for Rust symbol demangling.
file(WRITE ${CMAKE_CURRENT_BINARY_DIR}/rustc_demangle_stub.c
"#include <stddef.h>
/* Stub: rustc_demangle is not available in the standalone CMake build. */
char* rustc_demangle(const char* mangled, char* out, size_t* len, int* status) {
    (void)mangled; (void)out; (void)len; (void)status;
    return 0;
}
")
list(APPEND UNWINDSTACK_SOURCES
    ${UNWINDSTACK_ROOT}/AsmGetRegsX86_64.S
    ${UNWINDSTACK_ROOT}/Demangle.cpp
    ${CMAKE_CURRENT_BINARY_DIR}/rustc_demangle_stub.c
)

add_library(unwindstack STATIC ${UNWINDSTACK_SOURCES})
target_include_directories(unwindstack
    PUBLIC
        ${UNWINDSTACK_ROOT}/include
    PRIVATE
        ${UNWINDSTACK_ROOT}
        ${ART_ROOT}/external/lzma/C  # For MemoryXz lzma headers
        ${ART_ROOT}/external/rust/android-crates-io/crates/rustc-demangle-capi/include  # For rustc_demangle.h
)
target_link_libraries(unwindstack
    PUBLIC
        base
        log
        procinfo
        zstd
        ${CMAKE_DL_LIBS}
        pthread
)

# Find system lzma for MemoryXz
find_package(LibLZMA QUIET)
if(LIBLZMA_FOUND)
    target_link_libraries(unwindstack PUBLIC ${LIBLZMA_LIBRARIES})
    target_include_directories(unwindstack PRIVATE ${LIBLZMA_INCLUDE_DIRS})
endif()

target_compile_options(unwindstack PRIVATE
    -Wno-unused-parameter
    -Wno-unused-variable
    $<$<VERSION_GREATER_EQUAL:$<CXX_COMPILER_VERSION>,16.0>:-Wno-missing-designated-field-initializers>
    -fno-c++-static-destructors
)
