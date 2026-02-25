# liblog - Android logging library (host build)
#
# This is a simplified stub implementation of liblog for host builds.
# It provides the __android_log_* functions used by libnativehelper and dalvikvm.
#
# On actual Android devices, the full liblog from system/logging/liblog is used.
# On OHOS, log output is routed to HiLog via OH_LOG_Print().

set(LIBLOG_ROOT "${ART_ROOT}/system/logging/liblog")

# Select platform-specific log backend
if(HOST_OHOS)
    set(LIBLOG_SOURCES ${CMAKE_CURRENT_SOURCE_DIR}/log_stub_ohos.cpp)
else()
    set(LIBLOG_SOURCES ${CMAKE_CURRENT_SOURCE_DIR}/log_stub.cpp)
endif()

# Create liblog static library
add_library(log STATIC ${LIBLOG_SOURCES})

target_include_directories(log
    PUBLIC
        ${LIBLOG_ROOT}/include
)

target_compile_definitions(log
    PRIVATE
        -DFAKE_LOG_DEVICE=1
)

# On OHOS, link HiLog NDK library
if(HOST_OHOS)
    target_link_libraries(log PRIVATE hilog_ndk.z)
endif()

# Export liblog headers
add_library(log_headers INTERFACE)
target_include_directories(log_headers
    INTERFACE
        ${LIBLOG_ROOT}/include
)
