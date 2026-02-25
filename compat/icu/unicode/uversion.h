// Minimal uversion.h for OHOS cross-compilation.
//
// The OHOS NDK does not ship uversion.h (it is not in the 29 public ICU
// headers exported by the SDK).  This stub provides the types and function
// declarations that libcore_icu_ICU.cpp needs.
//
// All symbols declared here are implemented in the OHOS device's libicu.so
// and are link-compatible (same C ABI) with this declaration.

#ifndef UVERSION_H
#define UVERSION_H

#include <stdint.h>         // uint8_t
#include "unicode/umachine.h"  // U_STABLE, U_EXPORT2, U_CAPI

/** Number of uint8_t entries in a UVersionInfo array. @stable ICU 2.4 */
#define U_MAX_VERSION_LENGTH 4

/**
 * The maximum length of a UVersionInfo string, including the null terminator.
 * Format: "major.minor.milli.micro\0"  (e.g. "63.1.0.0\0")
 * @stable ICU 2.4
 */
#define U_MAX_VERSION_STRING_LENGTH 20

/**
 * Four-byte array that holds an ICU version number.
 * UVersionInfo[0]=major, [1]=minor, [2]=milli, [3]=micro.
 * @stable ICU 2.4
 */
typedef uint8_t UVersionInfo[U_MAX_VERSION_LENGTH];

#ifdef __cplusplus
extern "C" {
#endif

/**
 * Convert a UVersionInfo array to a human-readable dot-separated string.
 * @param versionArray  the version info to convert
 * @param versionString output buffer, must be >= U_MAX_VERSION_STRING_LENGTH
 * @stable ICU 2.4
 */
U_STABLE void U_EXPORT2
u_versionToString(const UVersionInfo versionArray, char* versionString);

/**
 * Get the ICU release version.
 * @param versionArray  output: receives the ICU version
 * @stable ICU 2.4
 */
U_STABLE void U_EXPORT2
u_getVersion(UVersionInfo versionArray);

/**
 * Get the Unicode standard version that the current ICU release implements.
 * @param versionArray  output: receives the Unicode version
 * @stable ICU 2.4
 */
U_STABLE void U_EXPORT2
u_getUnicodeVersion(UVersionInfo versionArray);

#ifdef __cplusplus
}
#endif

#endif  // UVERSION_H
