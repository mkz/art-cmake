// Minimal ulocdata.h for OHOS cross-compilation.
//
// The OHOS NDK does not ship ulocdata.h.  This stub provides the single
// function that libcore_icu_ICU.cpp uses: ulocdata_getCLDRVersion().
//
// The function is implemented in the OHOS device's libicu.so.

#ifndef __ULOCDATA_H__
#define __ULOCDATA_H__

#include "unicode/utypes.h"   // UErrorCode (C-API include, safe on OHOS)
#include "unicode/uversion.h" // UVersionInfo (our stub)

/** Opaque type for locale data; not used directly by libcore. */
struct ULocaleData;
typedef struct ULocaleData ULocaleData;

#ifdef __cplusplus
extern "C" {
#endif

/**
 * Fill versionArray with the CLDR version used by the current ICU build.
 * @param versionArray  output: CLDR version (4 bytes)
 * @param status        input/output: ICU error code
 * @stable ICU 3.4
 */
U_STABLE void U_EXPORT2
ulocdata_getCLDRVersion(UVersionInfo versionArray, UErrorCode* status);

#ifdef __cplusplus
}
#endif

#endif  // __ULOCDATA_H__
