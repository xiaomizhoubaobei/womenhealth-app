# Agent Instructions（AGENTS.md）

> 本文档为 **LuminCore**（`womenhealth-app-kaifa`）仓库的 Agent 规范。
> CNB 平台约定章节（1~8）为组织级标准，所有仓库通用；第 9 章为本项目实际技术上下文。

## 1. Git 提交规范 (Git Commits)

### 1.1 语言要求
- **绝对要求：所有 Git 提交信息（commit messages）必须完全使用中文编写。** 严禁出现全英文的提交描述。

### 1.2 格式要求
遵循 Angular 提交规范，格式为 `<type>(<scope>): <subject>`。
- **type** 允许的类型：`feat` / `fix` / `docs` / `style` / `refactor` / `perf` / `test` / `chore`
- **scope** (可选): 影响的范围，如 `app`、`ci`、`signing`、`ai` 等。
- **subject**: 简短描述，不超过 50 个字符。

### 1.3 提交示例
- ✅ 正确：`fix(signing): V4 签名未配置时自动兜底启用 V2`
- ✅ 正确：`feat: 经期内新增基础体温记录卡片`
- ❌ 错误：`fix: enable V2 signing when V4 is on` (使用了英文)
- ❌ 错误：`update build.gradle` (格式错误且无意义)

### 1.4 提交前检查
- **本仓库没有 `.pre-commit-config.yaml`**（与 Python 插件仓库不同），本地门禁由 Gradle 承担：
  - 提交前至少跑一次 `./gradlew assembleDebug` 确认编译通过（CI 的 `pr-build-test` 也会再验一遍）；
  - 修改构建配置（`app/build.gradle.kts`、`gradle.properties`、`settings.gradle.kts`、`gradle/libs.versions.toml`）时，务必本地跑一次完整编译，避免 CI 排错往返。

### 1.5 签名与提交推送约束
- **代码仓库签名**：CNB 平台默认提供签名器；若平台开启了 commit 签名，按组织约定以触发者本人 GPG 密钥签名为准。**注意：本仓库根目录没有 `install_gpg_keys.sh`**（那是其它仓库的部署脚本），不要凭空引用；签名异常时先核对 `user.name` / `user.email` 是否与 CNB 账号一致。
- **APK 签名是本仓库真正的签名链路**（详见 9.5）：Release 构建统一使用从 COS 下载的 `release.keystore`，CI 用 `apksigner` 校验证书 SHA-256 与 `EXPECTED_SIGNING_CERT_SHA256` 一致，任何本地签名配置不得替代该链路。
- **签名未通过即禁止 push 发版动作**：构建 / Release 相关 commit 推送前，确认 CI 构建通过（`main` push 后查看流水线）。

## 2. 编码规范 (Coding Standards)

### 2.1 语言与类型
- 核心代码库使用 **Kotlin**（Jetpack Compose，AGP 9.x，Kotlin 2.2.x），Java 兼容级别为 11。
- 充分利用 Kotlin 类型系统：数据模型用 `data class`，UI 状态用 `sealed interface`（如 `AiState`），集合用不可变类型表达。
- 新增 API 请求 / 响应模型时统一用 Moshi（`@JsonClass(generateAdapter = true)` + KSP codegen），与现有 `GeminiApi.kt` 风格保持一致。

### 2.2 命名与注释
- 遵循 Kotlin 官方风格：类型 `PascalCase`，函数 / 变量 `camelCase`，常量 `UPPER_SNAKE_CASE`。
- **必须提供中文注释**，特别是：
  - 核心算法（如 `PeriodRepository.calculateCycleAnalysis` 的周期计算、阶段识别、预测逻辑）；
  - 健康数据隐私处理（发往 Gemini 前的匿名化、SharedPreferences 键名约定）；
  - 构建脚本中的签名开关、Gemini Key 注入链路（见 9.5）。

### 2.3 错误处理与日志
- 协程内所有 `suspend` / `Flow` 的异常必须有 `try/catch` 处理并映射为中文用户提示（参考 `AiState.Error` 模式），不得让异常逃逸导致页面崩溃。
- 业务日志用 Android `Log`（TAG 与模块对应）；**禁止**用 `print()` 打核心日志。
- 网络异常（Retrofit / OkHttp 超时 60s）必须区分「网络错误」与「模型拒绝响应」两类分别提示。

