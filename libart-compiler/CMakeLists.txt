# libart-compiler - ART Compiler Library
#
# Provides the optimizing compiler and JIT compilation support for ART.

set(COMPILER_ROOT "${ART_ROOT}/art/compiler")

# =============================================================================
# Core Compiler Sources
# =============================================================================

set(COMPILER_CORE_SOURCES
    ${COMPILER_ROOT}/compiler.cc
    ${COMPILER_ROOT}/dex/inline_method_analyser.cc
    ${COMPILER_ROOT}/driver/compiler_options.cc
    ${COMPILER_ROOT}/driver/dex_compilation_unit.cc
    ${COMPILER_ROOT}/trampolines/trampoline_compiler.cc
)

# Debug/Dwarf sources
set(COMPILER_DEBUG_SOURCES
    ${COMPILER_ROOT}/debug/elf_debug_writer.cc
)

# JIT sources
set(COMPILER_JIT_SOURCES
    ${COMPILER_ROOT}/jit/jit_compiler.cc
    ${COMPILER_ROOT}/jit/jit_logger.cc
)

# JNI compiler sources
set(COMPILER_JNI_SOURCES
    ${COMPILER_ROOT}/jni/quick/calling_convention.cc
    ${COMPILER_ROOT}/jni/quick/jni_compiler.cc
)

# Utility sources
set(COMPILER_UTILS_SOURCES
    ${COMPILER_ROOT}/utils/assembler.cc
    ${COMPILER_ROOT}/utils/jni_macro_assembler.cc
)

# =============================================================================
# Optimizing Compiler Core Sources
# =============================================================================

set(COMPILER_OPTIMIZING_SOURCES
    ${COMPILER_ROOT}/optimizing/block_builder.cc
    ${COMPILER_ROOT}/optimizing/block_namer.cc
    ${COMPILER_ROOT}/optimizing/bounds_check_elimination.cc
    ${COMPILER_ROOT}/optimizing/builder.cc
    ${COMPILER_ROOT}/optimizing/cha_guard_optimization.cc
    ${COMPILER_ROOT}/optimizing/code_generation_data.cc
    ${COMPILER_ROOT}/optimizing/code_generator.cc
    ${COMPILER_ROOT}/optimizing/code_generator_utils.cc
    ${COMPILER_ROOT}/optimizing/code_sinking.cc
    ${COMPILER_ROOT}/optimizing/constant_folding.cc
    ${COMPILER_ROOT}/optimizing/constructor_fence_redundancy_elimination.cc
    ${COMPILER_ROOT}/optimizing/control_flow_simplifier.cc
    ${COMPILER_ROOT}/optimizing/data_type.cc
    ${COMPILER_ROOT}/optimizing/dead_code_elimination.cc
    ${COMPILER_ROOT}/optimizing/escape.cc
    ${COMPILER_ROOT}/optimizing/graph_checker.cc
    ${COMPILER_ROOT}/optimizing/graph_visualizer.cc
    ${COMPILER_ROOT}/optimizing/gvn.cc
    ${COMPILER_ROOT}/optimizing/handle_cache.cc
    ${COMPILER_ROOT}/optimizing/induction_var_analysis.cc
    ${COMPILER_ROOT}/optimizing/induction_var_range.cc
    ${COMPILER_ROOT}/optimizing/inliner.cc
    ${COMPILER_ROOT}/optimizing/instruction_builder.cc
    ${COMPILER_ROOT}/optimizing/instruction_simplifier.cc
    ${COMPILER_ROOT}/optimizing/intrinsic_objects.cc
    ${COMPILER_ROOT}/optimizing/intrinsics.cc
    ${COMPILER_ROOT}/optimizing/licm.cc
    ${COMPILER_ROOT}/optimizing/linear_order.cc
    ${COMPILER_ROOT}/optimizing/load_store_analysis.cc
    ${COMPILER_ROOT}/optimizing/load_store_elimination.cc
    ${COMPILER_ROOT}/optimizing/locations.cc
    ${COMPILER_ROOT}/optimizing/loop_analysis.cc
    ${COMPILER_ROOT}/optimizing/loop_optimization.cc
    ${COMPILER_ROOT}/optimizing/nodes.cc
    ${COMPILER_ROOT}/optimizing/nodes_shared.cc
    ${COMPILER_ROOT}/optimizing/nodes_vector.cc
    ${COMPILER_ROOT}/optimizing/optimization.cc
    ${COMPILER_ROOT}/optimizing/optimizing_compiler.cc
    ${COMPILER_ROOT}/optimizing/parallel_move_resolver.cc
    ${COMPILER_ROOT}/optimizing/prepare_for_register_allocation.cc
    ${COMPILER_ROOT}/optimizing/profiling_info_builder.cc
    ${COMPILER_ROOT}/optimizing/reference_type_info.cc
    ${COMPILER_ROOT}/optimizing/reference_type_propagation.cc
    ${COMPILER_ROOT}/optimizing/register_allocation_resolver.cc
    ${COMPILER_ROOT}/optimizing/register_allocator.cc
    ${COMPILER_ROOT}/optimizing/register_allocator_linear_scan.cc
    ${COMPILER_ROOT}/optimizing/scheduler.cc
    ${COMPILER_ROOT}/optimizing/sharpening.cc
    ${COMPILER_ROOT}/optimizing/side_effects_analysis.cc
    ${COMPILER_ROOT}/optimizing/ssa_builder.cc
    ${COMPILER_ROOT}/optimizing/ssa_liveness_analysis.cc
    ${COMPILER_ROOT}/optimizing/ssa_phi_elimination.cc
    ${COMPILER_ROOT}/optimizing/stack_map_stream.cc
    ${COMPILER_ROOT}/optimizing/superblock_cloner.cc
    ${COMPILER_ROOT}/optimizing/write_barrier_elimination.cc
)

