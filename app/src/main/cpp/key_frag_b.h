#pragma once

// 凭据分片 B：掩码后段 + key/secret 后半（构建时生成）
unsigned int frag_b_selfcheck();
void mask_b_extract(char out[13]);
void key_secret_b_extract(unsigned char out_key[16], unsigned char out_secret[16]);