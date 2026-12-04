#pragma once

// ---------------------------------------------------------
// Dispersed Stack Key Reconstruction Vault
// ---------------------------------------------------------

#define APP_ID_LEN 8
#define API_KEY_LEN 32
#define API_SECRET_LEN 32

// 启动自检：两份分片哈希核对，失败后所有取数走 FAKE
void key_vault_init();
void get_app_id(char* out_buf);
void get_api_key(char* out_buf);
void get_api_secret(char* out_buf);