# =============================================================================
# Architecture-Specific Compiler Sources (x86_64 for host)
# =============================================================================

set(COMPILER_X86_64_SOURCES
    ${COMPILER_ROOT}/jni/quick/x86_64/calling_convention_x86_64.cc
    ${COMPILER_ROOT}/optimizing/code_generator_x86_64.cc
    ${COMPILER_ROOT}/optimizing/code_generator_vector_x86_64.cc
    ${COMPILER_ROOT}/optimizing/instruction_simplifier_x86_64.cc
    ${COMPILER_ROOT}/optimizing/instruction_simplifier_x86_shared.cc
    ${COMPILER_ROOT}/optimizing/intrinsics_x86_64.cc
    ${COMPILER_ROOT}/utils/x86_64/assembler_x86_64.cc
    ${COMPILER_ROOT}/utils/x86_64/jni_macro_assembler_x86_64.cc
    ${COMPILER_ROOT}/utils/x86_64/managed_register_x86_64.cc
)

# x86 sources (for multilib support)
set(COMPILER_X86_SOURCES
    ${COMPILER_ROOT}/jni/quick/x86/calling_convention_x86.cc
    ${COMPILER_ROOT}/optimizing/code_generator_x86.cc
    ${COMPILER_ROOT}/optimizing/code_generator_vector_x86.cc
    ${COMPILER_ROOT}/optimizing/instruction_simplifier_x86.cc
    ${COMPILER_ROOT}/optimizing/intrinsics_x86.cc
    ${COMPILER_ROOT}/optimizing/pc_relative_fixups_x86.cc
    ${COMPILER_ROOT}/optimizing/x86_memory_gen.cc
    ${COMPILER_ROOT}/utils/x86/assembler_x86.cc
    ${COMPILER_ROOT}/utils/x86/jni_macro_assembler_x86.cc
    ${COMPILER_ROOT}/utils/x86/managed_register_x86.cc
)

