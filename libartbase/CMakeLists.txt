# libartbase - ART Base Utilities Library
#
# Provides base utilities for ART including memory management, file operations,
# instruction set handling, and other infrastructure.

set(LIBARTBASE_ROOT "${ART_ROOT}/art/libartbase")

# Core source files
set(LIBARTBASE_SOURCES
    ${ART_ROOT}/external/tinyxml2/tinyxml2.cpp
    ${LIBARTBASE_ROOT}/arch/instruction_set.cc
    ${LIBARTBASE_ROOT}/base/allocator.cc
    ${LIBARTBASE_ROOT}/base/arena_allocator.cc
    ${LIBARTBASE_ROOT}/base/arena_bit_vector.cc
    ${LIBARTBASE_ROOT}/base/bit_vector.cc
    ${LIBARTBASE_ROOT}/base/compiler_filter.cc
    ${LIBARTBASE_ROOT}/base/file_magic.cc
    ${LIBARTBASE_ROOT}/base/file_utils.cc
    ${LIBARTBASE_ROOT}/base/flags.cc
    ${LIBARTBASE_ROOT}/base/hex_dump.cc
    ${LIBARTBASE_ROOT}/base/logging.cc
    ${LIBARTBASE_ROOT}/base/malloc_arena_pool.cc
    ${LIBARTBASE_ROOT}/base/membarrier.cc
    ${LIBARTBASE_ROOT}/base/memfd.cc
    ${LIBARTBASE_ROOT}/base/memory_region.cc
    ${LIBARTBASE_ROOT}/base/mem_map.cc
    ${LIBARTBASE_ROOT}/base/metrics/metrics_common.cc
    ${LIBARTBASE_ROOT}/base/os_linux.cc
    ${LIBARTBASE_ROOT}/base/pointer_size.cc
    ${LIBARTBASE_ROOT}/base/runtime_debug.cc
    ${LIBARTBASE_ROOT}/base/scoped_arena_allocator.cc
    ${LIBARTBASE_ROOT}/base/scoped_flock.cc
    ${LIBARTBASE_ROOT}/base/socket_peer_is_trusted.cc
    ${LIBARTBASE_ROOT}/base/time_utils.cc
    ${LIBARTBASE_ROOT}/base/unix_file/fd_file.cc
    ${LIBARTBASE_ROOT}/base/unix_file/random_access_file_utils.cc
    ${LIBARTBASE_ROOT}/base/utils.cc
    ${LIBARTBASE_ROOT}/base/zip_archive.cc
)

# Unix-specific sources (Linux, OHOS, Darwin)
if(HOST_LINUX OR HOST_OHOS OR HOST_DARWIN)
    list(APPEND LIBARTBASE_SOURCES
        ${LIBARTBASE_ROOT}/base/globals_unix.cc
        ${LIBARTBASE_ROOT}/base/mem_map_unix.cc
    )
endif()

# Windows-specific sources
if(HOST_WINDOWS)
    list(APPEND LIBARTBASE_SOURCES
        ${LIBARTBASE_ROOT}/base/mem_map_windows.cc
    )
endif()

# =============================================================================
# Generate operator<< implementations for enums (art_libartbase_operator_srcs)
# =============================================================================

set(GENERATE_OPERATOR_OUT "${ART_ROOT}/art/tools/generate_operator_out.py")
set(ARTBASE_OPERATOR_OUT_DIR "${CMAKE_CURRENT_BINARY_DIR}/operator_out")
file(MAKE_DIRECTORY ${ARTBASE_OPERATOR_OUT_DIR})

set(ARTBASE_OPERATOR_HEADERS
    arch/instruction_set.h
    base/allocator.h
    base/unix_file/fd_file.h
)

foreach(header ${ARTBASE_OPERATOR_HEADERS})
    string(REPLACE "/" "_" out_name "${header}")
    string(REPLACE ".h" ".operator_out.cc" out_name "${out_name}")
    set(out_file "${ARTBASE_OPERATOR_OUT_DIR}/${out_name}")
    add_custom_command(
        OUTPUT ${out_file}
        COMMAND python3 ${GENERATE_OPERATOR_OUT} ${LIBARTBASE_ROOT} ${LIBARTBASE_ROOT}/${header} > ${out_file}
        DEPENDS ${LIBARTBASE_ROOT}/${header} ${GENERATE_OPERATOR_OUT}
        COMMENT "Generating operator<< for artbase/${header}"
    )
    list(APPEND LIBARTBASE_SOURCES ${out_file})
endforeach()

# Create libartbase static library
add_library(artbase STATIC ${LIBARTBASE_SOURCES})

target_include_directories(artbase
    PUBLIC
        ${LIBARTBASE_ROOT}
        ${ART_ROOT}/art  # For art/libartbase includes
        ${ART_ROOT}/libnativehelper/include_jni  # For jni.h
        ${ART_ROOT}/external/tinyxml2  # For tinyxml2.h
)

target_link_libraries(artbase
    PUBLIC
        base
        log
        artpalette
        ziparchive
        z
)

# Linux-specific libraries (libcap not available on OHOS)
if(HOST_LINUX AND NOT HOST_OHOS)
    find_library(CAP_LIB cap)
    if(CAP_LIB)
        target_link_libraries(artbase PUBLIC ${CAP_LIB})
    endif()
endif()

target_compile_definitions(artbase
    PUBLIC
        ART_STATIC_LIBARTBASE
        ART_DEFAULT_COMPACT_DEX_LEVEL=fast
        # Stack overflow gap values for host builds
        ART_STACK_OVERFLOW_GAP_arm=8192
        ART_STACK_OVERFLOW_GAP_arm64=8192
        ART_STACK_OVERFLOW_GAP_riscv64=8192
        ART_STACK_OVERFLOW_GAP_x86=8192
        ART_STACK_OVERFLOW_GAP_x86_64=8192
        # Frame size limit for host builds
        ART_FRAME_SIZE_LIMIT=1744
)

target_compile_options(artbase
    PRIVATE
        -Wno-unused-parameter
        -Wno-sign-compare
        -Wno-unknown-pragmas
        -Wno-attributes
)

# C++17 required
set_target_properties(artbase PROPERTIES
    CXX_STANDARD 20
    CXX_STANDARD_REQUIRED ON
)

# Header-only interface for code that only needs headers
add_library(artbase_headers INTERFACE)
target_include_directories(artbase_headers
    INTERFACE
        ${LIBARTBASE_ROOT}
        ${ART_ROOT}/art
        ${ART_ROOT}/libnativehelper/include_jni
        ${ART_ROOT}/external/tinyxml2
)
