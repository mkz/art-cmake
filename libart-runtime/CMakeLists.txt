# libart-runtime - ART Runtime Library
#
# The core Android Runtime containing GC, class loading, interpreter,
# JIT support, and all native method implementations.

set(RUNTIME_ROOT "${ART_ROOT}/art/runtime")

# =============================================================================
# Core Runtime Sources
# =============================================================================

set(RUNTIME_CORE_SOURCES
    ${RUNTIME_ROOT}/app_info.cc
    ${RUNTIME_ROOT}/art_field.cc
    ${RUNTIME_ROOT}/art_method.cc
    ${RUNTIME_ROOT}/backtrace_helper.cc
    ${RUNTIME_ROOT}/barrier.cc
    ${RUNTIME_ROOT}/cha.cc
    ${RUNTIME_ROOT}/class_linker.cc
    ${RUNTIME_ROOT}/class_loader_context.cc
    ${RUNTIME_ROOT}/class_root.cc
    ${RUNTIME_ROOT}/class_table.cc
    ${RUNTIME_ROOT}/common_throws.cc
    ${RUNTIME_ROOT}/compat_framework.cc
    ${RUNTIME_ROOT}/debug_print.cc
    ${RUNTIME_ROOT}/debugger.cc
    ${RUNTIME_ROOT}/dex_register_location.cc
    ${RUNTIME_ROOT}/exec_utils.cc
    ${RUNTIME_ROOT}/fault_handler.cc
    ${RUNTIME_ROOT}/handle.cc
    ${RUNTIME_ROOT}/hidden_api.cc
    ${RUNTIME_ROOT}/indirect_reference_table.cc
    ${RUNTIME_ROOT}/instrumentation.cc
    ${RUNTIME_ROOT}/intern_table.cc
    ${RUNTIME_ROOT}/java_frame_root_info.cc
    ${RUNTIME_ROOT}/method_handles.cc
    ${RUNTIME_ROOT}/monitor.cc
    ${RUNTIME_ROOT}/monitor_objects_stack_visitor.cc
    ${RUNTIME_ROOT}/native_bridge_art_interface.cc
    ${RUNTIME_ROOT}/native_stack_dump.cc
    ${RUNTIME_ROOT}/non_debuggable_classes.cc
    ${RUNTIME_ROOT}/nterp_helpers.cc
    ${RUNTIME_ROOT}/object_lock.cc
    ${RUNTIME_ROOT}/offsets.cc
    ${RUNTIME_ROOT}/parsed_options.cc
    ${RUNTIME_ROOT}/plugin.cc
    ${RUNTIME_ROOT}/quick_exception_handler.cc
    ${RUNTIME_ROOT}/read_barrier.cc
    ${RUNTIME_ROOT}/reference_table.cc
    ${RUNTIME_ROOT}/reflection.cc
    ${RUNTIME_ROOT}/reflective_handle_scope.cc
    ${RUNTIME_ROOT}/reflective_value_visitor.cc
    ${RUNTIME_ROOT}/runtime.cc
    ${RUNTIME_ROOT}/runtime_common.cc
    ${RUNTIME_ROOT}/runtime_callbacks.cc
    ${RUNTIME_ROOT}/runtime_image.cc
    ${RUNTIME_ROOT}/runtime_intrinsics.cc
    ${RUNTIME_ROOT}/runtime_options.cc
    ${RUNTIME_ROOT}/scoped_thread_state_change.cc
    ${RUNTIME_ROOT}/signal_catcher.cc
    ${RUNTIME_ROOT}/stack.cc
    ${RUNTIME_ROOT}/startup_completed_task.cc
    ${RUNTIME_ROOT}/string_builder_append.cc
    ${RUNTIME_ROOT}/thread.cc
    ${RUNTIME_ROOT}/thread_list.cc
    ${RUNTIME_ROOT}/thread_pool.cc
    ${RUNTIME_ROOT}/trace.cc
    ${RUNTIME_ROOT}/trace_profile.cc
    ${RUNTIME_ROOT}/var_handles.cc
    ${RUNTIME_ROOT}/vdex_file.cc
    ${RUNTIME_ROOT}/verify_object.cc
    ${RUNTIME_ROOT}/well_known_classes.cc
)

