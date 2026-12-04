import java.security.MessageDigest

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.roborazzi)
  alias(libs.plugins.secrets)
  alias(libs.plugins.hilt.android)
  alias(libs.plugins.agconnect)
}

android {
  namespace = "top.mizhoubaobei.womenhealth"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "top.mizhoubaobei.womenhealth"
    minSdk = 24
    targetSdk = 36
    versionCode = 2
    versionName = "0.0.2"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  signingConfigs {
    create("release") {
      // 签名配置：三层回退（顺序与可验证的 CI 行为对齐）
      // 1) 密钥仓库导入的原始变量名（KEYSTORE_PASSWORD / KEY_ALIAS / KEY_PASSWORD 等，CI 实际生效层）
      // 2) .cnb.yml env 块映射后的 RELEASE_* 变量名
      // 3) gradle.properties（本地开发，findProperty 仅在文件含对应行时命中）
      val keystoreFilePath = System.getenv("RELEASE_STORE_FILE")
          ?: System.getenv("KEYSTORE_FILE")
          ?: (project.findProperty("RELEASE_STORE_FILE") as String?)
      val keystorePwd = System.getenv("KEYSTORE_PASSWORD")
          ?: System.getenv("RELEASE_STORE_PASSWORD")
          ?: (project.findProperty("RELEASE_STORE_PASSWORD") as String?)
      val aliasName = System.getenv("RELEASE_KEY_ALIAS")
          ?: System.getenv("KEY_ALIAS")
          ?: (project.findProperty("RELEASE_KEY_ALIAS") as String?)
      val keyPwd = System.getenv("RELEASE_KEY_PASSWORD")
          ?: System.getenv("KEY_PASSWORD")
          ?: (project.findProperty("RELEASE_KEY_PASSWORD") as String?)

      if (keystoreFilePath != null && keystorePwd != null && aliasName != null && keyPwd != null) {
        storeFile = file(keystoreFilePath)
        storePassword = keystorePwd
        this.keyAlias = aliasName
        this.keyPassword = keyPwd
      }
      
      // 启用V1、V2、V3、V4签名
      enableV1Signing = (project.findProperty("ENABLE_V1_SIGNING") as String?)?.toBoolean() != false
      enableV2Signing = (project.findProperty("ENABLE_V2_SIGNING") as String?)?.toBoolean() != false
      enableV3Signing = (project.findProperty("ENABLE_V3_SIGNING") as String?)?.toBoolean() != false
      enableV4Signing = (project.findProperty("ENABLE_V4_SIGNING") as String?)?.toBoolean() != false
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }

  ndkVersion = "25.1.8937393"
  externalNativeBuild {
    cmake {
      path("src/main/cpp/CMakeLists.txt")
      version = "3.22.1"
    }
  }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("SPARK_APP_ID")
  ignoreList.add("SPARK_API_KEY")
  ignoreList.add("SPARK_API_SECRET")

}

// ===========================================================================
// 讯飞星火凭据分片生成（构建时注入，不入库）
//
// 凭据只经环境变量 SPARK_APP_ID / SPARK_API_KEY / SPARK_API_SECRET 注入
// （GitHub Actions secrets / CNB 密钥仓库 / 本地 export），严禁写入仓库。
// 本任务在 CMake configure 之前把凭据拆写成两份分片 TU + 期望值头，
// native 编成后仓库与 APK 之外的中间产物全部可丢弃：
//   key_frag_a.cpp / key_frag_b.cpp / key_vault_expected.h
//
// 分片方案（与 key_vault.cpp 编排器严格咬合）：
//   - 26 字符掩码由凭据 SHA-256 派生（每套凭据唯一掩码，源码零常量）；
//     前段存 A（^0x5a）、后段存 B（^0xa5）；
//   - app_id 存 A（用掩码 B 段加密）；key/secret 前半存 A（对侧段）、
//     后半存 B（同余段加密）——任一单文件 dump 均无完整明文；
//   - 期望值 FNV-1a 哈希由本任务算好写入 key_vault_expected.h，
//     编排器启动时双向校验，防单文件打补丁。
//   - 环境变量缺失时生成 FAKE 占位（本地开发 / 未配置 CI 均可编译）。
// ===========================================================================
// 配置阶段解析为字符串（配置缓存要求：任务 lambda 不捕获脚本对象引用）
val sparkCppDirPath = file("src/main/cpp").absolutePath
val generateSparkFragments by tasks.registering {
    description = "从 SPARK_* 环境变量生成 native 凭据分片（CI 注入，不入库）"
    val cppDirPath = sparkCppDirPath
    val appId = providers.environmentVariable("SPARK_APP_ID").orElse("")
    val apiKey = providers.environmentVariable("SPARK_API_KEY").orElse("")
    val apiSecret = providers.environmentVariable("SPARK_API_SECRET").orElse("")
    inputs.property("cppDir", cppDirPath)
    inputs.property("appId", appId)
    inputs.property("apiKey", apiKey)
    inputs.property("apiSecret", apiSecret)
    outputs.files(
        file("src/main/cpp/key_frag_a.cpp"),
        file("src/main/cpp/key_frag_a.h"),
        file("src/main/cpp/key_frag_b.cpp"),
        file("src/main/cpp/key_frag_b.h"),
        file("src/main/cpp/key_vault_expected.h"),
    )
    doLast {
        val cppDir = File(inputs.properties.get("cppDir") as String)
        val appId = inputs.properties.get("appId") as String
        val apiKey = inputs.properties.get("apiKey") as String
        val apiSecret = inputs.properties.get("apiSecret") as String

        // 凭据未配置 → FAKE 占位（padEnd 程序化补齐，长度与 C++ 数组声明严格一致）
        // 凭据已配置但长度不符 → 显式失败（静默降级会掩盖 CI 配置错误）
        fun requireLen(v: String, name: String, len: Int, fake: String): String {
            if (v.isEmpty()) return fake
            if (v.length != len) {
                throw IllegalArgumentException(
                    "SPARK_$name 长度 ${v.length}，应为 $len——检查 CI secrets 配置"
                )
            }
            return v
        }
        val id = requireLen(appId, "APPID", 8, "FAKEAPP0")
        val key = requireLen(apiKey, "API_KEY", 32, "FAKE-API-KEY-".padEnd(32, '0'))
        val secret = requireLen(apiSecret, "API_SECRET", 32, "FAKE-API-SECRET-".padEnd(32, '0'))

        // 26 字符可打印掩码：SHA-256(凭据串) 派生，映射到 33..126 可打印区
        val digest = MessageDigest.getInstance("SHA-256").digest(
            ("lumin-spark-mask:" + id + ":" + key + ":" + secret).toByteArray()
        )
        val mask = (0 until 26).map { 33 + (digest[it].toInt() and 0xFF) % 94 }

        // 分片存储（store = 明文 ^ 对侧段 / 段常量）
        fun u8(b: Int) = "0x%02x".format(b and 0xFF)
        val maskAStored = mask.take(13).map { it xor 0x5a }
        val maskBStored = mask.drop(13).map { it xor 0xa5 }
        val appStored = id.map { it.code }.mapIndexed { i, b -> b xor mask[13 + (i % 13)] }
        val keyPartA = key.take(16).map { it.code }.mapIndexed { i, b -> b xor mask[13 + (i % 13)] }
        val secretPartA = secret.take(16).map { it.code }.mapIndexed { i, b -> b xor mask[13 + (i % 13)] }
        val keyPartB = key.drop(16).map { it.code }.mapIndexed { i, b -> b xor mask[i % 13] }
        val secretPartB = secret.drop(16).map { it.code }.mapIndexed { i, b -> b xor mask[i % 13] }

        // FNV-1a 32 位（UInt 回绕，与 C++ 侧一致）
        fun fnv(vararg arrays: List<Int>): UInt {
            var sum: UInt = 2166136261u
            for (arr in arrays) for (b in arr) { sum = (sum xor (b and 0xFF).toUInt()) * 16777619u }
            return sum
        }
        val fragAExpected = fnv(maskAStored, appStored, keyPartA, secretPartA)
        val fragBExpected = fnv(maskBStored, keyPartB, secretPartB)

        cppDir.resolve("key_frag_a.cpp").writeText(buildString {
            appendLine("#include \"key_frag_a.h\"")
            appendLine("#include \"security_check.h\"")
            appendLine()
            appendLine("// ---------------------------------------------------------------------------")
            appendLine("// 凭据分片 A（构建时生成：SPARK_* 环境变量 → CMake configure 之前写入）")
            appendLine("//   - 26 字符掩码前段（异或 0x5a 存储），与 B 文件后段拼成完整掩码；")
            appendLine("//   - app_id 密文用掩码 B 段加密，key/secret 前半同样用对侧段；")
            appendLine("//   - 自校验哈希期望值在 key_vault_expected.h，防本文件被单独打补丁。")
            appendLine("// ---------------------------------------------------------------------------")
            appendLine()
            appendLine("static const unsigned char MASK_A_STORED[13] = {")
            appendLine("    " + maskAStored.map { u8(it) }.joinToString(", ") + ",")
            appendLine("};")
            appendLine()
            appendLine("static const unsigned char APP_STORED_PART[8] = {")
            appendLine("    " + appStored.map { u8(it) }.joinToString(", ") + ",")
            appendLine("};")
            appendLine()
            appendLine("static const unsigned char KEY_STORED_PART_A[16] = {")
            appendLine("    " + keyPartA.map { u8(it) }.joinToString(", ") + ",")
            appendLine("};")
            appendLine()
            appendLine("static const unsigned char SECRET_STORED_PART_A[16] = {")
            appendLine("    " + secretPartA.map { u8(it) }.joinToString(", ") + ",")
            appendLine("};")
            appendLine()
            appendLine("unsigned int frag_a_selfcheck() {")
            appendLine("    unsigned int sum = 2166136261u;")
            appendLine("    const unsigned char* all[] = { MASK_A_STORED, APP_STORED_PART,")
            appendLine("                                   KEY_STORED_PART_A, SECRET_STORED_PART_A };")
            appendLine("    const int lens[] = { 13, 8, 16, 16 };")
            appendLine("    for (int f = 0; f < 4; f++) {")
            appendLine("        for (int i = 0; i < lens[f]; i++) {")
            appendLine("            sum ^= all[f][i];")
            appendLine("            sum *= 16777619u;")
            appendLine("        }")
            appendLine("    }")
            appendLine("    return sum;")
            appendLine("}")
            appendLine()
            appendLine("void mask_a_extract(char out[13]) {")
            appendLine("    check_environment();")
            appendLine("    if (is_environment_compromised()) {")
            appendLine("        force_terminate_if_compromised();")
            appendLine("        for (int i = 0; i < 13; i++) out[i] = 0;")
            appendLine("        return;")
            appendLine("    }")
            appendLine("    for (int i = 0; i < 13; i++) {")
            appendLine("        out[i] = (char)((unsigned char)MASK_A_STORED[i] ^ 0x5a);")
            appendLine("    }")
            appendLine("}")
            appendLine()
            appendLine("void app_stored_extract(unsigned char out[8]) {")
            appendLine("    check_environment();")
            appendLine("    if (is_environment_compromised()) {")
            appendLine("        force_terminate_if_compromised();")
            appendLine("        for (int i = 0; i < 8; i++) out[i] = 0;")
            appendLine("        return;")
            appendLine("    }")
            appendLine("    for (int i = 0; i < 8; i++) {")
            appendLine("        out[i] = APP_STORED_PART[i];")
            appendLine("    }")
            appendLine("}")
            appendLine()
            appendLine("void key_secret_a_extract(unsigned char out_key[16], unsigned char out_secret[16]) {")
            appendLine("    check_environment();")
            appendLine("    if (is_environment_compromised()) {")
            appendLine("        force_terminate_if_compromised();")
            appendLine("        for (int i = 0; i < 16; i++) { out_key[i] = 0; out_secret[i] = 0; }")
            appendLine("        return;")
            appendLine("    }")
            appendLine("    for (int i = 0; i < 16; i++) {")
            appendLine("        out_key[i] = KEY_STORED_PART_A[i];")
            appendLine("        out_secret[i] = SECRET_STORED_PART_A[i];")
            appendLine("    }")
            appendLine("}")
        })

        cppDir.resolve("key_frag_a.h").writeText(
            """
            #pragma once

            // 凭据分片 A：掩码前段 + app 密文 + key/secret 前半（构建时生成）
            unsigned int frag_a_selfcheck();
            void mask_a_extract(char out[13]);
            void app_stored_extract(unsigned char out[8]);
            void key_secret_a_extract(unsigned char out_key[16], unsigned char out_secret[16]);
            """.trimIndent()
        )

        cppDir.resolve("key_frag_b.cpp").writeText(buildString {
            appendLine("#include \"key_frag_b.h\"")
            appendLine("#include \"security_check.h\"")
            appendLine()
            appendLine("// ---------------------------------------------------------------------------")
            appendLine("// 凭据分片 B（构建时生成）：掩码后段存储 + key/secret 后 16 字节")
            appendLine("//   - 掩码后段（异或 0xa5 存储），与 A 文件前段拼成完整掩码；")
            appendLine("//   - key/secret 后半用「掩码 A 段」加密，与 A 文件互为镜像；")
            appendLine("//   - 自校验哈希期望值在 key_vault_expected.h，防本文件被单独打补丁。")
            appendLine("// ---------------------------------------------------------------------------")
            appendLine()
            appendLine("static const unsigned char MASK_B_STORED[13] = {")
            appendLine("    " + maskBStored.map { u8(it) }.joinToString(", ") + ",")
            appendLine("};")
            appendLine()
            appendLine("static const unsigned char KEY_STORED_PART_B[16] = {")
            appendLine("    " + keyPartB.map { u8(it) }.joinToString(", ") + ",")
            appendLine("};")
            appendLine()
            appendLine("static const unsigned char SECRET_STORED_PART_B[16] = {")
            appendLine("    " + secretPartB.map { u8(it) }.joinToString(", ") + ",")
            appendLine("};")
            appendLine()
            appendLine("unsigned int frag_b_selfcheck() {")
            appendLine("    unsigned int sum = 2166136261u;")
            appendLine("    const unsigned char* all[] = { MASK_B_STORED, KEY_STORED_PART_B, SECRET_STORED_PART_B };")
            appendLine("    const int lens[] = { 13, 16, 16 };")
            appendLine("    for (int f = 0; f < 3; f++) {")
            appendLine("        for (int i = 0; i < lens[f]; i++) {")
            appendLine("            sum ^= all[f][i];")
            appendLine("            sum *= 16777619u;")
            appendLine("        }")
            appendLine("    }")
            appendLine("    return sum;")
            appendLine("}")
            appendLine()
            appendLine("void mask_b_extract(char out[13]) {")
            appendLine("    check_environment();")
            appendLine("    if (is_environment_compromised()) {")
            appendLine("        force_terminate_if_compromised();")
            appendLine("        for (int i = 0; i < 13; i++) out[i] = 0;")
            appendLine("        return;")
            appendLine("    }")
            appendLine("    for (int i = 0; i < 13; i++) {")
            appendLine("        out[i] = (char)((unsigned char)MASK_B_STORED[i] ^ 0xa5);")
            appendLine("    }")
            appendLine("}")
            appendLine()
            appendLine("void key_secret_b_extract(unsigned char out_key[16], unsigned char out_secret[16]) {")
            appendLine("    check_environment();")
            appendLine("    if (is_environment_compromised()) {")
            appendLine("        force_terminate_if_compromised();")
            appendLine("        for (int i = 0; i < 16; i++) { out_key[i] = 0; out_secret[i] = 0; }")
            appendLine("        return;")
            appendLine("    }")
            appendLine("    for (int i = 0; i < 16; i++) {")
            appendLine("        out_key[i] = KEY_STORED_PART_B[i];")
            appendLine("        out_secret[i] = SECRET_STORED_PART_B[i];")
            appendLine("    }")
            appendLine("}")
        })

        cppDir.resolve("key_frag_b.h").writeText(
            """
            #pragma once

            // 凭据分片 B：掩码后段 + key/secret 后半（构建时生成）
            unsigned int frag_b_selfcheck();
            void mask_b_extract(char out[13]);
            void key_secret_b_extract(unsigned char out_key[16], unsigned char out_secret[16]);
            """.trimIndent()
        )

        cppDir.resolve("key_vault_expected.h").writeText(
            """
            #pragma once

            // 分片自校验期望值（构建时随 SPARK_* 环境变量一起生成，不入库）
            static const unsigned int FRAG_A_EXPECTED = ${fragAExpected};
            static const unsigned int FRAG_B_EXPECTED = ${fragBExpected};
            """.trimIndent()
        )

        logger.lifecycle("星火凭据分片已生成（${if (appId.isNotEmpty()) "真实凭据" else "FAKE 占位"}）")
    }
}

// 分片必须先于 CMake configure 写入（configureCMake* 与 preBuild 双挂，保证任何
// native 构建入口都会先触发生成；preBuild 前置防止拼 APK 时缺文件）。
tasks.matching { it.name.startsWith("configureCMake") }.configureEach {
    dependsOn(generateSparkFragments)
}
tasks.named("preBuild").configure {
    dependsOn(generateSparkFragments)
}

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.security.crypto)
    implementation(libs.sqlcipher)
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.glance.appwidget)
  implementation(libs.androidx.glance.material3)
  implementation(libs.androidx.core.ktx)
  // implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.androidx.work.runtime.ktx)
  // implementation(libs.coil.compose)
  // implementation(libs.firebase.ai)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.logging.interceptor)
  implementation(libs.moshi.kotlin)
  implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation(libs.roborazzi)
  testImplementation(libs.roborazzi.compose)
  testImplementation(libs.roborazzi.junit.rule)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
  "ksp"(libs.moshi.kotlin.codegen)
  
  // Hilt Dependencies
  implementation(libs.hilt.android)
  ksp(libs.hilt.compiler)
  implementation(libs.androidx.hilt.navigation.compose)

  // Tencent HTTPDNS
  implementation("io.github.dnspod:httpdns-sdk:4.4.0@aar")

  // Huawei HMS Core Base
  implementation("com.huawei.hms:base:6.12.0.300")
  implementation("com.huawei.hms:awareness:3.1.0.302")
}