# ARM64 sources (for cross-compilation support)
set(COMPILER_ARM64_SOURCES
    ${COMPILER_ROOT}/jni/quick/arm64/calling_convention_arm64.cc
    ${COMPILER_ROOT}/optimizing/code_generator_arm64.cc
    ${COMPILER_ROOT}/optimizing/code_generator_vector_arm64_neon.cc
    ${COMPILER_ROOT}/optimizing/code_generator_vector_arm64_sve.cc
    ${COMPILER_ROOT}/optimizing/fast_compiler_arm64.cc
    ${COMPILER_ROOT}/optimizing/instruction_simplifier_arm64.cc
    ${COMPILER_ROOT}/optimizing/intrinsics_arm64.cc
    ${COMPILER_ROOT}/optimizing/jit_patches_arm64.cc
    ${COMPILER_ROOT}/optimizing/scheduler_arm64.cc
    ${COMPILER_ROOT}/utils/arm64/assembler_arm64.cc
    ${COMPILER_ROOT}/utils/arm64/jni_macro_assembler_arm64.cc
    ${COMPILER_ROOT}/utils/arm64/managed_register_arm64.cc
)

# ARM sources (for cross-compilation support)
set(COMPILER_ARM_SOURCES
    ${COMPILER_ROOT}/jni/quick/arm/calling_convention_arm.cc
    ${COMPILER_ROOT}/optimizing/code_generator_arm_vixl.cc
    ${COMPILER_ROOT}/optimizing/code_generator_vector_arm_vixl.cc
    ${COMPILER_ROOT}/optimizing/critical_native_abi_fixup_arm.cc
    ${COMPILER_ROOT}/optimizing/instruction_simplifier_arm.cc
    ${COMPILER_ROOT}/optimizing/instruction_simplifier_shared.cc
    ${COMPILER_ROOT}/optimizing/intrinsics_arm_vixl.cc
    ${COMPILER_ROOT}/optimizing/scheduler_arm.cc
    ${COMPILER_ROOT}/utils/arm/assembler_arm_vixl.cc
    ${COMPILER_ROOT}/utils/arm/constants_arm.cc
    ${COMPILER_ROOT}/utils/arm/jni_macro_assembler_arm_vixl.cc
    ${COMPILER_ROOT}/utils/arm/managed_register_arm.cc
)

# RISC-V sources (for cross-compilation support)
set(COMPILER_RISCV64_SOURCES
    ${COMPILER_ROOT}/jni/quick/riscv64/calling_convention_riscv64.cc
    ${COMPILER_ROOT}/optimizing/code_generator_riscv64.cc
    ${COMPILER_ROOT}/optimizing/critical_native_abi_fixup_riscv64.cc
    ${COMPILER_ROOT}/optimizing/instruction_simplifier_riscv64.cc
    ${COMPILER_ROOT}/optimizing/intrinsics_riscv64.cc
    ${COMPILER_ROOT}/utils/riscv64/assembler_riscv64.cc
    ${COMPILER_ROOT}/utils/riscv64/jni_macro_assembler_riscv64.cc
    ${COMPILER_ROOT}/utils/riscv64/managed_register_riscv64.cc
)

# =============================================================================
# Combine All Sources
# =============================================================================

set(LIBART_COMPILER_SOURCES
    ${COMPILER_CORE_SOURCES}
    ${COMPILER_DEBUG_SOURCES}
    ${COMPILER_JIT_SOURCES}
    ${COMPILER_JNI_SOURCES}
    ${COMPILER_UTILS_SOURCES}
    ${COMPILER_OPTIMIZING_SOURCES}
)

# Add x86_64 sources for host builds
if(CMAKE_SYSTEM_PROCESSOR MATCHES "x86_64|amd64|AMD64")
    list(APPEND LIBART_COMPILER_SOURCES
        ${COMPILER_X86_64_SOURCES}
        ${COMPILER_X86_SOURCES}
    )
endif()

# Add ARM sources (requires VIXL)
list(APPEND LIBART_COMPILER_SOURCES
    ${COMPILER_ARM64_SOURCES}
    ${COMPILER_ARM_SOURCES}
)

# Add RISC-V sources
list(APPEND LIBART_COMPILER_SOURCES
    ${COMPILER_RISCV64_SOURCES}
)

