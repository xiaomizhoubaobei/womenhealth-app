# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

> 组织级规范（中文提交规范、镜像 PR 强制要求、密钥纪律等）见本仓库根目录 `AGENTS.md`，本节不重复。
> 项目技术上下文也收录在 `AGENTS.md` 第 9 章；本文聚焦可执行的命令与架构速览。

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
│   ├── components/            # 13 个业务卡片组件（CycleWheel、AiAnalysisCard、CalendarSection...）
│   ├── theme/                 # Material3：Color / Theme / Type
│   └── viewmodel/PeriodViewModel.kt
└── (test / androidTest)
```

**数据流**：Compose 组件 → `PeriodViewModel`（AndroidViewModel，全部状态走 `StateFlow`，`SharedPreferences("lumin_core_prefs")` 存当日追踪项与使用模式 `CONTRACEPTION`/备孕）→ `PeriodRepository` → Room（周期记录 CRUD）+ `PeriodRepository.calculateCycleAnalysis()`（平均周期/经期、阶段识别、经期/排卵/易孕窗口预测）→ 匿名化摘要发 Gemini（`AiState.Loading/Success/Error` 状态机）。

**关键约定**：

- UI 状态一律在 ViewModel 以 `_state` + `asStateFlow()` 暴露，Composable 不持可变状态；组件只做渲染与事件转发。
- 网络请求/响应模型用 Moshi `@JsonClass(generateAdapter = true)`（KSP codegen），风格对齐 `GeminiApi.kt`。
- Gemini 上下文必须先匿名化，禁止外发原始健康记录；AI 输出带「不可作为医学诊断依据」声明。
- 依赖版本唯一入口是 `gradle/libs.versions.toml`；仓库镜像在 `settings.gradle.kts`（阿里云/华为优先，官方兜底防 429）。
- 新功能先在 `plans/` 落规划文档（45 份存量，命名 `<FEATURE>_PLAN.md` / `<FEATURE>_SPEC.md`），架构改动同步更新 `docs/architecture.md`（mermaid 图）。
- 签名链路（keystore 下载 → `assembleRelease` → `apksigner` 证书 SHA-256 强校验 → 产物 `LuminCore-v${version}-${versionCode}.apk`）是发版高危区，详见 `AGENTS.md` 9.5 与 `CI_CD_SIGNING_CONFIG.md`；发版打 tag 前先改好 `versionName`。
