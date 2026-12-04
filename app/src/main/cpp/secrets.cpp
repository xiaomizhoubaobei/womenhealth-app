#include <jni.h>
#include <string>
#include <time.h>

#include "security_check.h"
#include "crypto_utils.h"
#include "key_vault.h"

// ---------------------------------------------------------
// JNI Entry Points & Auth Signature Generation
// ---------------------------------------------------------

extern "C" JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM* /* vm */, void* /* reserved */) {
    check_environment();
    if (is_environment_compromised()) {
        force_terminate_if_compromised();
    } else {
        start_security_monitor();
    }
    // 凭据分片自校验：库加载即核对两份 TU，任何一份被篡改后续取数走 FAKE
    key_vault_init();
    return JNI_VERSION_1_6;
}

static std::string generate_auth_query(const char* host, const char* path) {
    char api_key[API_KEY_LEN + 1];
    char api_secret[API_SECRET_LEN + 1];

    get_api_key(api_key);
    get_api_secret(api_secret);

    char date_buf[128];
    time_t rawtime;
    time(&rawtime);
    struct tm* timeinfo = gmtime(&rawtime);
    strftime(date_buf, sizeof(date_buf), "%a, %d %b %Y %H:%M:%S GMT", timeinfo);
    std::string date_str(date_buf);

    std::string pre_str = "host: ";
    pre_str += host;
    pre_str += "\ndate: ";
    pre_str += date_str;
    pre_str += "\nGET ";
    pre_str += path;
    pre_str += " HTTP/1.1";

    unsigned char mac[32];
    hmac_sha256(
        (const unsigned char*)api_secret,
        API_SECRET_LEN,
        (const unsigned char*)pre_str.c_str(),
        pre_str.length(),
        mac
    );
    std::string sha = base64_encode(mac, 32);

    std::string authorization = "api_key=\"";
    authorization += api_key;
    authorization += "\", algorithm=\"hmac-sha256\", headers=\"host date request-line\", signature=\"";
    authorization += sha;
    authorization += "\"";

    std::string auth_base = base64_encode(
        (const unsigned char*)authorization.c_str(),
        authorization.length()
    );

    std::string query = "authorization=" + url_encode(auth_base) +
                        "&date=" + url_encode(date_str) +
                        "&host=" + url_encode(host);

    secure_wipe(api_key, API_KEY_LEN);
    secure_wipe(api_secret, API_SECRET_LEN);
    secure_wipe_string(authorization);

    return query;
}

extern "C" JNIEXPORT jstring JNICALL
Java_top_mizhoubaobei_womenhealth_utils_NativeSecure_getAppId(JNIEnv* env, jobject /* this */) {
    char app_id[APP_ID_LEN + 1];
    get_app_id(app_id);

    jstring result = env->NewStringUTF(app_id);
    secure_wipe(app_id, APP_ID_LEN);

    return result;
}

extern "C" JNIEXPORT jstring JNICALL
Java_top_mizhoubaobei_womenhealth_utils_NativeSecure_getAuthQuery(
    JNIEnv* env,
    jobject /* this */,
    jstring j_host,
    jstring j_path
) {
    const char* host = env->GetStringUTFChars(j_host, nullptr);
    const char* path = env->GetStringUTFChars(j_path, nullptr);

    std::string query = generate_auth_query(host, path);

    env->ReleaseStringUTFChars(j_host, host);
    env->ReleaseStringUTFChars(j_path, path);

    return env->NewStringUTF(query.c_str());
}
