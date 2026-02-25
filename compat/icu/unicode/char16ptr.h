// Minimal char16ptr.h for OHOS cross-compilation.
//
// The OHOS NDK ships only the ICU C API (U_SHOW_CPLUSPLUS_API=0), so
// char16ptr.h is absent from the sysroot.  This stub provides the two
// things libcore's native code actually uses:
//   icu::Char16Ptr  – wraps jchar* (uint16_t*) as char16_t*
//   toUCharPtr / toChar16Ptr – bit-cast conversion helpers
//
// Deliberately does NOT include unicode/utypes.h (which would set
// U_SHOW_CPLUSPLUS_API=0 before the class definitions compile) and
// does NOT include C++ stdlib headers (<cstddef>, <string_view>, etc.)
// so it is safe with the OHOS clang -nostdinc++ cross-compile flags.
//
// This file is placed in cmake/compat/icu/unicode/ which is added as a
// non-sysroot -I path; it takes priority over the OHOS sysroot's
// (absent) char16ptr.h without triggering sysroot re-rooting.

#ifndef __CHAR16PTR_H__
#define __CHAR16PTR_H__

// umachine.h is a C-only header that defines UChar and U_CHAR16_IS_TYPEDEF.
// It does NOT include utypes.h or uconfig.h, so it will not set
// U_SHOW_CPLUSPLUS_API=0.
#include "unicode/umachine.h"

// Anti-aliasing barrier (same definition as the real char16ptr.h).
#ifdef U_ALIASING_BARRIER
    // already defined elsewhere
#elif defined(__clang__) || defined(__GNUC__)
#   define U_ALIASING_BARRIER(ptr) asm volatile("" : : "rm"(ptr) : "memory")
#else
#   define U_ALIASING_BARRIER(ptr)
#endif

#ifdef __cplusplus

namespace icu {

/**
 * Minimal char16_t pointer wrapper.
 * Accepts char16_t* directly; also accepts uint16_t* (= jchar*) when
 * char16_t is a distinct type (U_CHAR16_IS_TYPEDEF == 0, the case on
 * OHOS/modern clang with C++11+).
 */
class Char16Ptr final {
public:
    inline explicit Char16Ptr(char16_t* p) : p_(p) {}

#if !U_CHAR16_IS_TYPEDEF
    // Accept jchar* (uint16_t*) when char16_t != uint16_t.
    inline explicit Char16Ptr(uint16_t* p)
        : p_(reinterpret_cast<char16_t*>(p)) {}
#endif

    inline char16_t* get() const { return p_; }

private:
    char16_t* p_;
};

// Conversion helpers: char16_t* <-> UChar* (bit-compatible on all ICU platforms).

inline UChar* toUCharPtr(char16_t* p) {
    U_ALIASING_BARRIER(p);
    return reinterpret_cast<UChar*>(p);
}
inline const UChar* toUCharPtr(const char16_t* p) {
    U_ALIASING_BARRIER(p);
    return reinterpret_cast<const UChar*>(p);
}
inline char16_t* toChar16Ptr(UChar* p) {
    U_ALIASING_BARRIER(p);
    return reinterpret_cast<char16_t*>(p);
}
inline const char16_t* toChar16Ptr(const UChar* p) {
    U_ALIASING_BARRIER(p);
    return reinterpret_cast<const char16_t*>(p);
}

}  // namespace icu

#endif  // __cplusplus
#endif  // __CHAR16PTR_H__