## 3. 工作流与文件操作行为准则 (Workflow Guidelines)

### 3.1 阅读先于修改（禁止盲猜代码）
- 编辑任何文件前**必须先读取真实内容**，包括构建脚本与 `.cnb.yml`；Gradle / CNB 配置对拼写和缩进零容忍。

### 3.2 局部精准修改
- 修改配置（如签名开关 `ENABLE_V*_SIGNING`、默认值、`versionCode`）时必须局部精准替换，**禁止全量覆盖**配置文件，避免破坏其它稳定逻辑。

### 3.3 修改验证与闭环
- 修改后通过 `git diff` 确认变更符合预期，无无关修改再 `git add` / `git commit`。
- 每次完成任务后，确保变更通过 PR 合入主分支。

### 3.4 主分支推送约束
- **除非用户明确要求直接推送到主分支**（"推到主分支" / "直接合并到主分支" / "直接 push main" 等），否则**禁止直接推送到主分支**，一律走 PR。

### 3.5 镜像仓库同步 PR（强制性提示词）
- **判定标准：`.cnb.yml` 中存在将代码同步到外部分布的配置即适用**。本仓库 `main: push` 下配置了 `tencentcom/git-sync` 同步到 `github.com/xiaomizhoubaobei/womenhealth-app`，因此：创建 CNB PR 后，**必须在 GitHub 镜像仓库（`xiaomizhoubaobei/womenhealth-app`）创建一模一样的 PR**（同名、同分支、同变更内容）。
- GitCode（coding.qq.com）的同步由 GitHub Actions `sync-to-coding.yml` 在 main push 时自动完成，不需要人工建 PR。
- 创建 PR 前先检查 `.cnb.yml` 是否仍配置了同步；**若同步 stage 被移除，本条自动失效**，只在 CNB 维护即可。

## 4. 持续集成与部署规范 (CI/CD - .cnb.yml)

### 4.1 配置文件规范
- 本项目使用 CNB 流水线（`.cnb.yml`），YAML 缩进统一 2 个空格。

### 4.2 环境依赖
- 引入 docker 构建 / 运行容器的 stage 或 job，**必须声明 `services: - docker`**（本仓库所有 Android 构建均跑在 `docker.cnb.cool/xmzzuzhi/cnb-docker/android:0.0.1` 镜像上）。
- 构建必须复用 gradle 缓存数据卷（group `gradle`，`copy-on-write`；PR 场景用 `copy-on-write-read-only`），**禁止**新加不挂缓存的构建任务，避免 mavenCentral 429 限流。

## 5. 特定业务逻辑指导 (Domain Specifics)

### 5.1 Gemini AI 接口调用
- **API Key 注入链路（勿破坏）**：`GEMINI_API_KEY` 由环境变量 / Gradle property 读取后经 `buildConfigField` 写入，**不经过 Secrets Gradle Plugin**（空值会生成非法 Java 表达式）；CI 默认空串，仅在密钥仓库注入真实值。
- **模型与端点**：`gemini-3.5-flash`，`generativelanguage.googleapis.com` 的 `generateContent`，Key 以 query 参数传递；OkHttp 三个超时均为 60s。
- **隐私纪律**：发往 Gemini 的内容**必须先匿名化**（仅抽象化的周期统计 / 阶段信息），禁止携带可识别个人的原始记录原文。
- **双模式调用**：报告模式（生成健康报告）与咨询模式（对话问答）由 `PeriodViewModel` 的 `AiState` 区分；响应解析链路为 `candidates → content → parts → text`。
- **安全声明**：AI 输出必须带「不可作为医学诊断依据」的安全提示，不得渲染为诊断结论。

## 6. CNB OpenAPI 操作规范
- 执行 CNB 相关操作时用 shell `curl` 直接调用 CNB OpenAPI。
- 调用前先获取 https://api.cnb.cool/swagger.json 确认接口路径、方法与鉴权；强制查文档，不凭记忆拼参数。

## 7. 运行时预装能力（按需使用）
- NPC 运行时镜像预装 Playwright + chromium（`PLAYWRIGHT_BROWSERS_PATH=/ms-playwright`）、CJK 字体；Agent 在浏览器自动化 / 网页抓取场景可按需调用：
  ```bash
  node /app/scripts/browser-automation.js title <url>    # 页面标题（连通自检）
  node /app/scripts/browser-automation.js text  <url>    # 页面可见文本
  node /app/scripts/browser-automation.js shot  <url> /tmp/shot.png
  ```