# Base subsystem
set(RUNTIME_BASE_SOURCES
    ${RUNTIME_ROOT}/base/gc_visited_arena_pool.cc
    ${RUNTIME_ROOT}/base/locks.cc
    ${RUNTIME_ROOT}/base/mem_map_arena_pool.cc
    ${RUNTIME_ROOT}/base/mutex.cc
    ${RUNTIME_ROOT}/base/quasi_atomic.cc
    ${RUNTIME_ROOT}/base/timing_logger.cc
)

# DEX subsystem
set(RUNTIME_DEX_SOURCES
    ${RUNTIME_ROOT}/dex/dex_file_annotations.cc
)

# GC subsystem
set(RUNTIME_GC_SOURCES
    ${RUNTIME_ROOT}/gc/accounting/bitmap.cc
    ${RUNTIME_ROOT}/gc/accounting/card_table.cc
    ${RUNTIME_ROOT}/gc/accounting/heap_bitmap.cc
    ${RUNTIME_ROOT}/gc/accounting/mod_union_table.cc
    ${RUNTIME_ROOT}/gc/accounting/remembered_set.cc
    ${RUNTIME_ROOT}/gc/accounting/space_bitmap.cc
    ${RUNTIME_ROOT}/gc/allocation_record.cc
    ${RUNTIME_ROOT}/gc/allocator/art-dlmalloc.cc
    ${RUNTIME_ROOT}/gc/allocator/rosalloc.cc
    ${RUNTIME_ROOT}/gc/collector/concurrent_copying.cc
    ${RUNTIME_ROOT}/gc/collector/garbage_collector.cc
    ${RUNTIME_ROOT}/gc/collector/immune_region.cc
    ${RUNTIME_ROOT}/gc/collector/immune_spaces.cc
    ${RUNTIME_ROOT}/gc/collector/mark_compact.cc
    ${RUNTIME_ROOT}/gc/collector/mark_sweep.cc
    ${RUNTIME_ROOT}/gc/collector/partial_mark_sweep.cc
    ${RUNTIME_ROOT}/gc/collector/semi_space.cc
    ${RUNTIME_ROOT}/gc/collector/sticky_mark_sweep.cc
    ${RUNTIME_ROOT}/gc/gc_cause.cc
    ${RUNTIME_ROOT}/gc/heap.cc
    ${RUNTIME_ROOT}/gc/reference_processor.cc
    ${RUNTIME_ROOT}/gc/reference_queue.cc
    ${RUNTIME_ROOT}/gc/scoped_gc_critical_section.cc
    ${RUNTIME_ROOT}/gc/space/bump_pointer_space.cc
    ${RUNTIME_ROOT}/gc/space/dlmalloc_space.cc
    ${RUNTIME_ROOT}/gc/space/image_space.cc
    ${RUNTIME_ROOT}/gc/space/large_object_space.cc
    ${RUNTIME_ROOT}/gc/space/malloc_space.cc
    ${RUNTIME_ROOT}/gc/space/region_space.cc
    ${RUNTIME_ROOT}/gc/space/rosalloc_space.cc
    ${RUNTIME_ROOT}/gc/space/space.cc
    ${RUNTIME_ROOT}/gc/space/zygote_space.cc
    ${RUNTIME_ROOT}/gc/task_processor.cc
    ${RUNTIME_ROOT}/gc/verification.cc
)

# HPROF
set(RUNTIME_HPROF_SOURCES
    ${RUNTIME_ROOT}/hprof/hprof.cc
)

