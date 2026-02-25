# libopenjdk - OpenJDK native method implementations
#
# Provides native implementations for java.io, java.net, java.nio, etc.

set(LIBCORE_ROOT "${ART_ROOT}/libcore")
set(OJLUNI_NATIVE "${LIBCORE_ROOT}/ojluni/src/main/native")
set(LUNI_NATIVE "${LIBCORE_ROOT}/luni/src/main/native")

set(OPENJDK_SOURCES
    ${OJLUNI_NATIVE}/Inflater.c
    ${OJLUNI_NATIVE}/Deflater.c
    ${OJLUNI_NATIVE}/CRC32.c
    ${OJLUNI_NATIVE}/Adler32.c
    ${OJLUNI_NATIVE}/jni_util.c
    ${OJLUNI_NATIVE}/jni_util_md.c
    ${OJLUNI_NATIVE}/io_util.c
    ${OJLUNI_NATIVE}/canonicalize_md.c
    ${OJLUNI_NATIVE}/FileDescriptor_md.c
    ${OJLUNI_NATIVE}/DatagramChannelImpl.c
    ${OJLUNI_NATIVE}/DatagramDispatcher.c
    ${OJLUNI_NATIVE}/Console_md.c
    ${OJLUNI_NATIVE}/IOUtil.c
    ${OJLUNI_NATIVE}/PollArrayWrapper.c
    ${OJLUNI_NATIVE}/SocketChannelImpl.c
    ${OJLUNI_NATIVE}/FileChannelImpl.c
    ${OJLUNI_NATIVE}/FileDispatcherImpl.c
    ${OJLUNI_NATIVE}/FileInputStream.c
    ${OJLUNI_NATIVE}/FileSystemPreferences.c
    ${OJLUNI_NATIVE}/EPoll.c
    ${OJLUNI_NATIVE}/EPollPort.c
    ${OJLUNI_NATIVE}/UnixAsynchronousServerSocketChannelImpl.c
    ${OJLUNI_NATIVE}/UnixAsynchronousSocketChannelImpl.c
    ${OJLUNI_NATIVE}/io_util_md.c
    ${OJLUNI_NATIVE}/NativeThread.c
    ${OJLUNI_NATIVE}/FileKey.c
    ${OJLUNI_NATIVE}/UnixFileSystem_md.c
    ${OJLUNI_NATIVE}/ObjectStreamClass.c
    ${OJLUNI_NATIVE}/ObjectOutputStream.c
    ${OJLUNI_NATIVE}/ObjectInputStream.c
    ${OJLUNI_NATIVE}/LinuxNativeDispatcher.c
    ${OJLUNI_NATIVE}/LinuxWatchService.c
    ${OJLUNI_NATIVE}/UnixCopyFile.c
    ${OJLUNI_NATIVE}/UnixNativeDispatcher.c
    ${OJLUNI_NATIVE}/InetAddress.c
    ${OJLUNI_NATIVE}/net_util.c
    ${OJLUNI_NATIVE}/net_util_md.c
    ${OJLUNI_NATIVE}/Net.c
    ${OJLUNI_NATIVE}/MappedByteBuffer.c
    ${OJLUNI_NATIVE}/Inet6Address.c
    ${OJLUNI_NATIVE}/Inet4Address.c
    ${OJLUNI_NATIVE}/linux_close.cpp
    ${OJLUNI_NATIVE}/ServerSocketChannelImpl.c
    ${OJLUNI_NATIVE}/SocketInputStream.c
    ${OJLUNI_NATIVE}/SocketOutputStream.c
    ${OJLUNI_NATIVE}/Float.c
    ${OJLUNI_NATIVE}/Double.c
    ${OJLUNI_NATIVE}/StrictMath.c
    ${OJLUNI_NATIVE}/Math.c
    ${OJLUNI_NATIVE}/ProcessEnvironment_md.c
    ${OJLUNI_NATIVE}/System.c
    ${OJLUNI_NATIVE}/Runtime.c
    ${OJLUNI_NATIVE}/UNIXProcess_md.c
    ${OJLUNI_NATIVE}/Character.cpp
    ${OJLUNI_NATIVE}/socket_tagger_util.cpp
    ${OJLUNI_NATIVE}/OnLoad.cpp
    ${OJLUNI_NATIVE}/JniConstants.cpp
    ${OJLUNI_NATIVE}/UnixDomainSockets.c
    ${OJLUNI_NATIVE}/jdk_internal_misc_VM.cpp
)

add_library(openjdk SHARED ${OPENJDK_SOURCES})

target_include_directories(openjdk
    PRIVATE
        ${OJLUNI_NATIVE}
        ${LUNI_NATIVE}
        ${ART_ROOT}/libnativehelper/include_jni
        ${ART_ROOT}/external/fdlibm
        # On OHOS, BoringSSL provides openssl/opensslv.h (no system OpenSSL in NDK)
        $<$<BOOL:${HOST_OHOS}>:${ART_ROOT}/external/boringssl/src/include>
)

# ICU: on OHOS, ICU::uc and ICU::i18n are pre-created in the parent CMakeLists.
if(NOT HOST_OHOS)
    find_package(ICU REQUIRED COMPONENTS uc i18n)
endif()

target_link_libraries(openjdk
    PRIVATE
        openjdkjvm
        androidio
        nativehelper
        log
        base
        fdlibm
        z
        ICU::uc
        ICU::i18n
)

target_compile_definitions(openjdk
    PRIVATE
        U_USING_ICU_NAMESPACE=0
        # __GLIBC__ enables glibc-specific code paths; do not set on OHOS (musl).
        $<$<NOT:$<BOOL:${HOST_OHOS}>>:__GLIBC__>
        _LARGEFILE64_SOURCE
        _GNU_SOURCE
        LINUX
)

target_compile_options(openjdk
    PRIVATE
        -Wno-unused-parameter
        -Wno-unused-variable
        -Wno-parentheses-equality
        -Wno-constant-logical-operand
        -Wno-sometimes-uninitialized
)

set_target_properties(openjdk PROPERTIES
    CXX_STANDARD 20
    CXX_STANDARD_REQUIRED ON
)

install(TARGETS openjdk
    LIBRARY DESTINATION lib
)
