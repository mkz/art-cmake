# libfdlibm - Freely Distributable Math Library
#
# Used by libopenjdk for StrictMath native methods.

set(FDLIBM_ROOT "${ART_ROOT}/external/fdlibm")

file(GLOB FDLIBM_SOURCES "${FDLIBM_ROOT}/*.c")

add_library(fdlibm STATIC ${FDLIBM_SOURCES})

target_include_directories(fdlibm
    PUBLIC
        ${FDLIBM_ROOT}
)

set_target_properties(fdlibm PROPERTIES
    C_STANDARD 99
    C_STANDARD_REQUIRED ON
)

target_compile_definitions(fdlibm
    PRIVATE
        _IEEE_LIBM
        __LITTLE_ENDIAN
)

target_compile_options(fdlibm
    PRIVATE
        -fno-strict-aliasing
        -Wno-sign-compare
        -Wno-dangling-else
        -Wno-unknown-pragmas
        -Wno-logical-op-parentheses
        -Wno-sometimes-uninitialized
        -Wno-unused-parameter
)