- 已预装 CodeQL CLI（`/opt/codeql`）：`codeql database create /tmp/codeql-db --language=kotlin --source-root=<项目路径>` 后跑 `codeql database analyze`。请勿重复执行 `playwright install`。

## 8. 阿里云百炼记忆库（长期记忆）(Bailian Memory)

SuperNPC 通过 **`/app/scripts/bailian-memory.py`** 接入阿里云百炼记忆库 API，把跨仓库可复用的结论写入共享记忆库，后续会话按语义检索召回。

> **📌 运行时 vs 仓库的边界**：该脚本是 SuperNPC 运行时能力，真身在运行时镜像的 `/app/scripts/bailian-memory.py`。本章命令一律使用该运行时绝对路径，**不要**复制进本 Android 仓库，也不要假定仓库内存在 `scripts/bailian-memory.py`；脚本本体要去 SuperNPC 仓库改。

### 8.1 使用时机（何时读、何时写）
- **任务开始前先 `search`**（`--query` 用任务关键词）：涉及本组织平台约定 / CI 规范 / 流水线模板 / 密钥仓库注入 / 踩过的坑时；用户提到「上次 / 之前 / 老规矩」；长任务多轮后续轮次。
- **任务收尾再 `add`**：仅当产出跨仓库可复用的结论性知识（平台约定、排查经验、用户明确偏好、业务规则）时；`--content` ≤ 512 字符，讲清「结论 + 适用场景」。
- **不要写**：一次性流水、命令日志、本次 PR 临时上下文、未脱敏密钥、只在本仓库成立的临时信息。
- **已存在同结论用 `update`**（先 `search` 拿 `memory_node_id`），不要重复 `add`；结论被推翻就修正或删除。
- **失败不阻断主流程**：记忆调用失败只告警、继续任务；`DASHSCOPE_API_KEY` 未注入属预期快速失败，跳过即可。

### 8.2 实体与共享策略（强制）
- **库只有一份**：`memory_library_id` 写死为 `22fcd3f37eee42d6ac99cf25d03ac6c3`，全组织共用。
- **人只有一个键**：`user_id` = 触发者登录名本身（如 `qixiaoxin`），不拼组织、不拼仓库；同一人在所有仓库用同一键召回。
- **禁止**把 `repo_slug` / `CNB_ROOT_SLUG` / `CNB_GROUP_SLUG` 拼进 `user_id`。

### 8.3 接口与用法速查
- 服务地址 `https://dashscope.aliyuncs.com/api/v2/apps/memory`；鉴权 `Authorization: Bearer $DASHSCOPE_API_KEY`（账号级凭证，只经密钥仓库注入，严禁入库）。
- 接口：add `POST /add`、search `POST /memory_nodes/search`、list `GET /memory_nodes`、update `PATCH /memory_nodes/{id}`、delete `DELETE /memory_nodes/{id}`。
- 常用命令：
  ```bash
  python3 /app/scripts/bailian-memory.py list --page-size 5                        # 只读自检
  python3 /app/scripts/bailian-memory.py search --query "<关键词>"                 # 语义检索
  python3 /app/scripts/bailian-memory.py add --content "<结论，≤512字>"            # 沉淀结论
  ```
- `--user-id` 一般无需手写（自动推导为登录名）；验证写入链路必须用隔离测试实体（显式 `--user-id conn_check_<时间戳>`）并验证后 `delete` 清理，**严禁**为自检向共享实体写垃圾。
- **删除不可恢复**：`delete` 前必须先 `list` / `search` 确认 `memory_node_id`。
- 参数细节以 `python3 /app/scripts/bailian-memory.py <子命令> --help` 为准。

## 9. 本项目技术上下文（womenhealth-app-kaifa / LuminCore）

> 本章描述本仓库实际代码，供 Agent 快速建立项目认知。

### 9.1 项目概览

