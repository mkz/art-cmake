# libziparchive - ZIP archive handling library

set(ZIPARCHIVE_ROOT "${ART_ROOT}/system/libziparchive")

set(LIBZIPARCHIVE_SOURCES
    ${ZIPARCHIVE_ROOT}/zip_archive.cc
    ${ZIPARCHIVE_ROOT}/zip_archive_stream_entry.cc
    ${ZIPARCHIVE_ROOT}/zip_cd_entry_map.cc
    ${ZIPARCHIVE_ROOT}/zip_error.cpp
    ${ZIPARCHIVE_ROOT}/zip_writer.cc
)

add_library(ziparchive STATIC ${LIBZIPARCHIVE_SOURCES})

target_include_directories(ziparchive
    PUBLIC
        ${ZIPARCHIVE_ROOT}/include
        ${ZIPARCHIVE_ROOT}/incfs_support/include
        ${ART_ROOT}/external/googletest/googletest/include
    PRIVATE
        ${ZIPARCHIVE_ROOT}
)

target_compile_definitions(ziparchive
    PUBLIC
        # Disable callback API to avoid incfs_support dependencies
        ZIPARCHIVE_DISABLE_CALLBACK_API=1
)

target_link_libraries(ziparchive
    PUBLIC
        base_headers
        log
        z
)

target_compile_options(ziparchive
    PRIVATE
        -Wno-unused-parameter
        -Wno-sign-compare
)

set_target_properties(ziparchive PROPERTIES
    CXX_STANDARD 20
    CXX_STANDARD_REQUIRED ON
)
