// Compatibility header for building ART with newer toolchains.
// Force-included in all C++ compilations via -include flag.
#ifndef ART_COMPAT_GLOBAL_H
#define ART_COMPAT_GLOBAL_H

// Ensure _GNU_SOURCE is defined before any system headers.
// This is needed on newer glibc to expose siginfo_t, struct sigaction,
// and other POSIX types from <signal.h> and <ucontext.h>.
#ifndef _GNU_SOURCE
#define _GNU_SOURCE
#endif

#include <signal.h>

#ifdef __cplusplus
// Newer libstdc++ (GCC 14+) only defines nullptr_t in std::,
// but the ART codebase uses unqualified nullptr_t.
#include <cstddef>
// Ensure malloc/free are visible. Some libc++ headers (used by fmtlib etc.)
// reference malloc/free but don't include <cstdlib> themselves.
#include <cstdlib>
using std::nullptr_t;
#endif

#endif  // ART_COMPAT_GLOBAL_H