# Interpreter
set(RUNTIME_INTERPRETER_SOURCES
    ${RUNTIME_ROOT}/interpreter/interpreter.cc
    ${RUNTIME_ROOT}/interpreter/interpreter_cache.cc
    ${RUNTIME_ROOT}/interpreter/interpreter_common.cc
    ${RUNTIME_ROOT}/interpreter/interpreter_switch_impl0.cc
    ${RUNTIME_ROOT}/interpreter/lock_count_data.cc
    ${RUNTIME_ROOT}/interpreter/shadow_frame.cc
    ${RUNTIME_ROOT}/interpreter/unstarted_runtime.cc
    ${RUNTIME_ROOT}/interpreter/mterp/nterp.cc
)

# Java Heap Profiler
set(RUNTIME_JAVAHEAPPROF_SOURCES
    ${RUNTIME_ROOT}/javaheapprof/javaheapsampler.cc
)

# JIT
set(RUNTIME_JIT_SOURCES
    ${RUNTIME_ROOT}/jit/debugger_interface.cc
    ${RUNTIME_ROOT}/jit/jit.cc
    ${RUNTIME_ROOT}/jit/jit_code_cache.cc
    ${RUNTIME_ROOT}/jit/jit_memory_region.cc
    ${RUNTIME_ROOT}/jit/jit_options.cc
    ${RUNTIME_ROOT}/jit/profile_saver.cc
    ${RUNTIME_ROOT}/jit/profiling_info.cc
    ${RUNTIME_ROOT}/jit/small_pattern_matcher.cc
)

# JNI
set(RUNTIME_JNI_SOURCES
    ${RUNTIME_ROOT}/jni/check_jni.cc
    ${RUNTIME_ROOT}/jni/java_vm_ext.cc
    ${RUNTIME_ROOT}/jni/jni_env_ext.cc
    ${RUNTIME_ROOT}/jni/jni_id_manager.cc
    ${RUNTIME_ROOT}/jni/jni_internal.cc
    ${RUNTIME_ROOT}/jni/local_reference_table.cc
)

# Metrics
set(RUNTIME_METRICS_SOURCES
    ${RUNTIME_ROOT}/metrics/reporter.cc
)

# Mirror classes
set(RUNTIME_MIRROR_SOURCES
    ${RUNTIME_ROOT}/mirror/array.cc
    ${RUNTIME_ROOT}/mirror/class.cc
    ${RUNTIME_ROOT}/mirror/class_ext.cc
    ${RUNTIME_ROOT}/mirror/dex_cache.cc
    ${RUNTIME_ROOT}/mirror/emulated_stack_frame.cc
    ${RUNTIME_ROOT}/mirror/executable.cc
    ${RUNTIME_ROOT}/mirror/field.cc
    ${RUNTIME_ROOT}/mirror/method.cc
    ${RUNTIME_ROOT}/mirror/method_handle_impl.cc
    ${RUNTIME_ROOT}/mirror/method_handles_lookup.cc
    ${RUNTIME_ROOT}/mirror/method_type.cc
    ${RUNTIME_ROOT}/mirror/object.cc
    ${RUNTIME_ROOT}/mirror/stack_frame_info.cc
    ${RUNTIME_ROOT}/mirror/stack_trace_element.cc
    ${RUNTIME_ROOT}/mirror/string.cc
    ${RUNTIME_ROOT}/mirror/throwable.cc
    ${RUNTIME_ROOT}/mirror/var_handle.cc
)

