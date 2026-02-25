// Compatibility header for zlib const-correctness issues
// zlib's z_stream.next_in is Bytef* (non-const) but we often have const data

#ifndef ZLIB_COMPAT_H
#define ZLIB_COMPAT_H

#include <zlib.h>

// Helper to set next_in with const data (zlib historically didn't use const)
inline void zstream_set_input(z_stream* strm, const uint8_t* data, uInt size) {
    strm->next_in = const_cast<Bytef*>(data);
    strm->avail_in = size;
}

#endif // ZLIB_COMPAT_H
