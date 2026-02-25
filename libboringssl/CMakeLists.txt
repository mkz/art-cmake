# libboringssl - BoringSSL crypto library built from source
#
# Used on OHOS where no system libcrypto/libssl is available in the NDK sysroot.
# On Linux, the system libcrypto (OpenSSL) is linked instead.
#
# OPENSSL_NO_ASM disables all assembly optimisations; the pure-C fallbacks in
# fipsmodule/bcm.cc are used instead. This keeps the cross-compile simple and
# avoids per-target assembler selection.

set(BORINGSSL_ROOT "${ART_ROOT}/external/boringssl/")

# Must be defined before including android-sources.cmake which uses it as a path prefix.
# The trailing slash is intentional — android-sources.cmake concatenates it directly.
add_definitions(-DOPENSSL_NO_ASM -DBORINGSSL_IMPLEMENTATION)

include(${ART_ROOT}/external/boringssl/android-sources.cmake)

# crypto_sources is defined by android-sources.cmake (C/C++ sources only, no asm)
add_library(crypto STATIC ${crypto_sources})

target_include_directories(crypto
    PUBLIC
        ${ART_ROOT}/external/boringssl/src/include
)

target_compile_options(crypto
    PRIVATE
        -Wno-unused-parameter
        -Wno-deprecated-declarations
        -Wno-sign-compare
        -Wno-implicit-fallthrough
        -fno-rtti
        -fno-exceptions
        -fvisibility=hidden
        -fno-common
)

# pthreads for thread-safe operations
target_link_libraries(crypto PRIVATE pthread)
