#include "key_vault.h"
#include "security_check.h"
#include "crypto_utils.h"

static void fill_xor_mask(char xk[27]) {
    xk[0] = 'L'; xk[13] = 'K'; xk[5] = '_'; xk[20] = 'N'; xk[1] = 'U'; xk[14] = 'E'; xk[6] = 'S'; xk[21] = 'A';
    xk[2] = 'M'; xk[15] = 'Y'; xk[7] = 'E'; xk[22] = 'T'; xk[3] = 'I'; xk[16] = '_'; xk[8] = 'C'; xk[23] = 'I';
    xk[4] = 'N'; xk[17] = 'v'; xk[9] = 'U'; xk[24] = 'V'; xk[10] = 'R'; xk[18] = '2'; xk[11] = 'E'; xk[25] = 'E';
    xk[12] = '_'; xk[19] = '_'; xk[26] = '\0';
}

void get_app_id(char* out_buf) {
    check_environment();
    if (is_environment_compromised()) {
        force_terminate_if_compromised();
        out_buf[0] = 'F'; out_buf[1] = 'A'; out_buf[2] = 'K'; out_buf[3] = 'E'; out_buf[4] = '\0';
        return;
    }

    char xk[27];
    fill_xor_mask(xk);

    char enc[8];
    enc[0] = 0x7d; enc[3] = 0x2d; enc[6] = 0x65; enc[1] = 0x31;
    enc[4] = 0x7a; enc[7] = 0x21; enc[2] = 0x7b; enc[5] = 0x3c;

    for (int i = 0; i < 8; i++) {
        out_buf[i] = (char)(enc[i] ^ xk[i % 26]);
    }
    out_buf[8] = '\0';
    secure_wipe(xk, 26);
    secure_wipe(enc, 8);
}

void get_api_key(char* out_buf) {
    check_environment();
    if (is_environment_compromised()) {
        force_terminate_if_compromised();
        out_buf[0] = 'F'; out_buf[1] = 'A'; out_buf[2] = 'K'; out_buf[3] = 'E'; out_buf[4] = '\0';
        return;
    }

    char xk[27];
    fill_xor_mask(xk);

    char enc[32];
    enc[15] = 0x3a; enc[0] = 0x29; enc[22] = 0x62; enc[7] = 0x7d; enc[30] = 0x7a; enc[12] = 0x6c; enc[5] = 0x67; enc[28] = 0x75;
    enc[19] = 0x66; enc[2] = 0x78; enc[25] = 0x74; enc[10] = 0x30; enc[31] = 0x6e; enc[16] = 0x3a; enc[1] = 0x37; enc[23] = 0x71;
    enc[8] = 0x26; enc[13] = 0x7e; enc[29] = 0x7a; enc[6] = 0x60; enc[20] = 0x7f; enc[3] = 0x2b; enc[26] = 0x28; enc[11] = 0x72;
    enc[17] = 0x4f; enc[4] = 0x2b; enc[24] = 0x60; enc[9] = 0x65; enc[14] = 0x24; enc[21] = 0x77; enc[27] = 0x60; enc[18] = 0x53;

    for (int i = 0; i < 32; i++) {
        out_buf[i] = (char)(enc[i] ^ xk[i % 26]);
    }
    out_buf[32] = '\0';
    secure_wipe(xk, 26);
    secure_wipe(enc, 32);
}

void get_api_secret(char* out_buf) {
    check_environment();
    if (is_environment_compromised()) {
        force_terminate_if_compromised();
        out_buf[0] = 'F'; out_buf[1] = 'A'; out_buf[2] = 'K'; out_buf[3] = 'E'; out_buf[4] = '\0';
        return;
    }

    char xk[27];
    fill_xor_mask(xk);

    char enc[32];
    enc[8] = 0x1a; enc[25] = 0x3f; enc[2] = 0x0f; enc[19] = 0x36; enc[13] = 0x31; enc[6] = 0x02; enc[30] = 0x14; enc[23] = 0x30;
    enc[11] = 0x2d; enc[4] = 0x17; enc[28] = 0x00; enc[16] = 0x12; enc[21] = 0x15; enc[1] = 0x3f; enc[9] = 0x02; enc[26] = 0x01;
    enc[3] = 0x22; enc[20] = 0x03; enc[14] = 0x07; enc[7] = 0x3c; enc[31] = 0x37; enc[24] = 0x1b; enc[12] = 0x12; enc[5] = 0x32;
    enc[29] = 0x1d; enc[22] = 0x11; enc[10] = 0x00; enc[17] = 0x31; enc[27] = 0x61; enc[0] = 0x16; enc[15] = 0x35; enc[18] = 0x64;

    for (int i = 0; i < 32; i++) {
        out_buf[i] = (char)(enc[i] ^ xk[i % 26]);
    }
    out_buf[32] = '\0';
    secure_wipe(xk, 26);
    secure_wipe(enc, 32);
}
