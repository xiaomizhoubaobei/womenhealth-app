// Top-level build file where you can add configuration options common to all sub-projects/modules.
buildscript {
  repositories {
    maven { url = uri("https://maven.aliyun.com/repository/google") }
    maven { url = uri("https://maven.aliyun.com/repository/public") }
    maven { url = uri("https://repo.huaweicloud.com/repository/maven") }
    google()
    mavenCentral()
    maven { url = uri("https://developer.huawei.com/repo/") }
  }
  dependencies {
    classpath("com.android.tools.build:gradle:9.1.1")
    classpath("com.huawei.agconnect:agcp:1.9.6.300")
  }
}
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.google.devtools.ksp) apply false
    alias(libs.plugins.roborazzi) apply false
    alias(libs.plugins.secrets) apply false
}
