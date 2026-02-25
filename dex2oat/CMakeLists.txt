# dex2oat - Ahead-of-time compiler for DEX bytecode
#
# Compiles DEX files to native OAT files. Used for creating boot images
# and pre-compiling apps.

set(DEX2OAT_ROOT "${ART_ROOT}/art/dex2oat")

# =============================================================================
# Static library: art-dex2oat
# =============================================================================

set(LIBART_DEX2OAT_SOURCES
    # Core sources
    ${DEX2OAT_ROOT}/aot_class_linker.cc
    ${DEX2OAT_ROOT}/dex/quick_compiler_callbacks.cc
    ${DEX2OAT_ROOT}/dex/verification_results.cc
    ${DEX2OAT_ROOT}/driver/compiled_method.cc
    ${DEX2OAT_ROOT}/driver/compiled_method_storage.cc
    ${DEX2OAT_ROOT}/driver/compiler_driver.cc
    ${DEX2OAT_ROOT}/interpreter/interpreter_switch_impl1.cc
    ${DEX2OAT_ROOT}/linker/code_info_table_deduper.cc
    ${DEX2OAT_ROOT}/linker/elf_writer_quick.cc
    ${DEX2OAT_ROOT}/linker/image_writer.cc
    ${DEX2OAT_ROOT}/linker/multi_oat_relative_patcher.cc
    ${DEX2OAT_ROOT}/linker/oat_writer.cc
    ${DEX2OAT_ROOT}/linker/relative_patcher.cc
    ${DEX2OAT_ROOT}/sdk_checker.cc
    ${DEX2OAT_ROOT}/transaction.cc
    ${DEX2OAT_ROOT}/utils/swap_space.cc

    # Architecture-specific relative patchers (all enabled)
    ${DEX2OAT_ROOT}/linker/arm/relative_patcher_arm_base.cc
    ${DEX2OAT_ROOT}/linker/arm/relative_patcher_thumb2.cc
    ${DEX2OAT_ROOT}/linker/arm64/relative_patcher_arm64.cc
    ${DEX2OAT_ROOT}/linker/riscv64/relative_patcher_riscv64.cc
    ${DEX2OAT_ROOT}/linker/x86/relative_patcher_x86.cc
    ${DEX2OAT_ROOT}/linker/x86/relative_patcher_x86_base.cc
    ${DEX2OAT_ROOT}/linker/x86_64/relative_patcher_x86_64.cc
)

# =============================================================================
# Generate operator<< for enums (same pattern as libart-compiler)
# =============================================================================

set(GENERATE_OPERATOR_OUT "${ART_ROOT}/art/tools/generate_operator_out.py")
set(DEX2OAT_OPERATOR_OUT_DIR "${CMAKE_CURRENT_BINARY_DIR}/operator_out")
file(MAKE_DIRECTORY ${DEX2OAT_OPERATOR_OUT_DIR})

set(DEX2OAT_OPERATOR_HEADERS
    linker/image_writer.h
)

set(DEX2OAT_OPERATOR_OUT_SOURCES)
foreach(header ${DEX2OAT_OPERATOR_HEADERS})
    string(REPLACE "/" "_" out_name "${header}")
    string(REPLACE ".h" ".operator_out.cc" out_name "${out_name}")
    set(out_file "${DEX2OAT_OPERATOR_OUT_DIR}/${out_name}")
    add_custom_command(
        OUTPUT ${out_file}
        COMMAND python3 ${GENERATE_OPERATOR_OUT} ${DEX2OAT_ROOT} ${DEX2OAT_ROOT}/${header} > ${out_file}
        DEPENDS ${DEX2OAT_ROOT}/${header} ${GENERATE_OPERATOR_OUT}
        COMMENT "Generating operator<< for dex2oat/${header}"
    )
    list(APPEND DEX2OAT_OPERATOR_OUT_SOURCES ${out_file})
endforeach()

add_custom_target(generate_dex2oat_operator_out DEPENDS ${DEX2OAT_OPERATOR_OUT_SOURCES})
list(APPEND LIBART_DEX2OAT_SOURCES ${DEX2OAT_OPERATOR_OUT_SOURCES})

# =============================================================================
# Create static library
# =============================================================================

add_library(art-dex2oat STATIC ${LIBART_DEX2OAT_SOURCES})
add_dependencies(art-dex2oat generate_dex2oat_operator_out)