| 项目 | 说明 |
| --- | --- |
| 名称 | LuminCore（应用名 `top.mizhoubaobei.womenhealth`） |
| 类型 | Android 原生应用（Kotlin + Jetpack Compose） |
| 版本 | versionName 0.0.1 / versionCode 1（发版 tag：`v0.0.1`） |
| 作者 | 祁筱欣（RELEASE_KEY_DNAME：CN=祁筱欣, L=徐汇区, ST=上海市, C=CN） |
| SDK 范围 | minSdk 24 / targetSdk 36 / compileSdk 36（release.minorApiLevel=1） |
| Java 兼容 | 11 |
| 构建工具 | AGP 9.1.1、Kotlin 2.2.10、KSP 2.3.5、Version Catalog（`gradle/libs.versions.toml`） |
| 上游 API | Google Gemini（`gemini-3.5-flash`，OpenAI 之外的 Google 生成式接口） |
| 主要依赖 | Compose BOM + Material3、Room 2.7.0（KSP）、Retrofit 2.12.0 + OkHttp 4.10.0 + Moshi 1.15.2、coroutines、Roborazzi 1.59.0、Robolectric 4.16.1 |
| CNB 仓库 | `cnb.cool/XMZZUZHI/womenhealth-app-kaifa` |
| GitHub 镜像 | `github.com/xiaomizhoubaobei/womenhealth-app`（`main: push` 时 git-sync 自动同步） |
| GitCode 同步 | `sync-to-coding.yml` 以 SSH（用户 xiaomizhou）在 main push 时同步 |

应用为女性健康追踪工具：经期记录、周期阶段识别（月经期 / 卵泡期 / 易孕期 / 黄体期）、经期与排卵预测、趋势图表、AI 健康分析与在线咨询（数据匿名化后调用 Gemini）、每日健康追踪（饮水 / 睡眠 / 保暖 / 温宫调理）、基础体温（BBT）与体重记录、健康知识百科与辟谣。双使用模式：避孕模式（`CONTRACEPTION`）与备孕模式。

### 9.2 目录结构

```
womenhealth-app-kaifa/
├── app/
│   ├── build.gradle.kts          # 应用模块构建：签名配置、buildConfigField、依赖声明
│   ├── proguard-rules.pro
│   ├── agconnect-services.json / google-services.json   # Firebase / 华为配置（勿提交密钥变更）
│   └── src/
│       ├── main/java/top/mizhoubaobei/womenhealth/
│       │   ├── MainActivity.kt
│       │   ├── data/
│       │   │   ├── api/GeminiApi.kt        # Retrofit + Moshi：请求/响应模型、ApiService、RetrofitClient
│       │   │   ├── database/              # AppDatabase、PeriodDao、PeriodRecord（Room）
│       │   │   └── repository/PeriodRepository.kt   # CycleAnalysis 周期计算与阶段识别
│       │   ├── ui/
│       │   │   ├── components/            # 业务卡片：CalendarSection、CycleWheel、AiAnalysisCard、
│       │   │   │                          # BbtWeightTrackerCard、CycleAnalyticsCard、CycleTrendChartCard、
│       │   │   │                          # FuturePredictionsCard、NextPeriodPredictionCard、HealingGuideCard、
│       │   │   │                          # CycleEncyclopediaCard、MythBusterCard、WellnessTrackerCard、AddRecordSheet
│       │   │   ├── theme/                 # Color / Theme / Type（Material3 主题）
│       │   │   └── viewmodel/PeriodViewModel.kt  # StateFlow 状态机：记录、模式、追踪项、AI 状态
│       ├── test/java/                 # Robolectric 单测 + Roborazzi 截图测试（test/screenshots）
│       └── androidTest/java/         # Espresso 插桩测试
├── docs/architecture.md            # 技术架构 / 数据流 / 用户流程 mermaid 图
├── plans/                           # 45 份功能规划文档（新功能先落 plan 再动代码）
├── .cnb.yml                        # CNB 流水线（构建 / 发版 / GitHub 同步 / vscode 开发环境）
├── .cnb/web_trigger.yml            # main 分支「手动构建 APK」按钮
├── .github/workflows/
│   ├── build-and-release.yml       # GitHub 侧构建发版（JDK 17 temurin）
│   └── sync-to-coding.yml          # 同步 GitCode
├── CHANGELOG.md                     # Conventional Commits 格式变更日志（tag 发版时生成）
├── gradle/libs.versions.toml        # 版本目录：所有依赖/插件版本唯一入口
├── gradle.properties                # Gradle/JVM 参数 + 本地签名占位配置 + 签名开关
└── settings.gradle.kts              # 仓库镜像（阿里云/华为优先，官方兜底） + 模块声明
```

### 9.3 核心架构与数据流

