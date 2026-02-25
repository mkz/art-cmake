/*
 * Simplified JNIHelp stub for host builds
 *
 * This provides the JNI helper functions needed by dalvikvm for host builds.
 * The C implementations are stubbed out since dalvikvm primarily uses the
 * C++ header-only implementations from JNIHelp.h.
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <android/log.h>
#include <jni.h>

/* These C functions are only needed if JNIHelp.h is included from C code.
 * For dalvikvm (C++), the header-only implementations are used instead.
 * Provide stubs here for link compatibility. */

int jniRegisterNativeMethods(JNIEnv* env, const char* className,
                             const JNINativeMethod* gMethods, int numMethods) {
    jclass clazz = (*env)->FindClass(env, className);
    if (clazz == NULL) {
        __android_log_print(ANDROID_LOG_ERROR, "JNIHelp",
                           "Unable to find class '%s'", className);
        return -1;
    }
    int result = (*env)->RegisterNatives(env, clazz, gMethods, numMethods);
    (*env)->DeleteLocalRef(env, clazz);
    return result;
}

void jniLogException(JNIEnv* env, int priority, const char* tag, jthrowable thrown) {
    (void)env;
    __android_log_print(priority, tag, "Exception: %p", (void*)thrown);
}

int jniThrowException(JNIEnv* env, const char* className, const char* msg) {
    jclass exceptionClass = (*env)->FindClass(env, className);
    if (exceptionClass == NULL) {
        return -1;
    }
    int result = (*env)->ThrowNew(env, exceptionClass, msg);
    (*env)->DeleteLocalRef(env, exceptionClass);
    return result;
}

int jniThrowNullPointerException(JNIEnv* env, const char* msg) {
    return jniThrowException(env, "java/lang/NullPointerException", msg);
}
