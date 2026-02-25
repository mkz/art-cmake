# libnativehelper - JNI helper library
#
# This library provides JniInvocation which is used by dalvikvm to load
# the ART runtime (libart.so) dynamically.
#
# For host builds, we use simplified stubs for JNIHelp functions.

set(LIBNATIVEHELPER_ROOT "${ART_ROOT}/libnativehelper")

# Source files - use local stubs for JNIHelp to avoid glibc compatibility issues
set(LIBNATIVEHELPER_SOURCES
    ${LIBNATIVEHELPER_ROOT}/DlHelp.c
    ${LIBNATIVEHELPER_ROOT}/ExpandableString.c
    ${CMAKE_CURRENT_SOURCE_DIR}/JNIHelp_stub.c
    ${LIBNATIVEHELPER_ROOT}/JNIPlatformHelp.c
    ${LIBNATIVEHELPER_ROOT}/JniConstants.c
    ${LIBNATIVEHELPER_ROOT}/JniInvocation.c
    ${LIBNATIVEHELPER_ROOT}/file_descriptor_jni.c
)

# Create libnativehelper static library
add_library(nativehelper STATIC ${LIBNATIVEHELPER_SOURCES})

target_include_directories(nativehelper
    PUBLIC
        ${LIBNATIVEHELPER_ROOT}/include
        ${LIBNATIVEHELPER_ROOT}/include_jni
        ${LIBNATIVEHELPER_ROOT}/include_platform
        ${LIBNATIVEHELPER_ROOT}/include_platform_header_only
        ${LIBNATIVEHELPER_ROOT}/header_only_include
    PRIVATE
        ${LIBNATIVEHELPER_ROOT}
)

target_link_libraries(nativehelper
    PUBLIC
        log
        ${CMAKE_DL_LIBS}
)

# C11 standard
set_target_properties(nativehelper PROPERTIES
    C_STANDARD 11
    C_STANDARD_REQUIRED ON
)

# Compiler flags
target_compile_options(nativehelper
    PRIVATE
        -fvisibility=protected
        -Wno-unused-parameter
)

# Header-only interface for code that only needs jni.h and helper headers
add_library(jni_headers INTERFACE)
target_include_directories(jni_headers
    INTERFACE
        ${LIBNATIVEHELPER_ROOT}/include_jni
)

add_library(nativehelper_headers INTERFACE)
target_include_directories(nativehelper_headers
    INTERFACE
        ${LIBNATIVEHELPER_ROOT}/include
        ${LIBNATIVEHELPER_ROOT}/include_jni
        ${LIBNATIVEHELPER_ROOT}/include_platform
        ${LIBNATIVEHELPER_ROOT}/include_platform_header_only
        ${LIBNATIVEHELPER_ROOT}/header_only_include
)
