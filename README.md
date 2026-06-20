# NextGen AI Starter

[简体中文](#简体中文) | [English](#english)

A Spring Boot 3 + Vue 3 starter for OpenAI-compatible streaming chat. It is designed to be cloned, configured, and running in minutes while still showing clean backend modularization, SSE streaming, and a production-minded frontend.

---

## 简体中文

### 项目定位

NextGen AI Starter 是一个面向开发者的 AI 对话应用脚手架：后端使用 Spring Boot 3 多模块架构，前端使用 Vue 3 + TypeScript + Vite，通过 SSE 实现真实流式打字机体验。

### 核心亮点

- **OpenAI 兼容协议**：支持 OpenAI 官方、阿里云百炼 DashScope compatible-mode、自建兼容网关。
- **真流式输出**：后端 WebFlux 消费模型 SSE，前端 Fetch ReadableStream 逐块解析。
- **清晰多模块**：`starter-common`、`starter-core`、`starter-web` 分离通用模型、核心服务与 Web API。
- **前端完整体验**：支持 Enter 发送、Shift+Enter 换行、停止生成、清空对话、错误提示和自动滚动。
- **多轮上下文**：前端会携带最近 8 条已完成消息，让模型回答能承接上一轮对话。
- **安全配置边界**：真实密钥只放 `.env` 或 `application-dev.yml`，并被 `.gitignore` 排除。

### 项目结构

```text
nextgen-ai-starter/
├── ai-backend/
│   ├── starter-common/   # shared model contracts
│   ├── starter-core/     # provider config and streaming chat service
│   └── starter-web/      # Spring Boot app and SSE controller
├── ai-frontend/          # Vue 3 + Vite chat UI
├── deploy/init.sql       # optional database bootstrap script
└── docs/                 # screenshots and docs
```

### 快速开始

后端：

```bash
cd ai-backend
cp starter-web/src/main/resources/application-dev.yml.example starter-web/src/main/resources/application-dev.yml
# 编辑 application-dev.yml 或设置 AI_API_KEY
mvn spring-boot:run -pl starter-web
```

前端：

```bash
cd ai-frontend
npm install
npm run dev
```

打开 `http://localhost:5173`，后端默认运行在 `http://localhost:8080`。

### 配置示例

```yaml
ai:
  api-key: ${AI_API_KEY}
  base-url: https://dashscope.aliyuncs.com/compatible-mode
  model: qwen-plus
  chat-path: /v1/chat/completions
```

### 适合展示的能力

- Spring Boot 自动配置与多模块工程拆分
- WebFlux + SSE 流式响应
- OpenAI-compatible provider adapter
- Vue 3 组合式 API 与流式 UI 状态管理
- 密钥隔离与本地开发配置规范

---

## English

### What It Is

NextGen AI Starter is a developer-friendly AI chat starter. The backend uses a Spring Boot 3 multi-module architecture, while the frontend uses Vue 3, TypeScript, and Vite. It streams model output through SSE for a real typewriter-style chat experience.

### Highlights

- **OpenAI-compatible protocol** for OpenAI, DashScope compatible mode, and self-hosted compatible gateways.
- **Real streaming** with Spring WebFlux on the backend and Fetch ReadableStream parsing on the frontend.
- **Clean module boundaries** across `starter-common`, `starter-core`, and `starter-web`.
- **Polished chat UI** with Enter send, Shift+Enter newline, stop generation, clear conversation, error states, and auto-scroll.
- **Multi-turn context**: the frontend sends the latest 8 completed messages so responses can follow the conversation.
- **Secret-safe setup** with local-only `.env` / `application-dev.yml` files excluded from Git.

### Project Structure

```text
nextgen-ai-starter/
├── ai-backend/
│   ├── starter-common/   # shared model contracts
│   ├── starter-core/     # provider config and streaming chat service
│   └── starter-web/      # Spring Boot app and SSE controller
├── ai-frontend/          # Vue 3 + Vite chat UI
├── deploy/init.sql       # optional database bootstrap script
└── docs/                 # screenshots and docs
```

### Quick Start

Backend:

```bash
cd ai-backend
cp starter-web/src/main/resources/application-dev.yml.example starter-web/src/main/resources/application-dev.yml
# edit application-dev.yml or set AI_API_KEY
mvn spring-boot:run -pl starter-web
```

Frontend:

```bash
cd ai-frontend
npm install
npm run dev
```

Open `http://localhost:5173`. The backend runs on `http://localhost:8080`.

### Example Config

```yaml
ai:
  api-key: ${AI_API_KEY}
  base-url: https://dashscope.aliyuncs.com/compatible-mode
  model: qwen-plus
  chat-path: /v1/chat/completions
```

### Portfolio Value

This project demonstrates Spring Boot modularization, WebFlux SSE streaming, provider adapter design, Vue streaming state management, and safe local secret configuration.

## Repository Topics

`spring-boot`, `vue`, `typescript`, `sse`, `openai-compatible`, `ai-chat`
