# NextGen AI Starter

[简体中文](#简体中文) | [English](#english)

A Spring Boot 3 + Vue 3 starter for OpenAI-compatible streaming chat. It demonstrates backend modularization, SSE streaming, request validation, Vue chat UX, and CI verification.

> Resume and interview brief: [PORTFOLIO.md](PORTFOLIO.md)
> Enterprise architecture: [docs/ENTERPRISE_ARCHITECTURE.md](docs/ENTERPRISE_ARCHITECTURE.md)

---

## 简体中文

### 项目亮点

- **Spring Boot 多模块架构**：`starter-common`、`starter-core`、`starter-web` 分离模型、服务和 Web API。
- **OpenAI-compatible 协议**：支持 OpenAI、DashScope compatible mode 和自建兼容网关。
- **真实流式输出**：后端通过 WebFlux 消费 SSE，前端通过 Fetch ReadableStream 实现打字机体验。
- **请求边界清晰**：`ChatRequestValidator` 集中校验空请求、超长 prompt 和过多上下文消息。
- **Vue 3 聊天体验**：支持 Enter 发送、Shift+Enter 换行、停止生成、清空会话和自动滚动。
- **自动化验证**：前端构建和后端 JUnit 测试都进入 GitHub Actions。

### 快速开始

后端：

```bash
cd ai-backend
cp starter-web/src/main/resources/application-dev.yml.example starter-web/src/main/resources/application-dev.yml
mvn spring-boot:run -pl starter-web
```

前端：

```bash
cd ai-frontend
npm install
npm run dev
```

打开 `http://localhost:5173`，后端默认运行在 `http://localhost:8080`。

### 常用命令

```bash
cd ai-backend && mvn test
cd ai-frontend && npm run build
```

### 配置示例

```yaml
ai:
  api-key: ${AI_API_KEY}
  base-url: https://dashscope.aliyuncs.com/compatible-mode
  model: qwen-plus
  chat-path: /v1/chat/completions
```

---

## English

### Highlights

- **Spring Boot multi-module backend** with common, core, and web boundaries.
- **OpenAI-compatible protocol** for OpenAI, DashScope compatible mode, and compatible gateways.
- **Real streaming UX** with WebFlux SSE and frontend ReadableStream parsing.
- **Central request validation** for empty requests, long prompts, and context limits.
- **Vue 3 chat UI** with send shortcuts, cancellation, clear conversation, errors, and auto-scroll.
- **CI verification** for frontend build and backend JUnit tests.

### Repository Topics

`spring-boot`, `vue`, `typescript`, `sse`, `openai-compatible`, `ai-chat`
