/*
 * icu_compat_ohos.c - ICU functions absent from the OHOS NDK link stub.
 *
 * The OHOS NDK's libicu.so exports only 29 public C-API symbols.  The four
 * functions below exist in the on-device libicu.so but are not in the NDK
 * link-time stub, causing undefined-symbol link errors.
 *
 * Solution: define them here with hidden visibility so that:
 *   - lld resolves the references at link time (no undefined-symbol error)
 *   - The symbols are NOT exported from javacore.so (no conflict with
 *     libicu.so's own definitions at runtime)
 *   - Calls from within javacore.so use these implementations directly
 *     (resolved at link time, not via PLT)
 *
 * Version numbers reported here (ICU 69 / Unicode 14.0 / CLDR 41) are
 * approximate; exact values depend on the OHOS release.  They only affect
 * the strings returned by libcore.icu.ICU.getIcuVersion() etc., which do
 * not influence correctness for standard Java execution.
 */

#include <stdio.h>
#include <stdint.h>

/* Resolve internally; do not re-export from javacore.so. */
#define ICU_COMPAT_HIDDEN __attribute__((visibility("hidden")))

/*
 * UVersionInfo = uint8_t[4].  In C function parameters, arrays decay to
 * pointers, so these signatures are equivalent to (uint8_t*, ...) at the
 * ABI level — which matches what the caller (libcore_icu_ICU.cpp) passes.
 */
typedef uint8_t UVersionInfo[4];
typedef int     UErrorCode;   /* ICU enum; int-compatible at ABI level */

ICU_COMPAT_HIDDEN void
u_versionToString(const uint8_t* versionArray, char* versionString)
{
    if (versionArray && versionString)
        snprintf(versionString, 20, "%u.%u.%u.%u",
                 versionArray[0], versionArray[1],
                 versionArray[2], versionArray[3]);
}

ICU_COMPAT_HIDDEN void
u_getVersion(uint8_t* versionArray)
{
    if (!versionArray) return;
    versionArray[0] = 69;   /* ICU 69.1 */
    versionArray[1] = 1;
    versionArray[2] = 0;
    versionArray[3] = 0;
}

ICU_COMPAT_HIDDEN void
u_getUnicodeVersion(uint8_t* versionArray)
{
    if (!versionArray) return;
    versionArray[0] = 14;   /* Unicode 14.0 */
    versionArray[1] = 0;
    versionArray[2] = 0;
    versionArray[3] = 0;
}

ICU_COMPAT_HIDDEN void
ulocdata_getCLDRVersion(uint8_t* versionArray, UErrorCode* status)
{
    if (!versionArray) return;
    versionArray[0] = 41;   /* CLDR 41 (paired with ICU 70) */
    versionArray[1] = 0;
    versionArray[2] = 0;
    versionArray[3] = 0;
    /* Leave *status unchanged; caller initialises it to U_ZERO_ERROR. */
    (void)status;
}
