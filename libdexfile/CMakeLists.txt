# libdexfile - DEX File Handling Library
#
# Provides DEX file loading, parsing, and verification functionality.

set(LIBDEXFILE_ROOT "${ART_ROOT}/art/libdexfile")

# Core DEX file sources
set(LIBDEXFILE_SOURCES
    ${LIBDEXFILE_ROOT}/dex/art_dex_file_loader.cc
    ${LIBDEXFILE_ROOT}/dex/compact_dex_file.cc
    ${LIBDEXFILE_ROOT}/dex/compact_offset_table.cc
    ${LIBDEXFILE_ROOT}/dex/descriptors_names.cc
    ${LIBDEXFILE_ROOT}/dex/dex_file.cc
    ${LIBDEXFILE_ROOT}/dex/dex_file_exception_helpers.cc
    ${LIBDEXFILE_ROOT}/dex/dex_file_layout.cc
    ${LIBDEXFILE_ROOT}/dex/dex_file_loader.cc
    ${LIBDEXFILE_ROOT}/dex/dex_file_tracking_registrar.cc
    ${LIBDEXFILE_ROOT}/dex/dex_file_verifier.cc
    ${LIBDEXFILE_ROOT}/dex/dex_instruction.cc
    ${LIBDEXFILE_ROOT}/dex/modifiers.cc
    ${LIBDEXFILE_ROOT}/dex/primitive.cc
    ${LIBDEXFILE_ROOT}/dex/signature.cc
    ${LIBDEXFILE_ROOT}/dex/standard_dex_file.cc
    ${LIBDEXFILE_ROOT}/dex/type_lookup_table.cc
    ${LIBDEXFILE_ROOT}/dex/utf.cc
)

# External DEX file support
set(LIBDEXFILE_EXTERNAL_SOURCES
    ${LIBDEXFILE_ROOT}/external/dex_file_ext.cc
)

# Create libdexfile static library
add_library(dexfile STATIC
    ${LIBDEXFILE_SOURCES}
    ${LIBDEXFILE_EXTERNAL_SOURCES}
)

target_include_directories(dexfile
    PUBLIC
        ${LIBDEXFILE_ROOT}
        ${LIBDEXFILE_ROOT}/external/include  # For art_api/dex_file_external.h
        ${ART_ROOT}/art
    PRIVATE
        ${LIBDEXFILE_ROOT}/external
)

target_link_libraries(dexfile
    PUBLIC
        artbase
        base_headers
        log
        z
)

target_compile_definitions(dexfile
    PRIVATE
        STATIC_LIB
)

target_compile_options(dexfile
    PRIVATE
        -Wno-unused-parameter
        -Wno-sign-compare
        -Wno-unknown-pragmas
)

# C++17 required
set_target_properties(dexfile PROPERTIES
    CXX_STANDARD 20
    CXX_STANDARD_REQUIRED ON
)

# =============================================================================
# Generate operator<< implementations for enums (dexfile_operator_srcs)
# =============================================================================

set(GENERATE_OPERATOR_OUT "${ART_ROOT}/art/tools/generate_operator_out.py")
set(DEXFILE_OPERATOR_OUT_DIR "${CMAKE_CURRENT_BINARY_DIR}/operator_out")
file(MAKE_DIRECTORY ${DEXFILE_OPERATOR_OUT_DIR})

set(DEXFILE_OPERATOR_HEADERS
    dex/dex_file.h
    dex/dex_file_layout.h
    dex/dex_instruction.h
    dex/dex_instruction_utils.h
    dex/invoke_type.h
)

# Helper script: prepends #include <cstdint> and writes to output file
file(WRITE ${DEXFILE_OPERATOR_OUT_DIR}/gen_operator_out.sh
"#!/bin/sh
OUT=\"$1\"; shift
{ echo '#include <cstdint>'; python3 \"$@\"; } > \"$OUT\"
")

set(DEXFILE_OPERATOR_OUT_SOURCES)
foreach(header ${DEXFILE_OPERATOR_HEADERS})
    string(REPLACE "/" "_" out_name "${header}")
    string(REPLACE ".h" ".operator_out.cc" out_name "${out_name}")
    set(out_file "${DEXFILE_OPERATOR_OUT_DIR}/${out_name}")
    add_custom_command(
        OUTPUT ${out_file}
        COMMAND sh ${DEXFILE_OPERATOR_OUT_DIR}/gen_operator_out.sh ${out_file} ${GENERATE_OPERATOR_OUT} ${LIBDEXFILE_ROOT} ${LIBDEXFILE_ROOT}/${header}
        DEPENDS ${LIBDEXFILE_ROOT}/${header} ${GENERATE_OPERATOR_OUT}
        COMMENT "Generating operator<< for dexfile/${header}"
    )
    list(APPEND DEXFILE_OPERATOR_OUT_SOURCES ${out_file})
endforeach()

target_sources(dexfile PRIVATE ${DEXFILE_OPERATOR_OUT_SOURCES})

# Header-only interface
add_library(dexfile_headers INTERFACE)
target_include_directories(dexfile_headers
    INTERFACE
        ${LIBDEXFILE_ROOT}
        ${ART_ROOT}/art
)
