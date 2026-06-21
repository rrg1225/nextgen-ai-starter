# Enterprise Architecture

## Enterprise Positioning

NextGen AI Starter is an enterprise-ready starting point for streaming AI applications. It demonstrates how to separate provider configuration, streaming orchestration, API contracts, and frontend state so teams can evolve from a starter into an internal AI platform.

## Architecture Boundaries

- **Frontend**: Vue 3 chat UI with streaming state, cancellation, error handling, and conversation context.
- **Web API**: Spring Boot `starter-web` module exposing chat endpoints.
- **Core service**: `starter-core` provider configuration and streaming chat orchestration.
- **Shared contracts**: `starter-common` request/response model boundaries.
- **Provider boundary**: OpenAI-compatible configuration for OpenAI, DashScope, or self-hosted gateways.

## Enterprise Extension Path

1. Add authentication, user-level quotas, and tenant-level model configuration.
2. Add conversation persistence with retention policies and redaction controls.
3. Add provider routing, fallback, and budget-aware model selection.
4. Add prompt template versioning and evaluation gates before template rollout.
5. Add OpenTelemetry for request, provider latency, token usage, cancellation, and error tracing.

## SLO and Observability

- **Availability target**: 99.9% for internal AI assistant workloads.
- **Latency target**: first token under 1.5 seconds for common providers.
- **Reliability target**: stream cancellation must free backend resources.
- **Core dashboards**: request count, first-token latency, completion latency, provider error rate, token usage, cancellation rate.

## Security Model

- API keys live outside Git in `.env` or `application-dev.yml`.
- Provider config is isolated from controllers.
- Future enterprise mode should add prompt injection controls, content filters, audit logs, and per-user rate limits.

## Interview-Level Design Rationale

The modular backend matters because provider logic changes faster than API contracts. Separating common models, core provider services, and web controllers keeps the system extensible without rewriting the product surface.