# Native JNI implementations
set(RUNTIME_NATIVE_SOURCES
    ${RUNTIME_ROOT}/native/dalvik_system_BaseDexClassLoader.cc
    ${RUNTIME_ROOT}/native/dalvik_system_DexFile.cc
    ${RUNTIME_ROOT}/native/dalvik_system_VMDebug.cc
    ${RUNTIME_ROOT}/native/dalvik_system_VMRuntime.cc
    ${RUNTIME_ROOT}/native/dalvik_system_VMStack.cc
    ${RUNTIME_ROOT}/native/dalvik_system_ZygoteHooks.cc
    ${RUNTIME_ROOT}/native/java_lang_Class.cc
    ${RUNTIME_ROOT}/native/java_lang_Object.cc
    ${RUNTIME_ROOT}/native/java_lang_StackStreamFactory.cc
    ${RUNTIME_ROOT}/native/java_lang_String.cc
    ${RUNTIME_ROOT}/native/java_lang_StringFactory.cc
    ${RUNTIME_ROOT}/native/java_lang_System.cc
    ${RUNTIME_ROOT}/native/java_lang_Thread.cc
    ${RUNTIME_ROOT}/native/java_lang_Throwable.cc
    ${RUNTIME_ROOT}/native/java_lang_VMClassLoader.cc
    ${RUNTIME_ROOT}/native/java_lang_invoke_MethodHandle.cc
    ${RUNTIME_ROOT}/native/java_lang_invoke_MethodHandleImpl.cc
    ${RUNTIME_ROOT}/native/java_lang_ref_FinalizerReference.cc
    ${RUNTIME_ROOT}/native/java_lang_ref_Reference.cc
    ${RUNTIME_ROOT}/native/java_lang_reflect_Array.cc
    ${RUNTIME_ROOT}/native/java_lang_reflect_Constructor.cc
    ${RUNTIME_ROOT}/native/java_lang_reflect_Executable.cc
    ${RUNTIME_ROOT}/native/java_lang_reflect_Field.cc
    ${RUNTIME_ROOT}/native/java_lang_reflect_Method.cc
    ${RUNTIME_ROOT}/native/java_lang_reflect_Parameter.cc
    ${RUNTIME_ROOT}/native/java_lang_reflect_Proxy.cc
    ${RUNTIME_ROOT}/native/java_util_concurrent_atomic_AtomicLong.cc
    ${RUNTIME_ROOT}/native/jdk_internal_misc_Unsafe.cc
    ${RUNTIME_ROOT}/native/libcore_io_Memory.cc
    ${RUNTIME_ROOT}/native/libcore_util_CharsetUtils.cc
    ${RUNTIME_ROOT}/native/org_apache_harmony_dalvik_ddmc_DdmServer.cc
    ${RUNTIME_ROOT}/native/org_apache_harmony_dalvik_ddmc_DdmVmInternal.cc
    ${RUNTIME_ROOT}/native/sun_misc_Unsafe.cc
)

# OAT file handling
set(RUNTIME_OAT_SOURCES
    ${RUNTIME_ROOT}/oat/elf_file.cc
    ${RUNTIME_ROOT}/oat/image.cc
    ${RUNTIME_ROOT}/oat/index_bss_mapping.cc
    ${RUNTIME_ROOT}/oat/jni_stub_hash_map.cc
    ${RUNTIME_ROOT}/oat/oat.cc
    ${RUNTIME_ROOT}/oat/oat_file.cc
    ${RUNTIME_ROOT}/oat/oat_file_assistant.cc
    ${RUNTIME_ROOT}/oat/oat_file_assistant_context.cc
    ${RUNTIME_ROOT}/oat/oat_file_manager.cc
    ${RUNTIME_ROOT}/oat/oat_quick_method_header.cc
    ${RUNTIME_ROOT}/oat/sdc_file.cc
    ${RUNTIME_ROOT}/oat/stack_map.cc
)

# TI/JVMTI
set(RUNTIME_TI_SOURCES
    ${RUNTIME_ROOT}/ti/agent.cc
)

# Verifier
set(RUNTIME_VERIFIER_SOURCES
    ${RUNTIME_ROOT}/verifier/class_verifier.cc
    ${RUNTIME_ROOT}/verifier/instruction_flags.cc
    ${RUNTIME_ROOT}/verifier/method_verifier.cc
    ${RUNTIME_ROOT}/verifier/reg_type.cc
    ${RUNTIME_ROOT}/verifier/reg_type_cache.cc
    ${RUNTIME_ROOT}/verifier/register_line.cc
    ${RUNTIME_ROOT}/verifier/verifier_deps.cc
)

