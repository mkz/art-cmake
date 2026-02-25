# libnativeloader - Native Library Loader
#
# Provides the native library loading API used by ART.
# On host (non-Android), most functionality is stubbed out.

set(NATIVELOADER_ROOT "${ART_ROOT}/art/libnativeloader")

add_library(nativeloader STATIC
    ${NATIVELOADER_ROOT}/native_loader.cpp
)

target_include_directories(nativeloader
    PUBLIC
        ${NATIVELOADER_ROOT}/include
    PRIVATE
        ${NATIVELOADER_ROOT}
)

target_link_libraries(nativeloader
    PUBLIC
        artbase
        base
        log
        nativebridge
        nativehelper_headers
        ${CMAKE_DL_LIBS}
)

target_compile_options(nativeloader PRIVATE
    -Wno-unused-parameter
)

set_target_properties(nativeloader PROPERTIES
    CXX_STANDARD 20
    CXX_STANDARD_REQUIRED ON
)
