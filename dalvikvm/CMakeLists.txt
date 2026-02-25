# dalvikvm - Java Virtual Machine launcher
#
# This is the main executable that launches the ART runtime.
# It uses JniInvocation to dynamically load libart.so and create a JavaVM.

set(DALVIKVM_ROOT "${ART_ROOT}/art/dalvikvm")
set(LIBARTBASE_ROOT "${ART_ROOT}/art/libartbase")

# Source file
set(DALVIKVM_SOURCES
    ${DALVIKVM_ROOT}/dalvikvm.cc
)

# Create dalvikvm executable
add_executable(dalvikvm ${DALVIKVM_SOURCES})

# Include directories
target_include_directories(dalvikvm
    PRIVATE
        ${LIBARTBASE_ROOT}  # For base/fast_exit.h
)

# Link libraries
# Link directly against libart.so so its TLS is allocated at program startup.
# JniInvocation's dlopen("libart.so") will find the already-loaded library.
# This avoids "cannot allocate memory in static TLS block" errors that occur
# when libart.so (with initial-exec TLS) is loaded only via dlopen.
target_link_libraries(dalvikvm
    PRIVATE
        art-shared
        nativehelper
        sigchain
        log
        base_headers  # For base/macros.h (used by fast_exit.h)
        ${CMAKE_DL_LIBS}
)

# Suppress warnings for third-party code patterns
target_compile_options(dalvikvm
    PRIVATE
        -Wno-unused-parameter
        -Wno-unknown-pragmas
        -Wno-attributes
        -Wno-comment
)

# Linux-specific linker flags
if(HOST_LINUX)
    target_link_options(dalvikvm
        PRIVATE
            -Wl,--export-dynamic
            -pthread
    )
endif()

# Darwin-specific settings
if(HOST_DARWIN)
    target_link_options(dalvikvm
        PRIVATE
            -pthread
    )
endif()

# Set output name based on architecture
if(CMAKE_SIZEOF_VOID_P EQUAL 8)
    set_target_properties(dalvikvm PROPERTIES
        OUTPUT_NAME "dalvikvm64"
    )
else()
    set_target_properties(dalvikvm PROPERTIES
        OUTPUT_NAME "dalvikvm32"
    )
endif()

# Make dalvikvm depend on art-shared so it gets built
add_dependencies(dalvikvm art-shared)

# Install rules
install(TARGETS dalvikvm
    RUNTIME DESTINATION bin
)

# Note: dalvikvm will look for libart.so at runtime.
# Make sure LD_LIBRARY_PATH includes the lib directory.