```
MainActivity / Compose 组件树
      │
      ▼
PeriodViewModel（AndroidViewModel + StateFlow；SharedPreferences "lumin_core_prefs" 存当日追踪项与模式）
      │
      ├── commands/交互 → 记录 CRUD、模式切换、追踪打卡、触发 AI
      ▼
PeriodRepository ── Room（PeriodRecord/PeriodDao/AppDatabase）── 本地周期数据
      │                └─ calculateCycleAnalysis()：平均周期/经期、阶段识别、经期/排卵/易孕窗口预测
      └── RetrofitClient → GeminiApiService（gemini-3.5-flash，匿名化上下文后调用）
```

- UI 状态全部走 `StateFlow`（`_xxx` + `asStateFlow()` 暴露），**禁止**在 Composable 里直接持可变状态。
- 记录写入与 AI 分析都经 Repository；组件不直接碰 DAO / Retrofit。
- AI 调用返回 `AiState.Loading/Success/Error`，错误统一转中文提示。

### 9.4 关键约定

- **配置与默认值**：版本 / SDK / 依赖版本一律进 `gradle/libs.versions.toml`，`app/build.gradle.kts` 只引用；仓库源在 `settings.gradle.kts` 国内镜像优先（阿里云 / 华为），官方仓库兜底，缓解 429。
- **Secrets**：Secrets Gradle Plugin 读 `.env`（本地）/ `.env.example`（占位）；**Gemini Key 例外**，走 `buildConfigField`。
- **签名开关**（`gradle.properties`，见 9.5）：`ENABLE_V1_SIGNING=false`、`V2/V3/V4=true`；`signingEnabled()` 对未配置 / 空串 / 拼写错误一律视为开启，防止 CI 误传静默关闭签名。
- **测试**：单测用 Robolectric（`testOptions.unitTests.isIncludeAndroidResources = true`）；截图回归用 Roborazzi（改动 UI 组件后跑截图对比）；插桩测试在 `androidTest`。
- **文档先行**：新功能先在 `plans/` 加规划文档（命名 `<FEATURE>_PLAN.md` / `<FEATURE>_SPEC.md`），与现有 45 份保持同风格；架构图更新到 `docs/architecture.md`。
- **隐私**：健康数据仅 Room 本地 + 匿名化摘要外发；Manifest 仅声明 `INTERNET` 权限，新增敏感权限需在 PR 说明。

### 9.5 构建与签名链路（改动高风险区）

```text
CI 构建：
  1. chmod +x ./gradlew
  2. curl 下载 release.keystore（cnb-1329111128.cos.ap-guangzhou.myqcloud.com/release.keystore）
  3. ./gradlew assembleRelease
     - 签名变量：RELEASE_STORE_FILE / RELEASE_STORE_PASSWORD(=$KEYSTORE_PASSWORD) /
       RELEASE_KEY_ALIAS / RELEASE_KEY_PASSWORD(=$KEY_PASSWORD)，由密钥仓库导入
     - 构建后 shred -u 删除 keystore
  4. apksigner verify --print-certs → 与密钥仓库的 EXPECTED_SIGNING_CERT_SHA256 强校验，不一致 exit 1
  5. 生成 SHA256/SHA1/MD5 校验和；产物 release/LuminCore-v${VERSION}-${BUILD_NUMBER}.apk + latest 软链
```

- **本地开发签名**：`gradle.properties` 里 `RELEASE_STORE_FILE=release.keystore` 等为占位（密码 `PLACEHOLDER`），本地构建 release 需自行提供 keystore，**严禁把真实密码提交进仓库**。
- **签名版本规则**：minSdk 24 起 V2 已覆盖，故 V1 关闭以减体积；**V4 必须建立在 V2 或 V3 之上**，两者皆关时构建脚本自动兜底启用 V2 并 warn——调整开关时保留此兜底，勿绕过。
- **发版流程**：任意分支打 tag（`${CNB_EVENT}=tag_push`）→ 构建 + 证书校验 + changelog（`cnbcool/changelog` 产出 `LATEST_CHANGELOG.md`）→ 按 `feat`/`fix` 分类生成 `RELEASE_NOTES.md` → `git:release` 建 Release → 挂 APK 附件。Release 标题直接取构建脚本从 `app/build.gradle.kts` 解析的 `versionName`（当前惯例 tag 形如 `v<versionName>`），**发版前先把版本号改好再打 tag**，避免 Release 标题与实际版本错位。
- **PR 构建触发条件**（`ifModify`）：仅 `app/**`、`gradle/**`、根构建脚本、`gradlew`、`gradle.properties`、`proguard-rules.pro` 变更才触发构建；纯文档 / plan 改动自动跳过。

