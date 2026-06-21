# Portfolio Brief: NextGen AI Starter

## Resume Bullets

- Built a Spring Boot 3 + Vue 3 AI chat starter with OpenAI-compatible provider configuration and real SSE streaming output.
- Split backend responsibilities across common contracts, provider integration, and web API modules for maintainable extension.
- Implemented a production-minded chat UI with streaming state, stop generation, multi-turn context, errors, and secret-safe local configuration.

## What This Proves

- Java backend modularization with Spring Boot.
- Streaming AI integration using WebFlux/SSE and frontend stream parsing.
- Provider abstraction for OpenAI-compatible services such as DashScope or self-hosted gateways.

## Verification

```bash
cd ai-backend
mvn -B -DskipTests package

cd ../ai-frontend
npm ci
npm run build
```

## Interview Talking Points

- Why SSE is a good fit for LLM token streaming.
- How provider config is isolated from web controllers.
- How frontend cancellation and multi-turn context affect UX.
