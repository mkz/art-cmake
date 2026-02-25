# libprofile - ART Profiling Library
#
# Provides profile information handling for JIT compilation.

set(LIBPROFILE_ROOT "${ART_ROOT}/art/libprofile")

# Profile sources
set(LIBPROFILE_SOURCES
    ${LIBPROFILE_ROOT}/profile/profile_boot_info.cc
    ${LIBPROFILE_ROOT}/profile/profile_compilation_info.cc
)

# Create libprofile static library
add_library(profile STATIC ${LIBPROFILE_SOURCES})

target_include_directories(profile
    PUBLIC
        ${LIBPROFILE_ROOT}
        ${ART_ROOT}/art
)

target_link_libraries(profile
    PUBLIC
        artbase
        dexfile
        base_headers
        z
)

target_compile_options(profile
    PRIVATE
        -Wno-unused-parameter
        -Wno-sign-compare
)

# C++17 required
set_target_properties(profile PROPERTIES
    CXX_STANDARD 20
    CXX_STANDARD_REQUIRED ON
)
