// 依赖源按构建环境切换：
// - GitHub Actions（海外 runner，GITHUB_ACTIONS=true）：走官方源。
//   官方 runner 访问国内镜像不稳定，曾导致 KSP 等插件解析失败；
//   官方源在 CI 历史上稳定通过。
// - 本地与 CNB 流水线（无该变量）：国内镜像优先 + 官方兜底，
//   避免 Maven Central 429 限流。
// 华为 AGCP/HMS 仓库两种模式都必须保留：agcp classpath 与 HMS 依赖仅存在于华为仓库。
// 注意：pluginManagement 块内脚本编译隔离，判定逻辑必须内联。

pluginManagement {
  resolutionStrategy {
    eachPlugin {
      if (requested.id.id == "com.huawei.agconnect") {
        useModule("com.huawei.agconnect:agcp:${requested.version}")
      }
    }
  }
  repositories {
    if (providers.environmentVariable("GITHUB_ACTIONS").getOrElse("") == "true") {
      google()
      mavenCentral()
      maven { url = uri("https://developer.huawei.com/repo/") }
      gradlePluginPortal()
    } else {
      maven { url = uri("https://maven.aliyun.com/repository/google") }
      maven { url = uri("https://maven.aliyun.com/repository/gradle-plugin") }
      maven { url = uri("https://maven.aliyun.com/repository/public") }
      maven { url = uri("https://repo.huaweicloud.com/repository/maven") }
      google()
      mavenCentral()
      maven { url = uri("https://developer.huawei.com/repo/") }
      gradlePluginPortal()
    }
  }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  @Suppress("UnstableApiUsage")
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    if (providers.environmentVariable("GITHUB_ACTIONS").getOrElse("") == "true") {
      google()
      mavenCentral()
      maven { url = uri("https://developer.huawei.com/repo/") }
    } else {
      maven { url = uri("https://maven.aliyun.com/repository/google") }
      maven { url = uri("https://maven.aliyun.com/repository/public") }
      maven { url = uri("https://repo.huaweicloud.com/repository/maven") }
      google()
      mavenCentral()
      maven { url = uri("https://developer.huawei.com/repo/") }
    }
  }
}

rootProject.name = "My Application"

include(":app")