# Entrypoints
set(RUNTIME_ENTRYPOINTS_SOURCES
    ${RUNTIME_ROOT}/entrypoints/entrypoint_utils.cc
    ${RUNTIME_ROOT}/entrypoints/jni/jni_entrypoints.cc
    ${RUNTIME_ROOT}/entrypoints/math_entrypoints.cc
    ${RUNTIME_ROOT}/entrypoints/quick/quick_alloc_entrypoints.cc
    ${RUNTIME_ROOT}/entrypoints/quick/quick_cast_entrypoints.cc
    ${RUNTIME_ROOT}/entrypoints/quick/quick_deoptimization_entrypoints.cc
    ${RUNTIME_ROOT}/entrypoints/quick/quick_dexcache_entrypoints.cc
    ${RUNTIME_ROOT}/entrypoints/quick/quick_entrypoints_enum.cc
    ${RUNTIME_ROOT}/entrypoints/quick/quick_field_entrypoints.cc
    ${RUNTIME_ROOT}/entrypoints/quick/quick_fillarray_entrypoints.cc
    ${RUNTIME_ROOT}/entrypoints/quick/quick_jni_entrypoints.cc
    ${RUNTIME_ROOT}/entrypoints/quick/quick_lock_entrypoints.cc
    ${RUNTIME_ROOT}/entrypoints/quick/quick_math_entrypoints.cc
    ${RUNTIME_ROOT}/entrypoints/quick/quick_string_builder_append_entrypoints.cc
    ${RUNTIME_ROOT}/entrypoints/quick/quick_thread_entrypoints.cc
    ${RUNTIME_ROOT}/entrypoints/quick/quick_throw_entrypoints.cc
    ${RUNTIME_ROOT}/entrypoints/quick/quick_trampoline_entrypoints.cc
)

# Architecture common sources
set(RUNTIME_ARCH_COMMON_SOURCES
    ${RUNTIME_ROOT}/arch/context.cc
    ${RUNTIME_ROOT}/arch/instruction_set_features.cc
    ${RUNTIME_ROOT}/arch/memcmp16.cc
    # These are compiled unconditionally in Soong (not arch-gated)
    ${RUNTIME_ROOT}/arch/x86/instruction_set_features_x86.cc
    ${RUNTIME_ROOT}/arch/x86/registers_x86.cc
    ${RUNTIME_ROOT}/arch/x86_64/registers_x86_64.cc
    ${RUNTIME_ROOT}/arch/arm/instruction_set_features_arm.cc
    ${RUNTIME_ROOT}/arch/arm/registers_arm.cc
    ${RUNTIME_ROOT}/arch/arm64/instruction_set_features_arm64.cc
    ${RUNTIME_ROOT}/arch/arm64/registers_arm64.cc
    ${RUNTIME_ROOT}/arch/riscv64/instruction_set_features_riscv64.cc
    ${RUNTIME_ROOT}/arch/riscv64/registers_riscv64.cc
)

# =============================================================================
# Architecture-Specific Sources (x86_64 for host)
# =============================================================================

set(RUNTIME_ARCH_X86_64_SOURCES
    ${RUNTIME_ROOT}/arch/x86_64/context_x86_64.cc
    ${RUNTIME_ROOT}/arch/x86_64/entrypoints_init_x86_64.cc
    ${RUNTIME_ROOT}/arch/x86_64/thread_x86_64.cc
    ${RUNTIME_ROOT}/monitor_pool.cc
)

# x86_64 Assembly sources
set(RUNTIME_ARCH_X86_64_ASM_SOURCES
    ${RUNTIME_ROOT}/arch/x86_64/jni_entrypoints_x86_64.S
    ${RUNTIME_ROOT}/arch/x86_64/memcmp16_x86_64.S
    ${RUNTIME_ROOT}/arch/x86_64/quick_entrypoints_x86_64.S
    ${RUNTIME_ROOT}/arch/x86_64/native_entrypoints_x86_64.S
)

# x86 sources shared with x86_64 (fault_handler_x86.cc handles both)
# Note: thread_x86.cc, context_x86.cc, entrypoints_init_x86.cc are 32-bit only.
set(RUNTIME_ARCH_X86_SHARED_SOURCES
    ${RUNTIME_ROOT}/arch/x86/fault_handler_x86.cc
)

