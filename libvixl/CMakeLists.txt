# libvixl - ARM/ARM64 Assembler Library
#
# VIXL provides assembler, disassembler, and simulator for ARM architectures.
# Used by the ART compiler for code generation on ARM and ARM64.

set(VIXL_ROOT "${ART_ROOT}/external/vixl")

# VIXL Core sources (architecture-independent)
set(VIXL_CORE_SOURCES
    ${VIXL_ROOT}/src/code-buffer-vixl.cc
    ${VIXL_ROOT}/src/compiler-intrinsics-vixl.cc
    ${VIXL_ROOT}/src/cpu-features.cc
    ${VIXL_ROOT}/src/utils-vixl.cc
)

# AArch32 (ARM 32-bit) sources
set(VIXL_ARM_SOURCES
    ${VIXL_ROOT}/src/aarch32/assembler-aarch32.cc
    ${VIXL_ROOT}/src/aarch32/constants-aarch32.cc
    ${VIXL_ROOT}/src/aarch32/disasm-aarch32.cc
    ${VIXL_ROOT}/src/aarch32/instructions-aarch32.cc
    ${VIXL_ROOT}/src/aarch32/location-aarch32.cc
    ${VIXL_ROOT}/src/aarch32/macro-assembler-aarch32.cc
    ${VIXL_ROOT}/src/aarch32/operands-aarch32.cc
)

# AArch64 (ARM 64-bit) sources
set(VIXL_ARM64_SOURCES
    ${VIXL_ROOT}/src/aarch64/assembler-aarch64.cc
    ${VIXL_ROOT}/src/aarch64/assembler-sve-aarch64.cc
    ${VIXL_ROOT}/src/aarch64/cpu-aarch64.cc
    ${VIXL_ROOT}/src/aarch64/cpu-features-auditor-aarch64.cc
    ${VIXL_ROOT}/src/aarch64/decoder-aarch64.cc
    ${VIXL_ROOT}/src/aarch64/disasm-aarch64.cc
    ${VIXL_ROOT}/src/aarch64/instructions-aarch64.cc
    ${VIXL_ROOT}/src/aarch64/logic-aarch64.cc
    ${VIXL_ROOT}/src/aarch64/macro-assembler-aarch64.cc
    ${VIXL_ROOT}/src/aarch64/macro-assembler-sve-aarch64.cc
    ${VIXL_ROOT}/src/aarch64/operands-aarch64.cc
    ${VIXL_ROOT}/src/aarch64/pointer-auth-aarch64.cc
    ${VIXL_ROOT}/src/aarch64/registers-aarch64.cc
)

# Combine all sources
set(VIXL_SOURCES
    ${VIXL_CORE_SOURCES}
    ${VIXL_ARM_SOURCES}
    ${VIXL_ARM64_SOURCES}
)

# Create libvixl static library
add_library(vixl STATIC ${VIXL_SOURCES})

target_include_directories(vixl
    PUBLIC
        ${VIXL_ROOT}/src
)

target_compile_definitions(vixl
    PUBLIC
        VIXL_CODE_BUFFER_MALLOC
        VIXL_INCLUDE_TARGET_T32
        VIXL_INCLUDE_TARGET_A64
    PRIVATE
        VIXL_GENERATE_SIMULATOR_INSTRUCTIONS_VALUE=0
)

target_compile_options(vixl
    PRIVATE
        -Wno-sign-compare
        -Wno-unused-parameter
        -Wno-implicit-fallthrough
        -Wno-unknown-pragmas
        -Wno-deprecated-enum-enum-conversion
        $<$<VERSION_GREATER_EQUAL:$<CXX_COMPILER_VERSION>,16.0>:-Wno-deprecated-literal-operator>
        -fvisibility=hidden
)

# C++17 required
set_target_properties(vixl PROPERTIES
    CXX_STANDARD 20
    CXX_STANDARD_REQUIRED ON
)
