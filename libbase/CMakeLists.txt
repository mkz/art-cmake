# libbase - Android base utilities
#
# Provides logging, string utilities, file utilities, and other base
# functionality used throughout ART.

set(LIBBASE_ROOT "${ART_ROOT}/system/libbase")
set(FMTLIB_ROOT "${ART_ROOT}/external/fmtlib")

# Header-only interface (for targets that only need headers)
add_library(base_headers INTERFACE)
target_include_directories(base_headers
    INTERFACE
        ${LIBBASE_ROOT}/include
        ${FMTLIB_ROOT}/include
)

# Full libbase static library
set(LIBBASE_SOURCES
    ${LIBBASE_ROOT}/abi_compatibility.cpp
    ${LIBBASE_ROOT}/chrono_utils.cpp
    ${LIBBASE_ROOT}/file.cpp
    ${LIBBASE_ROOT}/hex.cpp
    ${LIBBASE_ROOT}/logging.cpp
    ${LIBBASE_ROOT}/mapped_file.cpp
    ${LIBBASE_ROOT}/parsebool.cpp
    ${LIBBASE_ROOT}/parsenetaddress.cpp
    ${LIBBASE_ROOT}/posix_strerror_r.cpp
    ${LIBBASE_ROOT}/process.cpp
    ${LIBBASE_ROOT}/properties.cpp
    ${LIBBASE_ROOT}/result.cpp
    ${LIBBASE_ROOT}/stringprintf.cpp
    ${LIBBASE_ROOT}/strings.cpp
    ${LIBBASE_ROOT}/threads.cpp
    ${LIBBASE_ROOT}/errors_unix.cpp
)

# cmsg.cpp needs <sys/socket.h> sendmsg/recvmsg (Linux/OHOS)
if(HOST_LINUX OR HOST_OHOS)
    list(APPEND LIBBASE_SOURCES ${LIBBASE_ROOT}/cmsg.cpp)
endif()

add_library(base STATIC ${LIBBASE_SOURCES})
target_include_directories(base
    PUBLIC
        ${LIBBASE_ROOT}/include
        ${FMTLIB_ROOT}/include
)
target_link_libraries(base PUBLIC log fmt)
target_compile_options(base PRIVATE
    -Wno-unused-parameter
)
