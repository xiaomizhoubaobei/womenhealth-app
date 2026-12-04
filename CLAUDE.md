# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

> 组织级规范（中文提交规范、镜像 PR 强制要求、密钥纪律等）见本仓库根目录 `AGENTS.md`，本节不重复。
> 项目技术上下文（9.1~9.10）收录在 `AGENTS.md` 第 9 章；本文不重复其内容，只保留命令速查与精简目录速览。

## 项目一句话

LuminCore（`womenhealth-app-kaifa`）——Android 女性健康追踪应用：经期记录、周期阶段识别与预测、每日健康追踪、AI 健康分析（Kotlin + Jetpack Compose，minSdk 24 / targetSdk 36）。

## 常用命令

```bash
# 编译（Gradle 9.x wrapper，无需本地安装 Gradle）
./gradlew assembleDebug        # debug APK
./gradlew assembleRelease      # release APK（需 keystore，见下）

# 测试
./gradlew testDebugUnitTest                    # Robolectric 单元测试（app/src/test）
./gradlew :app:testDebugUnitTest --tests "top.mizhoubaobei.womenhealth.ExampleRobolectricTest"  # 单个测试
./gradlew :app:connectedDebugAndroidTest      # Espresso 插桩测试（需模拟器/真机）

# Roborazzi 截图回归（改动 ui/components 后对比基线）
./gradlew verifyRoborazziDebug     # 对比基线
./gradlew generateRoborazziDebug  # 更新基线（仅确认 UI 变化符合预期时）

# Debug Logcat（业务日志 TAG 与模块对应）
adb logcat -s LuminCore
```

**本地 Release 构建前提**：`gradle.properties` 中 `RELEASE_*` 为占位值，需自行提供 `release.keystore`（CI 走 COS 下载 + 密钥仓库注入密码，不在仓库内）。`GEMINI_API_KEY` 本地可用 Gradle property 或环境变量注入（不走 Secrets 插件）。

**改动构建配置后**（`app/build.gradle.kts` / `gradle.properties` / `gradle/libs.versions.toml` / `settings.gradle.kts`）务必本地跑 `./gradlew assembleDebug` 再提交；CNB `pr-build-test` 只在构建文件变更时触发，纯文档改动不触发。

## 架构速览

单模块 Android 应用，分层清晰，改代码前先读对应层：

```
app/src/main/java/top/mizhoubaobei/womenhealth/
├── MainActivity.kt
├── data/
│   ├── api/GeminiApi.kt        # Retrofit + Moshi 模型 + GeminiApiService（gemini-3.5-flash，60s 超时）
│   ├── database/               # Room：PeriodRecord 实体、PeriodDao、AppDatabase（KSP 生成）
│   └── repository/PeriodRepository.kt
├── ui/
│   ├── components/            # 30+ 个业务卡片组件（CycleWheel、AiAnalysisCard、CalendarSection...）
│   ├── theme/                 # Material3：Color / Theme / Type
│   └── viewmodel/PeriodViewModel.kt
└── (test / androidTest)
```

数据流、ViewModel/Room 分层、使用模式与 AI 状态机细节见 `AGENTS.md` 9.3；配置与约定见 9.4；Agent 工作指引见 9.9。

**签名提醒**（发版高危区）：keystore 下载 → `assembleRelease` → `apksigner` 证书 SHA-256 强校验；发版打 tag 前先改好 `versionName`。详见 `AGENTS.md` 9.5 与 `CI_CD_SIGNING_CONFIG.md`。
