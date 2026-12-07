# YouTube

Foundation for the content-factory platform: Java 21, Spring Boot 3.5, a Maven modular monolith, PostgreSQL/Flyway, Kafka, Redis, and local Prometheus/Grafana infrastructure. Maven modules are `common`, `auth`, `workflow`, `agent`, `provider`, `upload`, `analytics`, `dashboard`, and the `app` composition root. The legacy checkpoint workflow and approval API are retained as an early implementation.

The YouTube content platform is under active development. Provider API integrations, the complete agent/workflow runtime, asset APIs, dashboard, and publishing services are not production implementations yet. Publishing is disabled.

## Build and run

Requires JDK 21+ and Maven 3.9+:

```text
mvn -pl app -am clean verify
docker compose -f infra/compose.yaml up -d
java -jar app/target/app-0.1.0-SNAPSHOT.jar
```

Set environment variables from `.env.example` before running. Never commit a populated `.env` file or use development credentials outside local development.

## Phase 1 approval and copyright gates

The REST API exposes an authenticated approval queue and an append-only copyright-check record:

```text
GET  /api/v1/approvals
POST /api/v1/videos/{videoProjectId}/copyright-checks
GET  /api/v1/videos/{videoProjectId}/copyright-checks/latest
POST /api/v1/videos/{videoProjectId}/approvals
POST /api/v1/approvals/{approvalId}/decision
```

Use HTTP Basic credentials from `APPROVAL_API_USERNAME` and `APPROVAL_API_PASSWORD`; the configured defaults are for local development only and must be replaced before deployment. Health checks are public; other HTTP endpoints require authentication.

An approval request is accepted only for a `ready` video with a latest copyright record of `CLEARED`. Approval rechecks the latest copyright record and records the authenticated username and decision. Reusing an idempotency key returns the original request; a video can have only one pending approval. Workflow state moves to `awaiting_approval`, then `approved` or `rejected`. This starter still has no upload route, so approval cannot publish a video.

**Important:** copyright status is currently a reviewer-entered attestation, not an automated audio/fingerprint scan or legal determination. The approval and copyright API requires the database-backed Spring Boot application and Flyway migrations; the standalone demo workflow does not use this gate. No production OAuth/RBAC identity integration or approval timeout policy is configured.

## Run local infrastructure

Requires Docker Compose:

```text
docker compose -f infra/compose.yaml up -d
```

Services bind to localhost: PostgreSQL `5432`, Redis `6379`, Kafka `9092`, Prometheus `9090`, and Grafana `3000`. Development-only default database/Grafana passwords are in the compose file; override them with `DB_PASSWORD` and `GRAFANA_ADMIN_PASSWORD` for local work. Never use these defaults outside a disposable development machine.

Run the Spring Boot application with Java 21+ and Maven after building:

```text
java -jar app/target/app-0.1.0-SNAPSHOT.jar
```

Flyway applies the initial PostgreSQL schema at startup. Health and metrics endpoints are available at `/actuator/health` and `/actuator/prometheus`.

## Run a safe demo

```text
mvn -pl app -am test
```

The legacy standalone demo output is explicitly marked as placeholder content. Workflow state is saved to `content-workflow-checkpoint.json` after each stage, and the final JSON uses the requested output field names.

The complete feature roadmap and intended architecture are documented in `docs/architecture/`.

## Providers and boundaries

Implement `ContentProvider` and register it with Java `ServiceLoader` in `META-INF/services/org.subbu.workflow.ContentProvider`. Known providers are tried in the specified order (Gemini, GPT, Claude, Grok, DeepSeek, Qwen, Mistral, Llama, Phi, Ollama, local models), followed by custom providers and the explicit demo fallback. A failed provider triggers the next configured provider. No credentials or external provider integrations are included.

Publishing is intentionally disabled: the YouTube and Instagram agents run their preparation stages but cannot upload, and returned URLs remain empty. Video/audio rendering, live trend/source retrieval, independent fact verification, platform policy checks, measured quality scoring, analytics collection, cost reporting, and social-platform upload adapters require real integrations. The workflow records every stage, but output from a text provider is not proof that an external action or verification occurred. Do not treat generated research or compliance output as verified.