# =============================================================================
# Platform-Specific Sources
# =============================================================================

# Linux host sources
set(RUNTIME_LINUX_SOURCES
    ${RUNTIME_ROOT}/monitor_linux.cc
    ${RUNTIME_ROOT}/runtime_linux.cc
    ${RUNTIME_ROOT}/thread_linux.cc
)

# =============================================================================
# Combine All Sources
# =============================================================================

set(LIBART_RUNTIME_SOURCES
    ${RUNTIME_CORE_SOURCES}
    ${RUNTIME_BASE_SOURCES}
    ${RUNTIME_DEX_SOURCES}
    ${RUNTIME_GC_SOURCES}
    ${RUNTIME_HPROF_SOURCES}
    ${RUNTIME_INTERPRETER_SOURCES}
    ${RUNTIME_JAVAHEAPPROF_SOURCES}
    ${RUNTIME_JIT_SOURCES}
    ${RUNTIME_JNI_SOURCES}
    ${RUNTIME_METRICS_SOURCES}
    ${RUNTIME_MIRROR_SOURCES}
    ${RUNTIME_NATIVE_SOURCES}
    ${RUNTIME_OAT_SOURCES}
    ${RUNTIME_TI_SOURCES}
    ${RUNTIME_VERIFIER_SOURCES}
    ${RUNTIME_ENTRYPOINTS_SOURCES}
    ${RUNTIME_ARCH_COMMON_SOURCES}
)

# Add x86_64 architecture for host builds
if(CMAKE_SYSTEM_PROCESSOR MATCHES "x86_64|amd64|AMD64")
    list(APPEND LIBART_RUNTIME_SOURCES
        ${RUNTIME_ARCH_X86_64_SOURCES}
        ${RUNTIME_ARCH_X86_64_ASM_SOURCES}
        ${RUNTIME_ARCH_X86_SHARED_SOURCES}  # fault_handler_x86.cc shared with x86_64
    )
endif()

# Add Linux-specific sources (OHOS uses the Linux kernel)
if(HOST_LINUX OR HOST_OHOS)
    list(APPEND LIBART_RUNTIME_SOURCES ${RUNTIME_LINUX_SOURCES})
endif()

# odrefresh stats (host stub)
list(APPEND LIBART_RUNTIME_SOURCES
    ${ART_ROOT}/art/odrefresh/odr_statslog_host.cc
)

# =============================================================================
# Generate mterp interpreter assembly (concatenated .S files)
# =============================================================================

set(GEN_MTERP_PY "${ART_ROOT}/art/runtime/interpreter/mterp/gen_mterp.py")
set(MTERP_X86_64_OUT "${CMAKE_CURRENT_BINARY_DIR}/mterp_x86_64ng.S")

file(GLOB MTERP_X86_64_INPUTS "${ART_ROOT}/art/runtime/interpreter/mterp/x86_64ng/*.S")
add_custom_command(
    OUTPUT ${MTERP_X86_64_OUT}
    COMMAND python3 ${GEN_MTERP_PY} ${MTERP_X86_64_OUT} ${MTERP_X86_64_INPUTS}
    DEPENDS ${MTERP_X86_64_INPUTS} ${GEN_MTERP_PY}
    COMMENT "Generating mterp_x86_64ng.S"
)
list(APPEND LIBART_RUNTIME_SOURCES ${MTERP_X86_64_OUT})

# =============================================================================
# Generate asm_defines.h
# =============================================================================

set(ASM_DEFINES_CC "${ART_ROOT}/art/tools/cpp-define-generator/asm_defines.cc")
set(ASM_DEFINES_S "${CMAKE_CURRENT_BINARY_DIR}/asm_defines.s")
set(ASM_DEFINES_H "${CMAKE_CURRENT_BINARY_DIR}/asm_defines.h")
set(MAKE_HEADER_PY "${ART_ROOT}/art/tools/cpp-define-generator/make_header.py")