### 9.6 开发环境

- **本地**：Android Studio（JDK 与 Gradle 由 wrapper 管理），`./gradlew assembleDebug` 联调；模拟器 / 真机安装后验证 Compose UI 与 Room 读写。
- **CNB vscode 开发环境**（`.cnb.yml` `vscode` stage）：镜像 `docker.cnb.cool/xmzzuzhi/cnb-docker/android:0.0.1`，预装 sudo、Node.js 24（AI CLI 依赖）、Claude / Qwen / CodeBuddy / Qoder CLI、lsof / net-tools / jq / git-lfs；同样挂 gradle 缓存卷。修改该 stage 时注意 sudo 先装、后装 Node.js 的顺序依赖。

### 9.7 代码质量与提交规范

- **风格**：Kotlin 官方风格（`kotlin.code.style=official`），Compose 单一职责组件、状态上移 ViewModel；行宽保持可读，导入顺序与项目现状一致。
- **提交**：Conventional Commits 中文描述（见第 1 章）；发版相关变更（版本号、签名、`.cnb.yml`）建议带 `ci` / `signing` scope。
- **CI 门禁**：CNB `pr-build-test`（编译）+ tag 发版链路（证书校验）；GitHub 侧 `build-and-release.yml`（JDK 17 temurin，依赖缓存）双保险。

### 9.8 CI / 自动化一览

| 配置 | 触发 | 作用 |
| --- | --- | --- |
| `.cnb.yml` `main.push` sync-to-github | main 推送 | git-sync 同步到 GitHub 镜像（`force: true`） |
| `.cnb.yml` `pull_request` pr-build-test | PR（构建文件变更） | Docker 构建 assembleRelease，PR 合入前验编译 |
| `.cnb.yml` `tag_push` build-and-release | 打 tag | 构建 + apksigner 证书强校验 + Release + APK 附件 |
| `.cnb.yml` `web_trigger_build_apk` | main 分支按钮「手动构建 APK」 | 完整构建链（不含发版阶段） |
| `.cnb.yml` `vscode` | NPC 开发环境 | AI CLI / 系统依赖安装 |
| `.github/workflows/build-and-release.yml` | main push（构建文件路径）/ 手动 | GitHub 侧构建发版 |
| `.github/workflows/sync-to-coding.yml` | main push / 手动 | SSH 同步 GitCode（xiaomizhou） |

> 本表须与实际文件保持一致：新增 / 删除流水线时同步更新本节。

### 9.9 Agent 工作指引

1. **先读再改**：动代码前读对应组件 + `PeriodRepository` / `PeriodViewModel` 的真实实现；动构建先读 9.5 链路。
2. **保持分层**：UI 组件只做渲染与事件转发；状态在 ViewModel；数据访问在 Repository / DAO；网络模型在 `data/api`。
3. **新功能走 plan**：先在 `plans/` 落文档再实现；图表 / 卡片类 UI 参照现有 `ui/components` 卡片风格。
4. **隐私红线**：不外发原始健康数据；Gemini 请求内容先匿名化；错误提示不含堆栈原文。
5. **构建配置改动**本地 `./gradlew assembleDebug` 验证后再提交；签名 / 发版相关改动格外谨慎（证书校验失败会阻断发版）。
6. **密钥纪律**：`GEMINI_API_KEY` / keystore 密码 / `EXPECTED_SIGNING_CERT_SHA256` 只来自密钥仓库或本地 `.env`，严禁写入代码、`.cnb.yml`、文档或评论。
7. **双端 PR**：CNB PR 建好后同步在 GitHub 镜像仓库建一模一样的 PR（见 3.5）。

### 9.10 参考文档

- `README.md` — 项目介绍与目录导航
- `docs/architecture.md` — 技术架构 / 数据流 / 用户流程图
- `plans/` — 全部功能规划（45 份，含 AI 混合架构、云同步、加密、数据可视化等）
- `CHANGELOG.md` — 发版变更日志
- `CI_CD_SIGNING_CONFIG.md` — CI/CD 与签名配置说明
