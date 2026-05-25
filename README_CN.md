# Simple Frontend Generator

[![license](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-21+-orange.svg)](#)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.x-brightgreen.svg)](#)
[![Vue](https://img.shields.io/badge/Vue-3.x-42b883.svg)](#)
[![LangChain4j](https://img.shields.io/badge/LangChain4j-1.x-purple.svg)](#)
[![DeepSeek](https://img.shields.io/badge/DeepSeek-V4_Pro-4B7BEC.svg)](#)

基于 **DeepSeek V4 Pro** 的 AI 驱动全栈代码生成平台。使用自然语言描述即可自动生成 HTML 页面、多文件项目及 Vue.js 工程，集成 RAG 设计规范检索、图片素材采集与 Mermaid 架构图生成。

[快速开始](#快速开始) · [核心特性](#核心特性) · [工作流程](#工作流程) · [技术架构](#技术架构) · [技术栈](#技术栈)

[English](README.md)

---

## 核心特性

### 多类型代码生成
- **HTML 单页面** — 落地页、仪表盘、营销网站，即时生成
- **多文件项目** — 结构化前端项目，CSS/JS 分离
- **Vue.js 工程** — 完整 Vue 3 SPA，包含路由、组件与构建配置

### DeepSeek V4 Pro + LangChain4j 深度整合

平台基于 LangChain4j 构建了一套生产级 AI 流水线，充分利用 DeepSeek V4 Pro 的能力：

| 能力 | 实现方式 |
|------|---------|
| **流式对话** | 基于 LangChain4j `TokenStream` 的 SSE 实时推送，前端逐 token 渲染 |
| **推理模式** | DeepSeek V4 Pro `thinking` 开关 — 复杂 Vue 生成自动开启，轻量任务关闭 |
| **工具调用** | 6 个 AI 工具通过 LangChain4j `@Tool` 注册：`readDir`、`readFile`、`writeFile`、`modifyFile`、`deleteFile`、`exit` |
| **结构化输出** | `@SystemMessage` 加载提示词模板；POJO 绑定代码生成结果 |
| **对话记忆** | Redis 存储会话上下文，自动 TTL 过期，支持多轮连续对话 |
| **多模态输入** | LangChain4j `UserMessage` 支持文本+截图，实现截图驱动的定向修改 |

AI Agent 能够自主规划、读取、写入、修改项目文件 — 用户只需用自然语言描述需求即可。

### RAG 设计规范检索

一套轻量级的 RAG（检索增强生成）流程，将用户意图与 70+ 专业设计规范进行向量匹配：

```
用户输入 → 文本向量化 (text-embedding-v3, 1024维)
    → Qdrant 向量检索 (余弦相似度)
        → Top-K 匹配的设计规范注入系统提示词
            → AI 生成符合该设计风格的代码
```

**设计库**覆盖科技品牌（Apple、Stripe、Figma、Vercel、Supabase、Notion）、汽车（Tesla、Ferrari、Lamborghini）、时尚/零售（Nike、Starbucks）、AI（OpenAI、Anthropic、Midjourney）等 70+ 套设计规范。

**自动索引**：启动时扫描 `design-md/*.md`，自动向量化并写入 Qdrant，无需手动配置。

### 图片素材采集
- **Pexels** — 搜索与主题匹配的参考图片并注入提示词
- **Undraw** — 获取 SVG 插画素材，适合落地页 Hero 区域
- **Mermaid** — 通过 Puppeteer 渲染生成架构图、流程图

### 一键部署
- Vue 项目自动构建（`npm install` + `npm run build`）
- 部署到本地静态服务（`/api/static/{deployKey}/...`）
- 自动截图生成应用封面
- 可视化元素选取 — 在预览页点击任意元素即可发起定向修改

---

## 项目截图

| 登录 | 首页 | 生成运行 |
|------|------|----------|
| ![登录](docs/images/Login%20Page.png) | ![首页](docs/images/Home%20Page.png) | ![生成](docs/images/Run%20Page.png) |

---

## 工作流程

```
用户: "帮我生成一个类似 Stripe 风格的 SaaS 落地页"
  ↓
路由服务 → 识别为 "HTML 页面"
  ↓
RAG: 检索 "stripe.md" 设计规范 → 注入配色、字体、间距风格
  ↓
图片采集: 获取金融科技主题的 Pexels 图片 + Undraw 插画
  ↓
DeepSeek V4 Pro → 流式生成 HTML/CSS/JS（逐 token 推送）
  ↓
解析器提取代码 → 写入文件系统
  ↓
一键部署 → 生成访问链接 + 自动截图
  ↓
预览 → 点击元素 → "把这个按钮放大一些" → 定向修改
```

---

## 技术架构

```
┌──────────────────────────────────────────────────┐
│              Vue 3 前端                            │
│  Ant Design Vue · TypeScript · Pinia             │
└────────────────┬─────────────────────────────────┘
                 │ HTTP / SSE
┌────────────────▼─────────────────────────────────┐
│          Spring Boot 3.5 (端口 8123)              │
│                                                   │
│  ┌─────────┐  ┌──────────────┐  ┌─────────────┐ │
│  │Controller│  │ AI 服务       │  │核心流水线    │ │
│  │ (REST)  │  │(LangChain4j) │  │解析→保存→部署│ │
│  └─────────┘  └──────┬───────┘  └─────────────┘ │
│                       │                           │
│  ┌────────────────────▼────────────────────────┐ │
│  │          LangChain4j AI 层                   │ │
│  │  • 代码生成服务 (3 种代码类型)                │ │
│  │  • 图片采集规划服务                          │ │
│  │  • RAG 设计规范检索                          │ │
│  │  • 6 个文件操作工具                          │ │
│  └─────────────────────────────────────────────┘ │
└────────┬─────────────────────┬───────────────────┘
         │                     │
  ┌──────▼──────┐    ┌────────▼────────┐
  │  DeepSeek    │    │  Embedding v3   │
  │  V4 Pro      │    │  (1024维)       │
  └─────────────┘    └─────────────────┘
         │                     │
┌────────▼─────────────────────▼───────────────────┐
│              数据层                                │
│  MySQL 8.0 · Redis 7 · Qdrant · 腾讯云 COS      │
└───────────────────────────────────────────────────┘
```

---

## 快速开始

### 环境要求
- JDK 21+ · Node.js 18+ · Docker & Docker Compose

### 1. 启动基础设施
```bash
docker-compose up -d   # MySQL 8.0 + Redis 7 + Qdrant
```

### 2. 初始化数据库
```bash
# 在 MySQL 中执行 sql/create_table.sql
```

### 3. 配置文件
创建 `src/main/resources/application-local.yaml`：

```yaml
langchain4j:
  open-ai:
    chat-model:
      base-url: https://api.deepseek.com/v1
      api-key: 你的deepseek-api-key
      model-name: deepseek-v4-pro
    embedding-model:
      base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
      api-key: 你的embedding-api-key
      model-name: text-embedding-v3

spring:
  datasource:
    url: jdbc:mysql://localhost:3308/ccy_ai_code_mother
    username: root
    password: 你的密码
  data:
    redis:
      host: localhost
      port: 6381
```

### 4. 启动
```bash
# 后端 → http://localhost:8123/api
./mvnw spring-boot:run

# 前端 → http://localhost:5173
cd ccy_ai_frontend && npm install && npm run dev
```

### 5. API 文档
访问 `http://localhost:8123/api/doc.html`（Knife4j Swagger 文档）

---

## 技术栈

| 层级 | 技术 |
|------|------|
| AI 框架 | LangChain4j 1.x |
| 大模型 | DeepSeek V4 Pro（推理 + 流式） |
| 向量模型 | text-embedding-v3（1024维） |
| 后端 | Spring Boot 3.5 · Java 21 · MyBatis-Flex |
| 前端 | Vue 3 · TypeScript · Ant Design Vue 4 · Pinia |
| 数据库 | MySQL 8.0 |
| 缓存/会话/记忆 | Redis 7 |
| 向量库 | Qdrant |
| 对象存储 | 腾讯云 COS |
| 构建 | Maven（后端）· Vite（前端） |
| 基础设施 | Docker Compose |

---

## 许可证

MIT © 2026
