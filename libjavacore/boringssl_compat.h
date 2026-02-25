/*
 * Declarations for BoringSSL functions not available in OpenSSL.
 * Implementations are in boringssl_compat.c.
 */
#ifndef BORINGSSL_COMPAT_H
#define BORINGSSL_COMPAT_H

#include <openssl/bn.h>

#ifdef __cplusplus
extern "C" {
#endif

BIGNUM *BN_le2bn(const uint8_t *in, size_t len, BIGNUM *ret);
int BN_bn2le_padded(uint8_t *out, size_t len, const BIGNUM *in);

#ifdef __cplusplus
}
#endif

#endif  /* BORINGSSL_COMPAT_H */