# Step 1: Compile asm_defines.cc to assembly text
add_custom_command(
    OUTPUT ${ASM_DEFINES_S}
    COMMAND ${CMAKE_CXX_COMPILER}
        -S -o ${ASM_DEFINES_S}
        -std=c++20 -stdlib=libc++
        -I${RUNTIME_ROOT}
        -I${ART_ROOT}/art
        -I${ART_ROOT}/art/libartbase
        -I${ART_ROOT}/art/libdexfile
        -I${ART_ROOT}/system/libbase/include
        -I${ART_ROOT}/external/fmtlib/include
        -I${ART_ROOT}/libnativehelper/include_jni
        -I${ART_ROOT}/external/tinyxml2
        -I${ART_ROOT}/system/logging/liblog/include
        -I${ART_ROOT}/system/libziparchive/include
        -I${ART_ROOT}/external/googletest/googletest/include
        -I${ART_ROOT}/external/dlmalloc
        -I${ART_ROOT}/art/tools/cpp-define-generator
        -include ${CMAKE_SOURCE_DIR}/compat/global_nullptr_t.h
        -DART_DEFAULT_GC_TYPE_IS_CMC=1
        -DART_STACK_OVERFLOW_GAP_arm=8192
        -DART_STACK_OVERFLOW_GAP_arm64=8192
        -DART_STACK_OVERFLOW_GAP_riscv64=8192
        -DART_STACK_OVERFLOW_GAP_x86=8192
        -DART_STACK_OVERFLOW_GAP_x86_64=8192
        -DART_FRAME_SIZE_LIMIT=1744
        -DART_BASE_ADDRESS=0x70000000
        -DART_CLANG_PATH="/usr/bin/clang"
        -DART_USE_READ_BARRIER=1
        -DART_READ_BARRIER_TYPE_IS_BAKER=1
        -DART_USE_TLAB=1
        -DART_PAGE_SIZE_AGNOSTIC=1
        -DUSE_D8_DESUGAR=1
        -DART_DLOPEN_LIBART=1
        -Wno-invalid-offsetof
        ${ASM_DEFINES_CC}
    DEPENDS ${ASM_DEFINES_CC}
    COMMENT "Generating asm_defines.s"
)

# Step 2: Extract defines from assembly and create header
add_custom_command(
    OUTPUT ${ASM_DEFINES_H}
    COMMAND python3 ${MAKE_HEADER_PY} ${ASM_DEFINES_S} > ${ASM_DEFINES_H}
    DEPENDS ${ASM_DEFINES_S} ${MAKE_HEADER_PY}
    COMMENT "Generating asm_defines.h"
)

add_custom_target(generate_asm_defines DEPENDS ${ASM_DEFINES_H})

# =============================================================================
# Generate operator<< implementations for enums (art_operator_srcs)
# =============================================================================

set(GENERATE_OPERATOR_OUT "${ART_ROOT}/art/tools/generate_operator_out.py")
set(OPERATOR_OUT_DIR "${CMAKE_CURRENT_BINARY_DIR}/operator_out")
file(MAKE_DIRECTORY ${OPERATOR_OUT_DIR})

# List of headers to generate operator<< for (from runtime Android.bp)
set(RUNTIME_OPERATOR_HEADERS
    base/callee_save_type.h
    base/locks.h
    class_status.h
    compilation_kind.h
    gc/allocator/rosalloc.h
    gc/allocator_type.h
    gc/collector/gc_type.h
    gc/collector/mark_compact.h
    gc/collector_type.h
    gc/space/region_space.h
    gc/space/space.h
    gc/weak_root_state.h
    gc_root.h
    indirect_reference_table.h
    instrumentation.h
    jdwp_provider.h
    jni_id_type.h
    linear_alloc.h
    lock_word.h
    oat/image.h
    oat/oat.h
    oat/oat_file.h
    process_state.h
    reflective_value_visitor.h
    stack.h
    suspend_reason.h
    thread.h
    thread_state.h
    trace.h
    trace_profile.h
    verifier/verifier_enums.h
)

