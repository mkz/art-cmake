# libsigchain - Signal chaining library
#
# This library provides signal interception for ART, allowing ART's signal
# handlers to get first access to signals before user handlers.

set(LIBSIGCHAIN_ROOT "${ART_ROOT}/art/sigchainlib")

# Use the real sigchain implementation - it has proper #ifdef __BIONIC__
# guards for host builds
set(LIBSIGCHAIN_SOURCES
    ${LIBSIGCHAIN_ROOT}/sigchain.cc
)

# Create libsigchain static library
add_library(sigchain STATIC ${LIBSIGCHAIN_SOURCES})

target_include_directories(sigchain
    PUBLIC
        ${LIBSIGCHAIN_ROOT}
    PRIVATE
        ${ART_ROOT}/system/logging/liblog/include
)

target_link_libraries(sigchain
    PRIVATE
        log
        ${CMAKE_DL_LIBS}
)

# Compiler flags
target_compile_options(sigchain
    PRIVATE
        -Wno-unused-parameter
        -Wno-deprecated-declarations
)

set_target_properties(sigchain PROPERTIES
    CXX_STANDARD 20
    CXX_STANDARD_REQUIRED ON
)
