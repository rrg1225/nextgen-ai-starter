# NextGen AI Starter

[![CI](https://github.com/rrg1225/nextgen-ai-starter/actions/workflows/ci.yml/badge.svg)](https://github.com/rrg1225/nextgen-ai-starter/actions/workflows/ci.yml)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3-6DB33F?logo=springboot)
![Vue](https://img.shields.io/badge/Vue-3-42B883?logo=vuedotjs)
![TypeScript](https://img.shields.io/badge/TypeScript-Ready-3178C6?logo=typescript)
![SSE](https://img.shields.io/badge/Streaming-SSE-7C3AED)

NextGen AI Starter is a Spring Boot 3 + Vue 3 starter for OpenAI-compatible streaming chat. It is structured as a real full-stack template: multi-module backend, provider adapter, request validation, streaming API, and polished chat UI.

> Resume and interview brief: [PORTFOLIO.md](PORTFOLIO.md)
> Enterprise architecture: [docs/ENTERPRISE_ARCHITECTURE.md](docs/ENTERPRISE_ARCHITECTURE.md)

## Highlights

- Spring Boot multi-module backend: `starter-common`, `starter-core`, and `starter-web`.
- OpenAI-compatible chat completions protocol.
- WebFlux SSE streaming from model provider to frontend.
- Vue 3 + TypeScript chat UI with cancellation, context, and auto-scroll.
- Exportable Markdown transcripts for debugging, demos, and prompt review.
- Central request validation for empty requests, long prompts, and context limits.
- Secret-safe local configuration through `.env` or `application-dev.yml`.
- CI for frontend build and backend package compilation.

## Architecture

```text
Vue 3 chat UI
  -> Fetch ReadableStream
  -> Spring Boot WebFlux controller
  -> OpenAI-compatible provider adapter
  -> SSE stream back to browser
```

| Module | Purpose |
| --- | --- |
| `ai-backend/starter-common` | Shared model contracts |
| `ai-backend/starter-core` | Provider config and streaming chat service |
| `ai-backend/starter-web` | Spring Boot app, controller, validation |
| `ai-frontend` | Vue 3 chat interface |

## Quick Start

Backend:

```bash
cd ai-backend
cp starter-web/src/main/resources/application-dev.yml.example starter-web/src/main/resources/application-dev.yml
mvn spring-boot:run -pl starter-web
```

Frontend:

```bash
cd ai-frontend
npm install
npm run dev
```

Open `http://localhost:5173`. The backend defaults to `http://localhost:8080`.

## Configuration

```yaml
ai:
  api-key: ${AI_API_KEY}
  base-url: https://dashscope.aliyuncs.com/compatible-mode
  model: qwen-plus
  chat-path: /v1/chat/completions
```

## Verification

```bash
cd ai-backend && mvn -B -DskipTests package
cd ai-frontend && npm test && npm run build
```

## Practical Workflow

Use the chat UI to test a provider, stop long generations, preserve session context, and export a Markdown transcript for issue reports or prompt review. The frontend enforces the same 8,000-character prompt limit as the backend validator before opening the SSE stream.

## Production Readiness

- Provider keys stay outside Git through environment variables or ignored dev config.
- Frontend type checks run independently from the production bundle.
- Backend modules keep contracts, provider adapters, and web endpoints separated.
- CI verifies both the Maven package and Vue TypeScript build.

## Roadmap

- Add provider health checks and request-level correlation IDs.
- Add persistence for conversation sessions and audit metadata.
- Add backend contract tests around streaming error states.

## Repository Structure

```text
nextgen-ai-starter/
|-- ai-backend/
|-- ai-frontend/
|-- deploy/
|-- docs/
`-- README.md
```

## License

MIT

## Enterprise Readiness

This repository now includes contribution guidelines, a security policy, operational runbook notes, PR review gates, and automated readiness checks. See [docs/ENTERPRISE_READINESS.md](docs/ENTERPRISE_READINESS.md) and [docs/OPERATIONS.md](docs/OPERATIONS.md).
