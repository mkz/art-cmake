/*
 * Compatibility shims for BoringSSL functions not available in OpenSSL.
 *
 * Android's libcore uses BoringSSL (Android's OpenSSL fork) which has
 * BN_le2bn() and BN_bn2le_padded() for little-endian BIGNUM conversion.
 * System OpenSSL only provides big-endian BN_bin2bn()/BN_bn2bin().
 * These shims bridge the gap.
 */

#include <openssl/bn.h>
#include <string.h>

/* BN_le2bn: Convert little-endian bytes to BIGNUM */
BIGNUM *BN_le2bn(const uint8_t *in, size_t len, BIGNUM *ret) {
    /* Reverse to big-endian, then use BN_bin2bn */
    uint8_t *buf = (uint8_t *)malloc(len);
    if (!buf) return NULL;

    for (size_t i = 0; i < len; i++) {
        buf[i] = in[len - 1 - i];
    }

    /* Strip leading zeros from big-endian form */
    size_t offset = 0;
    while (offset < len && buf[offset] == 0) offset++;

    BIGNUM *result;
    if (offset == len) {
        /* Value is zero */
        result = ret ? ret : BN_new();
        if (result) BN_zero(result);
    } else {
        result = BN_bin2bn(buf + offset, len - offset, ret);
    }

    free(buf);
    return result;
}

/* BN_bn2le_padded: Serialize BIGNUM to little-endian bytes with padding */
int BN_bn2le_padded(uint8_t *out, size_t len, const BIGNUM *in) {
    /* Get big-endian bytes */
    size_t bn_len = BN_num_bytes(in);
    if (bn_len > len) return 0;

    /* Zero the output buffer */
    memset(out, 0, len);

    if (bn_len == 0) return 1;

    /* Write big-endian into a temp buffer */
    uint8_t *buf = (uint8_t *)malloc(bn_len);
    if (!buf) return 0;

    BN_bn2bin(in, buf);

    /* Reverse into output (little-endian) */
    for (size_t i = 0; i < bn_len; i++) {
        out[i] = buf[bn_len - 1 - i];
    }

    free(buf);
    return 1;
}
