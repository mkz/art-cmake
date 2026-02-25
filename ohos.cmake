# ohos.cmake - OpenHarmony (OHOS) platform configuration
#
# Included when CMAKE_SYSTEM_NAME == "OHOS" (set by the OHOS toolchain file).
# The OHOS SDK toolchain already sets up the compiler, sysroot, and defines __MUSL__.

message(STATUS "Configuring for OpenHarmony (OHOS) target")

add_definitions(-D__OHOS__)

# The OHOS toolchain file passes --gcc-toolchain to clang, which clang ignores.
# Suppress the resulting warning.
add_compile_options(-Wno-unused-command-line-argument)
