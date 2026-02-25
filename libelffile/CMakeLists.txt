# libelffile - ELF File Handling Library
#
# Provides ELF file writing and stream utilities.

set(LIBELFFILE_ROOT "${ART_ROOT}/art/libelffile")

# ELF file sources
set(LIBELFFILE_SOURCES
    ${LIBELFFILE_ROOT}/elf/xz_utils.cc
    ${LIBELFFILE_ROOT}/stream/buffered_output_stream.cc
    ${LIBELFFILE_ROOT}/stream/file_output_stream.cc
    ${LIBELFFILE_ROOT}/stream/output_stream.cc
    ${LIBELFFILE_ROOT}/stream/vector_output_stream.cc
)

# Create libelffile static library
add_library(elffile STATIC ${LIBELFFILE_SOURCES})

target_include_directories(elffile
    PUBLIC
        ${LIBELFFILE_ROOT}
        ${ART_ROOT}/art
)

target_link_libraries(elffile
    PUBLIC
        artbase
        lzma
)

target_compile_options(elffile
    PRIVATE
        -Wno-unused-parameter
)

set_target_properties(elffile PROPERTIES
    CXX_STANDARD 20
    CXX_STANDARD_REQUIRED ON
)