set(RUNTIME_OPERATOR_OUT_SOURCES)
foreach(header ${RUNTIME_OPERATOR_HEADERS})
    string(REPLACE "/" "_" out_name "${header}")
    string(REPLACE ".h" ".operator_out.cc" out_name "${out_name}")
    set(out_file "${OPERATOR_OUT_DIR}/${out_name}")
    add_custom_command(
        OUTPUT ${out_file}
        COMMAND python3 ${GENERATE_OPERATOR_OUT} ${RUNTIME_ROOT} ${RUNTIME_ROOT}/${header} > ${out_file}
        DEPENDS ${RUNTIME_ROOT}/${header} ${GENERATE_OPERATOR_OUT}
        COMMENT "Generating operator<< for ${header}"
    )
    list(APPEND RUNTIME_OPERATOR_OUT_SOURCES ${out_file})
endforeach()

add_custom_target(generate_runtime_operator_out DEPENDS ${RUNTIME_OPERATOR_OUT_SOURCES})
list(APPEND LIBART_RUNTIME_SOURCES ${RUNTIME_OPERATOR_OUT_SOURCES})

# =============================================================================
# Create Library
# =============================================================================

add_library(art-runtime STATIC ${LIBART_RUNTIME_SOURCES})
add_dependencies(art-runtime generate_asm_defines generate_runtime_operator_out)

target_include_directories(art-runtime
    PUBLIC
        ${RUNTIME_ROOT}
        ${ART_ROOT}/art
        ${CMAKE_CURRENT_BINARY_DIR}  # For generated asm_defines.h
    PRIVATE
        ${ART_ROOT}/libnativehelper/include_jni
        ${ART_ROOT}/libnativehelper/include_platform
        ${ART_ROOT}/libnativehelper/header_only_include  # For nativehelper/scoped_local_ref.h
        ${ART_ROOT}/libnativehelper/include_platform_header_only  # For nativehelper/jni_macros.h
        ${ART_ROOT}/system/unwinding/libunwindstack/include  # For unwindstack/Regs.h
        ${ART_ROOT}/external/dlmalloc  # For dlmalloc.h
        ${ART_ROOT}/external/lz4/lib  # For lz4.h
        ${ART_ROOT}/art/sigchainlib  # For sigchain.h
        ${ART_ROOT}/art/libnativebridge/include  # For nativebridge/native_bridge.h
        ${ART_ROOT}/art/libnativeloader/include  # For nativeloader/native_loader.h
        ${ART_ROOT}/art/cmdline  # For cmdline_types.h
        ${ART_ROOT}/art/odrefresh/include  # For odr_statslog/odr_statslog.h
        ${ART_ROOT}/art/tools/cpp-define-generator  # For asm_defines.def
        ${ART_ROOT}/art/compiler/export  # For jit_create.h
        ${ART_ROOT}/external/cpu_features/include  # For cpu_features_macros.h
        ${CMAKE_SOURCE_DIR}/compat  # For com_android_art_flags.h stub
)

target_link_libraries(art-runtime
    PUBLIC
        artbase
        dexfile
        profile
        elffile
        artpalette
        unwindstack
        base
        log
        z
        pthread
        ${CMAKE_DL_LIBS}
)

target_link_libraries(art-runtime PUBLIC lz4)

target_compile_definitions(art-runtime
    PRIVATE
        BUILDING_LIBART=1
        ART_DEFAULT_COMPACT_DEX_LEVEL=fast
)

target_compile_options(art-runtime
    PRIVATE
        -Wno-unused-parameter
        -Wno-sign-compare
        -Wno-sign-conversion
        -Wno-unknown-pragmas
        -Wno-attributes
        -Wno-comment
        -Wno-missing-field-initializers
        -Wno-invalid-offsetof
        -Wno-deprecated-enum-enum-conversion
        ${PACKED_WARN_FLAG}
        -fno-strict-aliasing
)

# Enable ASM
enable_language(ASM)

# C++17 required
set_target_properties(art-runtime PROPERTIES
    CXX_STANDARD 20
    CXX_STANDARD_REQUIRED ON
)
