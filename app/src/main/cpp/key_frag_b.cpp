#include "key_frag_b.h"
#include "security_check.h"

// ---------------------------------------------------------------------------
// 凭据分片 B（构建时生成）：掩码后段存储 + key/secret 后 16 字节
//   - 掩码后段（异或 0xa5 存储），与 A 文件前段拼成完整掩码；
//   - key/secret 后半用「掩码 A 段」加密，与 A 文件互为镜像；
//   - 自校验哈希期望值在 key_vault_expected.h，防本文件被单独打补丁。
// ---------------------------------------------------------------------------

static const unsigned char MASK_B_STORED[13] = {
    0x99, 0xc4, 0xde, 0xf1, 0x9b, 0x8e, 0xd8, 0xd8, 0xf7, 0xf5, 0xe4, 0xfa, 0x9d,
};

static const unsigned char KEY_STORED_PART_B[16] = {
    0x44, 0x1f, 0x74, 0x52, 0x77, 0x61, 0x64, 0x51, 0x09, 0x62, 0x0f, 0x0a, 0x0f, 0x44, 0x1f, 0x74,
};

static const unsigned char SECRET_STORED_PART_B[16] = {
    0x44, 0x1f, 0x74, 0x52, 0x77, 0x61, 0x64, 0x51, 0x09, 0x62, 0x0f, 0x0a, 0x0f, 0x44, 0x1f, 0x74,
};

unsigned int frag_b_selfcheck() {
    unsigned int sum = 2166136261u;
    const unsigned char* all[] = { MASK_B_STORED, KEY_STORED_PART_B, SECRET_STORED_PART_B };
    const int lens[] = { 13, 16, 16 };
    for (int f = 0; f < 3; f++) {
        for (int i = 0; i < lens[f]; i++) {
            sum ^= all[f][i];
            sum *= 16777619u;
        }
    }
    return sum;
}

void mask_b_extract(char out[13]) {
    check_environment();
    if (is_environment_compromised()) {
        force_terminate_if_compromised();
        for (int i = 0; i < 13; i++) out[i] = 0;
        return;
    }
    for (int i = 0; i < 13; i++) {
        out[i] = (char)((unsigned char)MASK_B_STORED[i] ^ 0xa5);
    }
}

void key_secret_b_extract(unsigned char out_key[16], unsigned char out_secret[16]) {
    check_environment();
    if (is_environment_compromised()) {
        force_terminate_if_compromised();
        for (int i = 0; i < 16; i++) { out_key[i] = 0; out_secret[i] = 0; }
        return;
    }
    for (int i = 0; i < 16; i++) {
        out_key[i] = KEY_STORED_PART_B[i];
        out_secret[i] = SECRET_STORED_PART_B[i];
    }
}
