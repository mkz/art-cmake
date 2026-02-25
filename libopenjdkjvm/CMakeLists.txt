# libopenjdkjvm - Bridge between OpenJDK native code and ART runtime
#
# Implements the JVM interface (jvm.h) that libopenjdk calls into.

set(OPENJDKJVM_ROOT "${ART_ROOT}/art/openjdkjvm")
set(LIBCORE_ROOT "${ART_ROOT}/libcore")

add_library(openjdkjvm SHARED
    ${OPENJDKJVM_ROOT}/OpenjdkJvm.cc
)

target_include_directories(openjdkjvm
    PRIVATE
        ${LIBCORE_ROOT}/ojluni/src/main/native
        ${ART_ROOT}/art/runtime
        ${ART_ROOT}/art/libartbase
        ${ART_ROOT}/libnativehelper/include_jni
)

target_link_libraries(openjdkjvm
    PRIVATE
        art-shared
        artbase
        dexfile
        nativehelper
        log
        base
)

target_compile_options(openjdkjvm
    PRIVATE
        -Wno-unused-parameter
)

set_target_properties(openjdkjvm PROPERTIES
    CXX_STANDARD 20
    CXX_STANDARD_REQUIRED ON
)

install(TARGETS openjdkjvm
    LIBRARY DESTINATION lib
)
