# Simple Frontend Generator

[![license](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-21+-orange.svg)](#)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.x-brightgreen.svg)](#)
[![Vue](https://img.shields.io/badge/Vue-3.x-42b883.svg)](#)
[![LangChain4j](https://img.shields.io/badge/LangChain4j-1.x-purple.svg)](#)
[![DeepSeek](https://img.shields.io/badge/DeepSeek-V4_Pro-4B7BEC.svg)](#)

AI-driven code generation platform powered by **DeepSeek V4 Pro**. Generate HTML, multi-file, and Vue.js projects from natural language — with built-in RAG design retrieval, image collection, and Mermaid diagram generation.

[Quick Start](#quick-start) · [Features](#features) · [How It Works](#how-it-works) · [Architecture](#architecture) · [Tech Stack](#tech-stack)

[中文文档](README_CN.md)

---

## Features

### Multi-Type Code Generation
- **HTML single-page** — landing pages, dashboards, marketing sites
- **Multi-file project** — structured frontend projects with CSS/JS separation
- **Vue.js application** — full Vue 3 SPA with routing, components, and build config

### DeepSeek V4 Pro + LangChain4j

The platform leverages LangChain4j to build a production-grade AI pipeline around DeepSeek V4 Pro:

| Capability | Implementation |
|-----------|---------------|
| **Streaming Chat** | SSE-based real-time token streaming via LangChain4j `TokenStream`; frontend renders incrementally |
| **Reasoning Mode** | DeepSeek V4 Pro `thinking` toggle — auto-enabled for complex Vue generation, disabled for lightweight tasks |
| **Tool Calling** | 6 AI tools via LangChain4j `@Tool`: `readDir`, `readFile`, `writeFile`, `modifyFile`, `deleteFile`, `exit` |
| **Structured Output** | `@SystemMessage` from resource templates; POJO bindings for code results |
| **Conversation Memory** | Redis-backed `ChatMemoryStore` with session TTL; multi-turn context preserved |
| **Multi-Modal** | Text + image inputs via LangChain4j `UserMessage` for screenshot-based editing |

The AI agent autonomously plans, reads, writes, and modifies project files — users only describe what they want.

### RAG Design Retrieval

A lightweight Retrieval-Augmented Generation pipeline matches user intent against 70+ professional design specifications:

```
User Prompt → Embedding (text-embedding-v3, 1024-dim)
    → Qdrant Vector Search (Cosine similarity)
        → Top-K matching designs injected into system prompt
            → AI generates code matching the design style
```

**Design Library** covers tech brands (Apple, Stripe, Figma, Vercel, Supabase, Notion), automotive (Tesla, Ferrari, Lamborghini), fashion (Nike, Starbucks), AI (OpenAI, Anthropic, Midjourney), and many more.

**Auto-Indexing**: On startup, scans `design-md/*.md`, embeds all documents, indexes into Qdrant — zero manual setup.

### Visual Asset Pipeline
- **Pexels** — searches and injects reference images matching the theme
- **Undraw** — fetches SVG illustrations for hero sections
- **Mermaid** — generates architecture diagrams via Puppeteer

### One-Click Deploy
- Auto-build Vue projects (`npm install` + `npm run build`)
- Deploy to local static server (`/api/static/{deployKey}/...`)
- Automatic screenshot for app covers
- Visual element selection — click any element on preview for targeted edits

---

## Screenshots

| Login | Home | Generation |
|-------|------|------------|
| ![Login](docs/images/Login%20Page.png) | ![Home](docs/images/Home%20Page.png) | ![Generation](docs/images/Run%20Page.png) |

---

## How It Works

```
User: "Build a SaaS landing page like Stripe"
  ↓
Routing Service → detects "HTML page"
  ↓
RAG: searches "stripe.md" design → injects style tokens
  ↓
Image Collection: fetches theme-matched Pexels + Undraw assets
  ↓
DeepSeek V4 Pro → streams HTML/CSS/JS token by token (SSE)
  ↓
Parser extracts code → Saver writes to disk
  ↓
One-click Deploy → accessible URL + auto screenshot
  ↓
Preview → click element → "make this button larger" → targeted edit
```

---

## Architecture

```
┌──────────────────────────────────────────────────┐
│              Vue 3 Frontend                       │
│  Ant Design Vue · TypeScript · Pinia             │
└────────────────┬─────────────────────────────────┘
                 │ HTTP / SSE
┌────────────────▼─────────────────────────────────┐
│          Spring Boot 3.5 (port 8123)             │
│                                                   │
│  ┌─────────┐  ┌──────────────┐  ┌─────────────┐ │
│  │Controller│  │ AI Services   │  │Core Pipeline│ │
│  │ (REST)  │  │(LangChain4j) │  │Parse→Save→Deploy│
│  └─────────┘  └──────┬───────┘  └─────────────┘ │
│                       │                           │
│  ┌────────────────────▼────────────────────────┐ │
│  │          LangChain4j AI Layer                │ │
│  │  • CodeGen Service (3 code types)           │ │
│  │  • Image Collection Plan Service            │ │
│  │  • RAG Design Retriever                     │ │
│  │  • 6 File-Operation Tools                   │ │
│  └─────────────────────────────────────────────┘ │
└────────┬─────────────────────┬───────────────────┘
         │                     │
  ┌──────▼──────┐    ┌────────▼────────┐
  │  DeepSeek    │    │  Embedding v3   │
  │  V4 Pro      │    │  (1024-dim)     │
  └─────────────┘    └─────────────────┘
         │                     │
┌────────▼─────────────────────▼───────────────────┐
│              Data Layer                            │
│  MySQL 8.0 · Redis 7 · Qdrant · Tencent COS      │
└───────────────────────────────────────────────────┘
```

---

## Quick Start

### Prerequisites
- JDK 21+ · Node.js 18+ · Docker & Docker Compose

### 1. Start Infrastructure
```bash
docker-compose up -d   # MySQL 8.0 + Redis 7 + Qdrant
```

### 2. Initialize Database
```bash
# Run sql/create_table.sql in MySQL
```

### 3. Configure
Create `src/main/resources/application-local.yaml`:

```yaml
langchain4j:
  open-ai:
    chat-model:
      base-url: https://api.deepseek.com/v1
      api-key: your-deepseek-api-key
      model-name: deepseek-v4-pro
    embedding-model:
      base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
      api-key: your-embedding-api-key
      model-name: text-embedding-v3

spring:
  datasource:
    url: jdbc:mysql://localhost:3308/ccy_ai_code_mother
    username: root
    password: your-password
  data:
    redis:
      host: localhost
      port: 6381
```

### 4. Start
```bash
# Backend → http://localhost:8123/api
./mvnw spring-boot:run

# Frontend → http://localhost:5173
cd ccy_ai_frontend && npm install && npm run dev
```

### 5. API Docs
Visit `http://localhost:8123/api/doc.html` (Knife4j Swagger UI)

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| AI Framework | LangChain4j 1.x |
| LLM | DeepSeek V4 Pro (reasoning + streaming) |
| Embedding | text-embedding-v3 (1024-dim) |
| Backend | Spring Boot 3.5 · Java 21 · MyBatis-Flex |
| Frontend | Vue 3 · TypeScript · Ant Design Vue 4 · Pinia |
| Database | MySQL 8.0 |
| Cache / Session | Redis 7 |
| Vector DB | Qdrant |
| Object Storage | Tencent COS |
| Build | Maven · Vite |
| Infrastructure | Docker Compose |

---

## License

MIT © 2026
