/*
 * liblog stub for OpenHarmony (OHOS) builds
 *
 * Provides the __android_log_* functions needed by ART, routing output
 * to OHOS HiLog via OH_LOG_Print(). Same extern "C" API as log_stub.cpp.
 *
 * HiLog domain 0x0A27 is an arbitrary value chosen to identify ART log messages.
 */

#include <android/log.h>
#include <stdarg.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include <hilog/log.h>

// HiLog domain for ART (arbitrary, "ART" = 0x0A27)
static constexpr unsigned int kHiLogDomain = 0x0A27;

// Map Android log priority to HiLog LogLevel
static LogLevel android_to_hilog_level(int priority) {
    switch (priority) {
        case ANDROID_LOG_VERBOSE:
        case ANDROID_LOG_DEBUG:
            return LOG_DEBUG;
        case ANDROID_LOG_INFO:
        case ANDROID_LOG_DEFAULT:
            return LOG_INFO;
        case ANDROID_LOG_WARN:
            return LOG_WARN;
        case ANDROID_LOG_ERROR:
            return LOG_ERROR;
        case ANDROID_LOG_FATAL:
            return LOG_FATAL;
        default:
            return LOG_INFO;
    }
}

// Map Android log priorities to strings (for fallback/aborter messages)
static const char* priority_to_string(int priority) {
    switch (priority) {
        case ANDROID_LOG_VERBOSE: return "V";
        case ANDROID_LOG_DEBUG:   return "D";
        case ANDROID_LOG_INFO:    return "I";
        case ANDROID_LOG_WARN:    return "W";
        case ANDROID_LOG_ERROR:   return "E";
        case ANDROID_LOG_FATAL:   return "F";
        default:                  return "?";
    }
}

static int32_t g_minimum_priority = ANDROID_LOG_DEFAULT;
static __android_logger_function g_logger = nullptr;  // nullptr = use HiLog directly
static __android_aborter_function g_aborter = __android_log_default_aborter;
static char g_default_tag[128] = "";