target_include_directories(art-dex2oat
    PUBLIC
        ${DEX2OAT_ROOT}
        ${ART_ROOT}/art
    PRIVATE
        ${ART_ROOT}/art/runtime
        ${ART_ROOT}/art/compiler
        ${ART_ROOT}/art/cmdline
        ${ART_ROOT}/libnativehelper/include_jni
        ${ART_ROOT}/external/dlmalloc
        ${ART_ROOT}/external/lz4/lib
        ${CMAKE_BINARY_DIR}/libart-runtime
        ${ART_ROOT}/art/tools/cpp-define-generator
        ${CMAKE_SOURCE_DIR}/compat
)

target_link_libraries(art-dex2oat
    PUBLIC
        art-compiler
        artbase
        dexfile
        profile
        elffile
    PRIVATE
        base
        log
        lz4
        z
)

# libcrypto (OpenSSL) is used for SHA-1 build ID computation; not available on OHOS
if(NOT HOST_OHOS)
    target_link_libraries(art-dex2oat PRIVATE crypto)
else()
    target_compile_definitions(art-dex2oat PRIVATE ART_NO_OPENSSL)
endif()

target_compile_options(art-dex2oat
    PRIVATE
        -Wno-unused-parameter
        -Wno-sign-compare
        -Wno-unknown-pragmas
        -Wno-attributes
        -Wno-comment
        -Wno-missing-field-initializers
        -Wno-unused-variable
        -fno-strict-aliasing
)

set_target_properties(art-dex2oat PROPERTIES
    CXX_STANDARD 20
    CXX_STANDARD_REQUIRED ON
)

# =============================================================================
# dex2oat executable
# =============================================================================

add_executable(dex2oat
    ${DEX2OAT_ROOT}/dex2oat.cc
    ${DEX2OAT_ROOT}/dex2oat_options.cc
)

target_include_directories(dex2oat
    PRIVATE
        ${DEX2OAT_ROOT}
        ${ART_ROOT}/art
        ${ART_ROOT}/art/runtime
        ${ART_ROOT}/art/compiler
        ${ART_ROOT}/art/cmdline
        ${ART_ROOT}/libnativehelper/include_jni
        ${ART_ROOT}/external/dlmalloc
        ${ART_ROOT}/external/lz4/lib
        ${CMAKE_BINARY_DIR}/libart-runtime
        ${ART_ROOT}/art/tools/cpp-define-generator
        ${CMAKE_SOURCE_DIR}/compat
)

target_link_libraries(dex2oat
    PRIVATE
        art-dex2oat
        art-runtime
        art-compiler
        artbase
        dexfile
        profile
        elffile
        artpalette
        unwindstack
        vixl
        sigchain
        nativebridge
        nativeloader
        nativehelper
        base
        log
        procinfo
        lzma
        zstd
        fmt
        cpu_features
        lz4
        z
        pthread
        ${CMAKE_DL_LIBS}
)

target_compile_options(dex2oat
    PRIVATE
        -Wno-unused-parameter
        -Wno-unknown-pragmas
        -Wno-attributes
        -Wno-comment
)

# Link static libraries with --whole-archive so all symbols are available
# (matches how libart.so is linked, but produces a static binary)
if(HOST_LINUX OR HOST_OHOS)
    target_link_options(dex2oat
        PRIVATE
            -Wl,--whole-archive
            $<TARGET_FILE:art-dex2oat>
            $<TARGET_FILE:art-runtime>
            $<TARGET_FILE:art-compiler>
            $<TARGET_FILE:artbase>
            $<TARGET_FILE:dexfile>
            $<TARGET_FILE:profile>
            $<TARGET_FILE:elffile>
            $<TARGET_FILE:artpalette>
            $<TARGET_FILE:unwindstack>
            $<TARGET_FILE:vixl>
            $<TARGET_FILE:sigchain>
            $<TARGET_FILE:nativebridge>
            $<TARGET_FILE:nativeloader>
            -Wl,--no-whole-archive
            -Wl,--export-dynamic
            -pthread
    )
endif()

if(HOST_DARWIN)
    target_link_options(dex2oat
        PRIVATE
            -pthread
    )
endif()

set_target_properties(dex2oat PROPERTIES
    OUTPUT_NAME "dex2oat"
)

install(TARGETS dex2oat
    RUNTIME DESTINATION bin
)
