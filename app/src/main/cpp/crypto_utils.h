#pragma once

#include <string>
#include <stddef.h>

// ---------------------------------------------------------
// Memory Wiping, Encoding & Cryptography Utilities
// ---------------------------------------------------------

void secure_wipe(char* buf, size_t len);
void secure_wipe_string(std::string& str);

std::string base64_encode(const unsigned char* bytes_to_encode, unsigned int in_len);
std::string url_encode(const std::string& value);
void hmac_sha256(
    const unsigned char* key,
    size_t key_len,
    const unsigned char* data,
    size_t data_len,
    unsigned char* mac
);
