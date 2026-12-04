import java.util.Properties
import java.io.FileInputStream
import java.util.Base64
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

    val envFile = project.rootProject.file(".env")
    val envProperties = Properties()
    if (envFile.exists()) {
        envProperties.load(FileInputStream(envFile))
    }
    
    fun getEnvVar(name: String): String {
        return envProperties.getProperty(name) ?: System.getenv(name) ?: ""
    }
    
    val sparkAppId = getEnvVar("SPARK_APP_ID")
    val sparkApiKey = getEnvVar("SPARK_API_KEY")
    val sparkApiSecret = getEnvVar("SPARK_API_SECRET")
    
    fun xorEncodeToCArray(text: String, key: String = "LUMIN_SECURE_KEY_v2_NATIVE"): String {
        if (text.isEmpty()) return "{ 0x00 }"
        val res = mutableListOf<String>()
        val keyBytes = key.toByteArray()
        for (i in text.indices) {
            val enc = (text[i].code xor keyBytes[i % keyBytes.size].toInt()).toByte()
            res.add(String.format("0x%02x", enc))
        }
        return "{ " + res.joinToString(", ") + " }"
    }
    
    val secretsFile = project.rootProject.file("app/src/main/cpp/secrets.h")
    val cppContent = """
        #pragma once
        const unsigned char APP_ID_ENC[] = ${xorEncodeToCArray(sparkAppId)};
        const int APP_ID_LEN = ${sparkAppId.length};
        
        const unsigned char API_KEY_ENC[] = ${xorEncodeToCArray(sparkApiKey)};
        const int API_KEY_LEN = ${sparkApiKey.length};
        
        const unsigned char API_SECRET_ENC[] = ${xorEncodeToCArray(sparkApiSecret)};
        const int API_SECRET_LEN = ${sparkApiSecret.length};
    """.trimIndent()
    secretsFile.writeText(cppContent)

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
  implementation(libs.converter.moshi)
  // implementation(libs.firebase.ai)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.logging.interceptor)
  implementation(libs.moshi.kotlin)
  implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  implementation(libs.retrofit)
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



