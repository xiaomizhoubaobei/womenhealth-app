#include "key_frag_a.h"
#include "security_check.h"

// ---------------------------------------------------------------------------
// 凭据分片 A（构建时生成：SPARK_* 环境变量 → CMake configure 之前写入）
//   - 26 字符掩码前段（异或 0x5a 存储），与 B 文件后段拼成完整掩码；
//   - app_id 密文用掩码 B 段加密，key/secret 前半同样用对侧段；
//   - 自校验哈希期望值在 key_vault_expected.h，防本文件被单独打补丁。
// ---------------------------------------------------------------------------

static const unsigned char MASK_A_STORED[13] = {
    0x2e, 0x75, 0x1e, 0x38, 0x1d, 0x0b, 0x0e, 0x3b, 0x63, 0x08, 0x65, 0x60, 0x65,
};

static const unsigned char APP_STORED_PART[8] = {
    0x7a, 0x20, 0x30, 0x11, 0x7f, 0x7b, 0x2d, 0x4d,
};

static const unsigned char KEY_STORED_PART_A[16] = {
    0x7a, 0x20, 0x30, 0x11, 0x13, 0x6a, 0x2d, 0x34, 0x7f, 0x1b, 0x04, 0x06, 0x15, 0x0c, 0x51, 0x4b,
};

static const unsigned char SECRET_STORED_PART_A[16] = {
    0x7a, 0x20, 0x30, 0x11, 0x13, 0x6a, 0x2d, 0x34, 0x7f, 0x03, 0x04, 0x1c, 0x6a, 0x79, 0x35, 0x56,
};

unsigned int frag_a_selfcheck() {
    unsigned int sum = 2166136261u;
    const unsigned char* all[] = { MASK_A_STORED, APP_STORED_PART,
                                   KEY_STORED_PART_A, SECRET_STORED_PART_A };
    const int lens[] = { 13, 8, 16, 16 };
    for (int f = 0; f < 4; f++) {
        for (int i = 0; i < lens[f]; i++) {
            sum ^= all[f][i];
            sum *= 16777619u;
        }
    }
    return sum;
}

void mask_a_extract(char out[13]) {
    check_environment();
    if (is_environment_compromised()) {
        force_terminate_if_compromised();
        for (int i = 0; i < 13; i++) out[i] = 0;
        return;
    }
    for (int i = 0; i < 13; i++) {
        out[i] = (char)((unsigned char)MASK_A_STORED[i] ^ 0x5a);
    }
}

void app_stored_extract(unsigned char out[8]) {
    check_environment();
    if (is_environment_compromised()) {
        force_terminate_if_compromised();
        for (int i = 0; i < 8; i++) out[i] = 0;
        return;
    }
    for (int i = 0; i < 8; i++) {
        out[i] = APP_STORED_PART[i];
    }
}

void key_secret_a_extract(unsigned char out_key[16], unsigned char out_secret[16]) {
    check_environment();
    if (is_environment_compromised()) {
        force_terminate_if_compromised();
        for (int i = 0; i < 16; i++) { out_key[i] = 0; out_secret[i] = 0; }
        return;
    }
    for (int i = 0; i < 16; i++) {
        out_key[i] = KEY_STORED_PART_A[i];
        out_secret[i] = SECRET_STORED_PART_A[i];
    }
}
