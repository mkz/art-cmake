# libart - Combined ART Runtime Shared Library
#
# This creates the final libart.so that combines the runtime and compiler
# libraries. This is the library that dalvikvm loads at runtime.

# Create a shared library that links everything
add_library(art-shared SHARED ${CMAKE_CURRENT_SOURCE_DIR}/art_exports.cc)

target_link_libraries(art-shared
    PRIVATE
        art-runtime
        art-compiler
        artbase
        dexfile
        profile
        elffile
        artpalette
        unwindstack
        vixl
        sigchain
        nativebridge
        nativeloader
        base
        log
        procinfo
        lzma
        zstd
        fmt
        cpu_features
        lz4
        z
        pthread
        ${CMAKE_DL_LIBS}
)

# Export all symbols from static libraries
set_target_properties(art-shared PROPERTIES
    OUTPUT_NAME "art"
    # No VERSION/SOVERSION - SONAME must be exactly "libart.so" to match
    # what Soong-built libraries (libopenjdkjvm.so etc.) expect.
)

# ELF-specific: export dynamic symbols (Linux and OHOS both use ELF)
if(HOST_LINUX OR HOST_OHOS)
    target_link_options(art-shared
        PRIVATE
            -Wl,--whole-archive
            $<TARGET_FILE:art-runtime>
            $<TARGET_FILE:art-compiler>
            $<TARGET_FILE:artbase>
            $<TARGET_FILE:dexfile>
            $<TARGET_FILE:profile>
            $<TARGET_FILE:elffile>
            $<TARGET_FILE:artpalette>
            $<TARGET_FILE:unwindstack>
            $<TARGET_FILE:vixl>
            $<TARGET_FILE:sigchain>
            $<TARGET_FILE:base>
            $<TARGET_FILE:log>
            $<TARGET_FILE:procinfo>
            $<TARGET_FILE:zstd>
            $<TARGET_FILE:nativebridge>
            $<TARGET_FILE:nativeloader>
            $<TARGET_FILE:lz4>
            $<TARGET_FILE:lzma>
            $<TARGET_FILE:fmt>
            $<TARGET_FILE:cpu_features>
            -Wl,--no-whole-archive
            -Wl,--export-dynamic
    )
endif()

set_target_properties(art-shared PROPERTIES
    CXX_STANDARD 20
    CXX_STANDARD_REQUIRED ON
)

# Install rules
install(TARGETS art-shared
    LIBRARY DESTINATION lib
    ARCHIVE DESTINATION lib
)
