// 国内镜像优先，避免中央仓库限流（429）导致依赖解析失败。
// 官方仓库保留在末尾兜底：镜像齐全时不会访问中央仓库。
pluginManagement {
  repositories {
    maven { url = uri("https://maven.aliyun.com/repository/google") }
    maven { url = uri("https://maven.aliyun.com/repository/gradle-plugin") }
    maven { url = uri("https://maven.aliyun.com/repository/public") }
    maven { url = uri("https://repo.huaweicloud.com/repository/maven") }
    gradlePluginPortal()
    mavenCentral()
  }
}


dependencyResolutionManagement {
  @Suppress("UnstableApiUsage")
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    maven { url = uri("https://maven.aliyun.com/repository/google") }
    maven { url = uri("https://maven.aliyun.com/repository/public") }
    maven { url = uri("https://repo.huaweicloud.com/repository/maven") }
    google()
    mavenCentral()
  }
}

rootProject.name = "LuminCore"
include(":app")
