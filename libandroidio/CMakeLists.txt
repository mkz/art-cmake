# libandroidio - Async close monitor for I/O
#
# Provides AsynchronousCloseMonitor used by libjavacore and libopenjdk.

set(LIBCORE_ROOT "${ART_ROOT}/libcore")

add_library(androidio SHARED
    ${LIBCORE_ROOT}/luni/src/main/native/AsynchronousCloseMonitor.cpp
)

target_include_directories(androidio
    PRIVATE
        ${LIBCORE_ROOT}/luni/src/main/native
)

target_link_libraries(androidio
    PRIVATE
        log
)

target_compile_options(androidio
    PRIVATE
        -Wno-unused-parameter
)

set_target_properties(androidio PROPERTIES
    CXX_STANDARD 20
    CXX_STANDARD_REQUIRED ON
)

install(TARGETS androidio
    LIBRARY DESTINATION lib
)
