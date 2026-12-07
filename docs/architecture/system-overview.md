# System overview

## Purpose and scope

AI Video Factory is a modular platform for researching, producing, checking,
approving, and publishing short-form video. Human approval is a hard boundary:
the publishing adapters accept only projects with an `APPROVED` approval
record, a passing validation result, and no high-risk copyright check.

The diagrams describe the target architecture for `ai-video-factory`, using
Java 21, Spring Boot 3.5, Spring AI 1.0, PostgreSQL, Kafka, Redis, MinIO, and
the Next.js/TypeScript frontend. The existing repository is an early
single-module foundation; these diagrams are the intended modular-monolith
design, not a claim that every integration is already implemented.

## C4 context

```mermaid
flowchart LR
    creator[Creator / reviewer]
    owner[Channel owner]
    platform[YouTube and Instagram]
    ai[AI model providers]
    search[Search and trend sources]

    subgraph system["AI Video Factory"]
        web[Web dashboard]
        api[Platform API and workflow engine]
        creator -->|reviews, starts, configures| web
        owner -->|receives alerts| web
        web -->|HTTPS / WebSocket| api
    end

    api -->|research requests| search
    api -->|generation, embeddings, vision| ai
    api -->|approved content only| platform
    platform -->|publishing and analytics results| api
```

## C4 container view

```mermaid
flowchart TB
    browser[Browser / mobile]
    frontend[Next.js dashboard]
    app[Spring Boot modular monolith\nAPI + orchestration + agent runtime]
    postgres[(PostgreSQL\nsystem of record)]
    kafka[(Kafka\ncommands and events)]
    redis[(Redis\ncache, short-term memory,\nrate limits and dedupe)]
    minio[(MinIO\nassets and rendered video)]
    models[AI providers]
    social[YouTube / Instagram APIs]
    monitoring[Prometheus + Grafana]

    browser -->|HTTPS / STOMP| frontend
    frontend -->|REST / WebSocket| app
    app --> postgres
    app <--> kafka
    app <--> redis
    app --> minio
    app -->|provider adapters| models
    app -->|approval-gated publishing| social
    app -->|metrics| monitoring
    kafka -->|consumer lag / broker metrics| monitoring
```

## Runtime boundaries

- The Spring Boot application is deployed as one modular monolith initially;
  modules communicate through application ports and domain events, not direct
  infrastructure coupling.
- PostgreSQL is authoritative for workflows, approvals, credentials metadata,
  costs, assets, and analytics. Redis data is disposable or reconstructible.
- Kafka carries asynchronous commands/results and domain events. Consumers
  are idempotent and route exhausted messages to a dead-letter topic.
- MinIO stores binary assets; relational records retain object keys,
  checksums, ownership, and lifecycle metadata.
- External AI and social APIs are accessed only through provider adapters.
  Secrets come from environment-backed configuration or an external secret
  manager, never source control.
- Publishing is a separately guarded capability. No agent can bypass approval
  by directly calling a platform SDK.

## Trust and failure boundaries

Browser traffic is authenticated and authorized at the API boundary.
Provider credentials are encrypted at rest; outbound calls have timeouts,
quotas, and cost records. Untrusted model output is schema-validated and
fact/compliance checked before production continues. External API failures,
workflow retries, and DLQ replay are observable and auditable.
