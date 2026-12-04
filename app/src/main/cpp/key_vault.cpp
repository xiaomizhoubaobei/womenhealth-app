#include "key_vault.h"
#include "key_frag_a.h"
#include "key_frag_b.h"
#include "key_vault_expected.h"
#include "security_check.h"
#include "crypto_utils.h"

// ---------------------------------------------------------------------------
// 凭据编排器（key_vault.cpp）
//
// 设计：真实凭据密文拆在 key_frag_a.cpp / key_frag_b.cpp 两份 TU 中，
// 26 字符掩码也拆两段分别存放。这三份文件（两份分片 + 期望值头）
// 由 Gradle 任务 generateSparkFragments 在构建时从环境变量
// （SPARK_APP_ID / SPARK_API_KEY / SPARK_API_SECRET）生成，不入库。
// 本地无凭据时生成 FAKE 占位版本，编译链路不回退。
// 本文件只做跨文件拼装与自校验：
//   1. 两份分片各自自校验哈希必须等于 key_vault_expected.h 中的期望值
//      （防单文件打补丁）；
//   2. 掩码两段拼接成 26 字符完整掩码；
//   3. 分片密文先与「另一侧掩码段」异或还原 stored，直接即明文；
//   4. 任一环节失败 → 凭据写 FAKE，环境检测照旧生效。
// ---------------------------------------------------------------------------

// 完整性状态：分片校验不过即置位，后续所有取数走 FAKE
static bool fragments_ok = false;

// 拼装 26 字符完整掩码：A 段（含最长 13）+ B 段（后 13）
static void build_full_mask(char xk[26]) {
    mask_a_extract(xk);
    mask_b_extract(xk + 13);
}

void key_vault_init() {
    check_environment();
    if (is_environment_compromised()) {
        force_terminate_if_compromised();
        fragments_ok = false;
        return;
    }
    if (frag_a_selfcheck() != FRAG_A_EXPECTED || frag_b_selfcheck() != FRAG_B_EXPECTED) {
        // 分片被篡改：置失败状态，后续取数全零
        fragments_ok = false;
        return;
    }
    fragments_ok = true;
}

void get_app_id(char* out_buf) {
    if (!fragments_ok) {
        out_buf[0] = 'F'; out_buf[1] = 'A'; out_buf[2] = 'K'; out_buf[3] = 'E'; out_buf[4] = '\0';
        return;
    }

    unsigned char stored[8];
    app_stored_extract(stored);

    char xk[26];
    build_full_mask(xk);

    // A 文件中的 app_id 密文用掩码 B 段加密：解码同样异或 B 段
    for (int i = 0; i < 8; i++) {
        out_buf[i] = (char)(stored[i] ^ xk[13 + (i % 13)]);
    }
    out_buf[8] = '\0';

    secure_wipe((char*)stored, 8);
    secure_wipe(xk, 26);
}

void get_api_key(char* out_buf) {
    if (!fragments_ok) {
        out_buf[0] = 'F'; out_buf[1] = 'A'; out_buf[2] = 'K'; out_buf[3] = 'E'; out_buf[4] = '\0';
        return;
    }

    // 分片库存的是 stored ^ 对侧掩码段：A 文件存前半（异或掩码 B 段），
    // B 文件存后半（异或掩码 A 段），拼装出完整 stored
    unsigned char ka[16], sa[16], kb[16], sb[16];
    key_secret_a_extract(ka, sa);
    key_secret_b_extract(kb, sb);

    char xk[26];
    build_full_mask(xk);

    // 分片存的是「明文 ^ 对侧段」：与对侧段异或一次即得明文，无需再异或完整掩码
    unsigned char key_stored[32], secret_stored[32];
    for (int i = 0; i < 16; i++) {
        key_stored[i]     = (unsigned char)(ka[i] ^ xk[13 + (i % 13)]);
        key_stored[16+i]  = (unsigned char)(kb[i] ^ xk[i % 13]);
        secret_stored[i]  = (unsigned char)(sa[i] ^ xk[13 + (i % 13)]);
        secret_stored[16+i] = (unsigned char)(sb[i] ^ xk[i % 13]);
    }

    for (int i = 0; i < 32; i++) {
        out_buf[i] = (char)key_stored[i];
    }
    out_buf[32] = '\0';

    secure_wipe((char*)ka, 16); secure_wipe((char*)sa, 16);
    secure_wipe((char*)kb, 16); secure_wipe((char*)sb, 16);
    secure_wipe((char*)key_stored, 32);
    secure_wipe((char*)secret_stored, 32);
    secure_wipe(xk, 26);
}

void get_api_secret(char* out_buf) {
    if (!fragments_ok) {
        out_buf[0] = 'F'; out_buf[1] = 'A'; out_buf[2] = 'K'; out_buf[3] = 'E'; out_buf[4] = '\0';
        return;
    }

    unsigned char ka[16], sa[16], kb[16], sb[16];
    key_secret_a_extract(ka, sa);
    key_secret_b_extract(kb, sb);

    char xk[26];
    build_full_mask(xk);

    // 分片存的是「明文 ^ 对侧段」：异或一次即得明文，无需再异或完整掩码
    unsigned char secret_stored[32];
    for (int i = 0; i < 16; i++) {
        secret_stored[i]     = (unsigned char)(sa[i] ^ xk[13 + (i % 13)]);
        secret_stored[16+i]  = (unsigned char)(sb[i] ^ xk[i % 13]);
    }

    for (int i = 0; i < 32; i++) {
        out_buf[i] = (char)secret_stored[i];
    }
    out_buf[32] = '\0';

    secure_wipe((char*)ka, 16); secure_wipe((char*)sa, 16);
    secure_wipe((char*)kb, 16); secure_wipe((char*)sb, 16);
    secure_wipe((char*)secret_stored, 32);
    secure_wipe(xk, 26);
}
