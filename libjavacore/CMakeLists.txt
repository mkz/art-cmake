# libjavacore - Core JNI native methods for libcore
#
# Provides native implementations for java.lang, libcore.io, etc.

set(LIBCORE_ROOT "${ART_ROOT}/libcore")
set(LUNI_NATIVE "${LIBCORE_ROOT}/luni/src/main/native")

set(JAVACORE_SOURCES
    ${LUNI_NATIVE}/ExecStrings.cpp
    ${LUNI_NATIVE}/IcuUtilities.cpp
    ${LUNI_NATIVE}/JniConstants.cpp
    ${LUNI_NATIVE}/JniException.cpp
    ${LUNI_NATIVE}/NetworkUtilities.cpp
    ${LUNI_NATIVE}/Register.cpp
    ${LUNI_NATIVE}/ZipUtilities.cpp
    ${LUNI_NATIVE}/android_system_OsConstants.cpp
    ${LUNI_NATIVE}/cbigint.cpp
    ${LUNI_NATIVE}/java_lang_StringToReal.cpp
    ${LUNI_NATIVE}/java_lang_invoke_MethodHandle.cpp
    ${LUNI_NATIVE}/java_lang_invoke_VarHandle.cpp
    ${LUNI_NATIVE}/libcore_math_NativeBN.cpp
    ${LUNI_NATIVE}/libcore_icu_ICU.cpp
    ${LUNI_NATIVE}/libcore_io_AsynchronousCloseMonitor.cpp
    ${LUNI_NATIVE}/libcore_io_Linux.cpp
    ${LUNI_NATIVE}/libcore_io_Memory.cpp
    ${LUNI_NATIVE}/libcore_util_NativeAllocationRegistry.cpp
    ${LUNI_NATIVE}/org_apache_harmony_xml_ExpatParser.cpp
    ${LUNI_NATIVE}/sun_misc_Unsafe.cpp
    ${LUNI_NATIVE}/valueOf.cpp
)
# On Linux/macOS, build the shim that adds BN_le2bn/BN_bn2le_padded (BoringSSL
# extensions absent from system OpenSSL).  On OHOS we link against our own full
# BoringSSL libcrypto.a which already defines them, so the shim must be omitted
# to avoid duplicate symbol errors.
if(NOT HOST_OHOS)
    list(APPEND JAVACORE_SOURCES ${CMAKE_CURRENT_SOURCE_DIR}/boringssl_compat.c)
endif()
# On OHOS, the NDK libicu.so link stub omits u_versionToString, u_getVersion,
# u_getUnicodeVersion, and ulocdata_getCLDRVersion.  Provide hidden-visibility
# fallback implementations so javacore.so links and the symbols are not
# re-exported (avoiding runtime conflicts with the device's full libicu.so).
if(HOST_OHOS)
    list(APPEND JAVACORE_SOURCES ${CMAKE_CURRENT_SOURCE_DIR}/icu_compat_ohos.c)
endif()

add_library(javacore SHARED ${JAVACORE_SOURCES})

target_include_directories(javacore
    PRIVATE
        ${LUNI_NATIVE}
        ${ART_ROOT}/libnativehelper/include_jni
)

# On OHOS: the SDK ships only 29 minimal ICU C-API headers; missing are
# char16ptr.h (C++ API), uversion.h, and ulocdata.h.  Project-local stubs in
# cmake/compat/icu/unicode/ provide exactly what libcore needs without pulling
# in the host's libstdc++ headers (which are incompatible with the OHOS libc++
# cross-compile environment).  The path is not under /usr so the OHOS clang's
# sysroot re-rooting does not affect it.
if(HOST_OHOS)
    target_include_directories(javacore PRIVATE
        ${CMAKE_CURRENT_SOURCE_DIR}/../compat/icu)
endif()

# ICU: on OHOS, ICU::uc and ICU::i18n are pre-created in the parent CMakeLists
# pointing to the unified libicu.so.  On Linux/macOS use the system split libs.
if(NOT HOST_OHOS)
    find_package(ICU REQUIRED COMPONENTS uc i18n)
endif()

target_link_libraries(javacore
    PRIVATE
        androidio
        nativehelper
        log
        base
        expat
        ziparchive
        z
        crypto
        ICU::uc
        ICU::i18n
)

target_compile_definitions(javacore
    PRIVATE
        U_USING_ICU_NAMESPACE=0
)

# On glibc (not musl), strerror_r returns char* (GNU extension) due to _GNU_SOURCE.
# ANDROID_HOST_MUSL is set globally for strlcpy compat, but it incorrectly triggers
# the POSIX strerror_r path in libcore_io_Linux.cpp.  Undefine it only on non-OHOS
# (glibc) builds; on OHOS (which IS musl) the define is correct and must remain.
target_compile_options(javacore
    PRIVATE
        -Wno-unused-parameter
        $<$<NOT:$<BOOL:${HOST_OHOS}>>:-UANDROID_HOST_MUSL>
        # On Linux/macOS: inject BoringSSL compat declarations before any source
        # that includes <openssl/bn.h>.  Not needed on OHOS (real BoringSSL used).
        $<$<NOT:$<BOOL:${HOST_OHOS}>>:-include ${CMAKE_CURRENT_SOURCE_DIR}/boringssl_compat.h>
)

set_target_properties(javacore PROPERTIES
    CXX_STANDARD 20
    CXX_STANDARD_REQUIRED ON
)

install(TARGETS javacore
    LIBRARY DESTINATION lib
)
