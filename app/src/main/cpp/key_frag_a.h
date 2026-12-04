#pragma once

// 凭据分片 A：掩码前段 + app 密文 + key/secret 前半（构建时生成）
unsigned int frag_a_selfcheck();
void mask_a_extract(char out[13]);
void app_stored_extract(unsigned char out[8]);
void key_secret_a_extract(unsigned char out_key[16], unsigned char out_secret[16]);