/*
 * ART Runtime Exports
 *
 * This file provides the main entry points for libart.so that are
 * called by dalvikvm via JniInvocation.
 *
 * These are implemented in the runtime but we need to ensure they're
 * exported from the shared library.
 */

// Forward declarations - these are defined in art/runtime/jni/java_vm_ext.cc
extern "C" {

// JNI Invocation API functions that must be exported
// These are already implemented in the runtime, this file just ensures
// they are included when creating the shared library.

}  // extern "C"

// Empty implementation - the actual code comes from art-runtime
// This file is just needed to create the shared library target
