# libexpat - XML parser library
#
# Built from Android's bundled expat sources.

set(EXPAT_ROOT "${ART_ROOT}/external/expat")

add_library(expat STATIC
    ${EXPAT_ROOT}/lib/xmlparse.c
    ${EXPAT_ROOT}/lib/xmlrole.c
    ${EXPAT_ROOT}/lib/xmltok.c
)

target_include_directories(expat
    PUBLIC
        ${EXPAT_ROOT}
        ${EXPAT_ROOT}/lib
)

target_compile_definitions(expat
    PRIVATE
        HAVE_EXPAT_CONFIG_H
)

target_compile_options(expat
    PRIVATE
        -fno-strict-aliasing
        -Wno-missing-prototypes
        -Wno-strict-prototypes
        -Wno-unused-parameter
)
