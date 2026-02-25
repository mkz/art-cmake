# libartpalette - Platform Abstraction Layer
#
# Provides platform-specific functionality abstraction for ART.
# For host builds, uses the fake implementation (palette_fake.cc).

set(LIBARTPALETTE_ROOT "${ART_ROOT}/art/libartpalette")

# For host builds, use the fake implementation
set(LIBARTPALETTE_SOURCES
    ${LIBARTPALETTE_ROOT}/system/palette_fake.cc
)

# Create libartpalette static library
add_library(artpalette STATIC ${LIBARTPALETTE_SOURCES})

target_include_directories(artpalette
    PUBLIC
        ${LIBARTPALETTE_ROOT}/include
    PRIVATE
        ${LIBARTPALETTE_ROOT}/system
        ${ART_ROOT}/libnativehelper/include_jni  # For jni.h
)

target_link_libraries(artpalette
    PUBLIC
        base_headers
        log
)

target_compile_options(artpalette
    PRIVATE
        -Wno-unused-parameter
)

# C++17 required
set_target_properties(artpalette PROPERTIES
    CXX_STANDARD 20
    CXX_STANDARD_REQUIRED ON
)