extern "C" {

void __android_log_stderr_logger(const struct __android_log_message* log_message) {
    const char* pri_str = priority_to_string(log_message->priority);
    const char* tag = log_message->tag ? log_message->tag : "?";
    const char* msg = log_message->message ? log_message->message : "";
    FILE* out = (log_message->priority >= ANDROID_LOG_WARN) ? stderr : stdout;
    fprintf(out, "%s/%s: %s\n", pri_str, tag, msg);
    fflush(out);
}

static void hilog_logger(const struct __android_log_message* log_message) {
    const char* tag = log_message->tag ? log_message->tag : "ART";
    const char* msg = log_message->message ? log_message->message : "";
    LogLevel level = android_to_hilog_level(log_message->priority);
    OH_LOG_Print(LOG_APP, level, kHiLogDomain, tag, "%{public}s", msg);
}

void __android_log_write_log_message(struct __android_log_message* log_message) {
    if (g_logger) {
        g_logger(log_message);
    } else {
        hilog_logger(log_message);
    }
}

int __android_log_write(int priority, const char* tag, const char* msg) {
    struct __android_log_message log_message = {
        sizeof(struct __android_log_message), LOG_ID_DEFAULT,
        priority, tag, nullptr, 0, msg};
    __android_log_write_log_message(&log_message);
    return 0;
}

int __android_log_print(int priority, const char* tag, const char* fmt, ...) {
    va_list args;
    va_start(args, fmt);
    int result = __android_log_vprint(priority, tag, fmt, args);
    va_end(args);
    return result;
}

int __android_log_vprint(int priority, const char* tag, const char* fmt, va_list args) {
    char buf[4096];
    vsnprintf(buf, sizeof(buf), fmt, args);
    return __android_log_write(priority, tag, buf);
}

void __android_log_assert(const char* cond, const char* tag, const char* fmt, ...) {
    char buf[4096];

    if (fmt) {
        va_list args;
        va_start(args, fmt);
        vsnprintf(buf, sizeof(buf), fmt, args);
        va_end(args);
    } else {
        snprintf(buf, sizeof(buf), "Assertion failed: %s", cond ? cond : "<?>");
    }

    __android_log_write(ANDROID_LOG_FATAL, tag, buf);
    __android_log_call_aborter(buf);
    abort(); // unreachable, but satisfies noreturn
}

int __android_log_is_loggable(int priority, const char* /*tag*/, int /*default_priority*/) {
    int min_prio = (g_minimum_priority == ANDROID_LOG_DEFAULT) ? ANDROID_LOG_INFO : g_minimum_priority;
    return priority >= min_prio;
}

int __android_log_is_loggable_len(int priority, const char* /*tag*/, size_t /*len*/,
                                   int /*default_priority*/) {
    int min_prio = (g_minimum_priority == ANDROID_LOG_DEFAULT) ? ANDROID_LOG_INFO : g_minimum_priority;
    return priority >= min_prio;
}

int32_t __android_log_set_minimum_priority(int32_t priority) {
    int32_t old = g_minimum_priority;
    g_minimum_priority = priority;
    return old;
}

int32_t __android_log_get_minimum_priority(void) {
    return g_minimum_priority;
}

void __android_log_set_default_tag(const char* tag) {
    if (tag) {
        snprintf(g_default_tag, sizeof(g_default_tag), "%s", tag);
    }
}

void __android_log_set_logger(__android_logger_function logger) {
    g_logger = logger;
}

void __android_log_set_aborter(__android_aborter_function aborter) {
    g_aborter = aborter;
}

void __android_log_call_aborter(const char* abort_message) {
    if (g_aborter) {
        g_aborter(abort_message);
    } else {
        __android_log_default_aborter(abort_message);
    }
}

void __android_log_default_aborter(const char* abort_message) {
    // Also send to HiLog so it appears in device logs
    OH_LOG_Print(LOG_APP, LOG_FATAL, kHiLogDomain, "ART",
                 "abort: %{public}s", abort_message ? abort_message : "(no message)");
    fprintf(stderr, "liblog: abort: %s\n", abort_message ? abort_message : "(no message)");
    abort();
}

// Security logging (stub)
int __android_log_security() {
    return 0;
}

int __android_log_buf_write(int /*log_id*/, int priority, const char* tag, const char* msg) {
    return __android_log_write(priority, tag, msg);
}

int __android_log_buf_print(int /*log_id*/, int priority, const char* tag, const char* fmt, ...) {
    va_list args;
    va_start(args, fmt);
    int result = __android_log_vprint(priority, tag, fmt, args);
    va_end(args);
    return result;
}

// Event/binary logging (stubs)
int __android_log_error_write(int tag, const char* /*subTag*/, int32_t /*uid*/,
                               const char* /*data*/, uint32_t /*dataLen*/) {
    (void)tag;
    return 0;
}

int __android_log_bwrite(int32_t /*tag*/, const void* /*payload*/, size_t /*len*/) {
    return 0;
}

int __android_log_btwrite(int32_t /*tag*/, char /*type*/, const void* /*payload*/, size_t /*len*/) {
    return 0;
}

int __android_log_bswrite(int32_t /*tag*/, const char* /*payload*/) {
    return 0;
}

int __android_log_stats_bwrite(int32_t /*tag*/, const void* /*payload*/, size_t /*len*/) {
    return 0;
}

void __android_log_close(void) {
}

int __android_log_is_debuggable(void) {
    return 0;
}

void __android_log_logd_logger(const struct __android_log_message* log_message) {
    hilog_logger(log_message);
}

int __android_log_security_bwrite(int32_t /*tag*/, const void* /*payload*/, size_t /*len*/) {
    return 0;
}

int __android_log_security_bswrite(int32_t /*tag*/, const char* /*payload*/) {
    return 0;
}

}  // extern "C"