# Disassembler sources (linked statically on host)
set(DISASSEMBLER_ROOT "${ART_ROOT}/art/disassembler")
list(APPEND LIBART_COMPILER_SOURCES
    ${DISASSEMBLER_ROOT}/disassembler.cc
    ${DISASSEMBLER_ROOT}/disassembler_arm.cc
    ${DISASSEMBLER_ROOT}/disassembler_arm64.cc
    ${DISASSEMBLER_ROOT}/disassembler_riscv64.cc
    ${DISASSEMBLER_ROOT}/disassembler_x86.cc
)

# =============================================================================
# Generate operator<< implementations for enums (art_compiler_operator_srcs)
# =============================================================================

set(GENERATE_OPERATOR_OUT "${ART_ROOT}/art/tools/generate_operator_out.py")
set(COMPILER_OPERATOR_OUT_DIR "${CMAKE_CURRENT_BINARY_DIR}/operator_out")
file(MAKE_DIRECTORY ${COMPILER_OPERATOR_OUT_DIR})

set(COMPILER_OPERATOR_HEADERS
    linker/linker_patch.h
    optimizing/locations.h
    optimizing/nodes.h
    optimizing/optimizing_compiler_stats.h
    utils/arm/constants_arm.h
)

set(COMPILER_OPERATOR_OUT_SOURCES)
foreach(header ${COMPILER_OPERATOR_HEADERS})
    string(REPLACE "/" "_" out_name "${header}")
    string(REPLACE ".h" ".operator_out.cc" out_name "${out_name}")
    set(out_file "${COMPILER_OPERATOR_OUT_DIR}/${out_name}")
    add_custom_command(
        OUTPUT ${out_file}
        COMMAND python3 ${GENERATE_OPERATOR_OUT} ${COMPILER_ROOT} ${COMPILER_ROOT}/${header} > ${out_file}
        DEPENDS ${COMPILER_ROOT}/${header} ${GENERATE_OPERATOR_OUT}
        COMMENT "Generating operator<< for compiler/${header}"
    )
    list(APPEND COMPILER_OPERATOR_OUT_SOURCES ${out_file})
endforeach()

add_custom_target(generate_compiler_operator_out DEPENDS ${COMPILER_OPERATOR_OUT_SOURCES})
list(APPEND LIBART_COMPILER_SOURCES ${COMPILER_OPERATOR_OUT_SOURCES})

# =============================================================================
# Create Library
# =============================================================================

add_library(art-compiler STATIC ${LIBART_COMPILER_SOURCES})
add_dependencies(art-compiler generate_compiler_operator_out)

target_include_directories(art-compiler
    PUBLIC
        ${COMPILER_ROOT}
        ${ART_ROOT}/art
    PRIVATE
        ${ART_ROOT}/art/runtime  # For runtime headers
        ${ART_ROOT}/art/cmdline  # For cmdline_parser.h
        ${ART_ROOT}/art/disassembler  # For disassembler.h
        ${ART_ROOT}/libnativehelper/include_jni
        ${ART_ROOT}/external/dlmalloc  # For dlmalloc.h (via runtime headers)
        ${ART_ROOT}/external/lz4/lib  # For lz4.h (via runtime headers)
        ${CMAKE_BINARY_DIR}/libart-runtime  # For generated asm_defines.h
        ${ART_ROOT}/art/tools/cpp-define-generator  # For asm_defines.def
        ${CMAKE_SOURCE_DIR}/compat  # For com_android_art_flags.h stub
)

target_link_libraries(art-compiler
    PUBLIC
        artbase
        dexfile
        profile
        elffile
        artpalette
        vixl
        base_headers
)

target_compile_definitions(art-compiler
    PRIVATE
        ART_DEFAULT_COMPACT_DEX_LEVEL=fast
)

target_compile_options(art-compiler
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

# C++17 required
set_target_properties(art-compiler PROPERTIES
    CXX_STANDARD 20
    CXX_STANDARD_REQUIRED ON
)
