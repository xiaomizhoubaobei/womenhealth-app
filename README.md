# LuminCore (女性智能健康助手)

![版本](https://img.shields.io/badge/版本-0.0.2-brightgreen)
![平台](https://img.shields.io/badge/平台-Android-blue)
![仓库大小](https://img.shields.io/github/repo-size/xiaomizhoubaobei/womenhealth-app)
![提交活动](https://img.shields.io/github/commit-activity/w/xiaomizhoubaobei/womenhealth-app)
![语言](https://img.shields.io/badge/语言-Kotlin-orange)
![许可证](https://img.shields.io/badge/许可证-自定义许可证-yellow)
![API](https://img.shields.io/badge/API-24%2B-green)
![状态](https://img.shields.io/badge/状态-活跃开发中-success)
![GitHub last commit](https://img.shields.io/github/last-commit/xiaomizhoubaobei/womenhealth-app)

LuminCore 是一款专注于女性智能生理期管理、周期状态预测与AI健康分析的 Android 应用程序。

## ✨ 核心特性 (Features)

* **智能生理期管理与预测**：帮助用户科学记录与跟踪生理周期状态。
* **AI 健康分析**：深度集成 **Google Gemini API**，提供智能化的健康建议与分析对话。
* **高可用与安全网络**：集成**腾讯云 HTTPDNS (MSDKDns)**，有效防止 DNS 劫持，降低网络请求延迟，保障通信高连通率。
* **现代化 Android 架构**：采用单 Activity 多 Compose 页面的原生现代架构，提升应用性能与维护体验。

## 🛠 技术栈 (Tech Stack)

* **语言**: Kotlin
* **UI 框架**: Jetpack Compose (Material Design 3)
* **网络请求**: Retrofit2, OkHttp3
* **DNS 解析**: 腾讯云 HTTPDNS (Tencent MSDKDnsResolver)
* **AI 引擎**: Google Gemini API
* **依赖注入**: Dagger Hilt
* **异步处理**: Kotlin Coroutines & Flow

## 🚀 快速开始 (Getting Started)

### 环境要求
* Android Studio (推荐最新版 Koala 或以上)
* JDK 17 
* Android SDK (Min API 24+)

### 构建与运行
1. 将项目克隆或下载到本地。
2. 在 Android Studio 中打开项目。
3. 等待 Gradle 依赖自动同步完成。
4. 连接 Android 设备或启动模拟器，点击运行 (Run `app`)。

## 📁 核心目录说明

```text
/app/src/main/java/top/mizhoubaobei/womenhealth/
  ├── data/           # 数据层（网络 API 请求、Room 数据库、数据模型等）
  │   └── api/        # 包含 Gemini API 客户端、HttpDnsManager 及 OkHttp 拦截器
  ├── di/             # 依赖注入层（Hilt Modules）
  ├── domain/         # 领域层（业务逻辑与 UseCases）
  ├── ui/             # 表现层（Jetpack Compose 界面、组件库、主题样式）
  └── WomenHealthApplication.kt  # 应用程序入口
```

## 📡 关于 HTTPDNS 

本项目网络请求启用了 **腾讯云 HTTPDNS** 解析能力：
- `HttpDnsManager` 在 `Application` 启动时进行初始化加载配置。
- 借助于 `OkHttpDnsInterceptor`，HTTPDNS 被无缝注入到 Retrofit 的底层 OkHttpClient 中。
- 如果 HTTPDNS 发生异常或未获取到 IP，自动安全降级回系统 LocalDNS (`Dns.SYSTEM`)。
