# libnativebridge - Native Bridge interface library
#
# Provides the native bridge API used by ART to support running code
# compiled for a different architecture (e.g., ARM on x86).

set(NATIVEBRIDGE_ROOT "${ART_ROOT}/art/libnativebridge")

add_library(nativebridge STATIC
    ${NATIVEBRIDGE_ROOT}/native_bridge.cc
)

target_include_directories(nativebridge
    PUBLIC
        ${NATIVEBRIDGE_ROOT}/include
)

target_link_libraries(nativebridge
    PUBLIC
        base
        log
        jni_headers
        ${CMAKE_DL_LIBS}
)

target_compile_options(nativebridge PRIVATE
    -Wno-unused-parameter
)

set_target_properties(nativebridge PROPERTIES
    CXX_STANDARD 20
    CXX_STANDARD_REQUIRED ON
)
