# 更新日志

所有项目的显著变更都将记录在此文件中。

格式基于[Keep a Changelog](https://keepachangelog.com/zh-CN/1.0.0/)，
并且本项目遵循[语义化版本](https://semver.org/lang/zh-CN/)。

---

## [v0.0.2] - 2026-12-04

> 功能完善阶段：模块化架构重构、AI 能力上线与合规文档补齐。

### 新增 (Added)

- 模块化日志记录与图表组件、导航与首页重构
- AI 周期分析与深度报告（数据匿名化后调用 Gemini）
- 应用设置、追踪与日屏幕页
- 桌面小组件与应用工具
- 原生密钥保护与反篡改系统
- 统一网络客户端并集成 HTTPDNS
- 应用商店合规文档（隐私政策与第三方共享个人信息清单）

### 变更 (Changed)

- 数据层重构为分层架构（Domain / Repository / DAO）
- 签名配置改为纯环境变量读取，密钥不入库
- 构建配置整合：版本目录统一依赖、阿里云/华为云 Maven 镜像

### 修复 (Fixed)

- 恢复签名变量读取链，修复 PR 门禁 missing storeFile
- 恢复被整文件重写误删的 `android.useAndroidX` 与 `kotlin.compiler.execution.strategy` 配置

## [v0.0.1] - 2026-03-15

> 项目初始化阶段，完成 LuminCore 健康助手的基础搭建。

### 新增 (Added)

- 初始化女性健康应用，完成主程序和基础功能

### 修复 (Fixed)

- 修复所有图标资源文件被 UTF-8 编码损坏的问题

### 变更 (Changed)

- 将项目统一命名为 LuminCore，原"女性健康助手"更名为"LuminCore - 健康助手"

---

[v0.0.1]: https://github.com/XMZZUZHI/womenhealth-app-kaifa/releases/tag/v0.0.1
[v0.0.2]: https://github.com/XMZZUZHI/womenhealth-app-kaifa/releases/tag/v0.0.2

最后更新日期: 2026年12月04日
文档维护人：祁筱欣
