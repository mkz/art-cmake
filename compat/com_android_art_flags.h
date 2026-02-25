// Stub for Android aconfig-generated flags header.
// In the Android build system, this is auto-generated from art-flags.aconfig.
// For the standalone CMake build, we provide default values.
#ifndef COM_ANDROID_ART_FLAGS_H
#define COM_ANDROID_ART_FLAGS_H

namespace com::android::art::flags {

inline bool always_enable_profile_code() { return false; }
inline bool use_generational_cmc() { return false; }
inline bool fast_baseline_compiler() { return false; }
inline bool virtual_thread_impl_v1() { return false; }
inline bool art_service_v3() { return false; }
inline bool executable_method_file_offsets() { return false; }
inline bool executable_method_file_offsets_v2() { return false; }
inline bool test() { return false; }

}  // namespace com::android::art::flags

#endif  // COM_ANDROID_ART_FLAGS_H
