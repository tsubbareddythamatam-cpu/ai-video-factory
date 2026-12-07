# Hexagonal modules

The application starts as a modular monolith. Each module owns its domain
model and exposes application ports; adapters translate HTTP, Kafka, storage,
and third-party APIs into those ports. Dependencies point inward. Shared
contracts live in `common`, not in another module's infrastructure package.

Each business module follows:

```text
<module>/
  domain/           aggregates, value objects, domain events, policies
  application/      use cases, service interfaces, input/output ports
  infrastructure/   JPA, Kafka, Redis, MinIO, provider and scheduler adapters
  api/              REST/WebSocket controllers and request/response DTOs
```

## Module responsibilities and ports

| Module | Domain/application ports | Infrastructure adapters | API surface |
|---|---|---|---|
| `common` | Shared identifiers, pagination, error/result contracts, event envelope, clock | Serialization and common configuration | Common response/error advice |
| `auth` | Identity, authorization, approval/audit access ports | Spring Security, OAuth2/JWT, Redis token/rate-limit stores, encrypted credential support | Login/callback, users/roles, approval and audit endpoints |
| `workflow` | Workflow state machine, step dispatch, idempotency, retry and checkpoint ports | JPA repositories, Kafka command publisher/consumer, scheduler | Workflow create/read/cancel/steps |
| `agent` | `Agent` contract, registry, executor, context and memory ports | Agent discovery, execution persistence, Redis memory, pgvector adapter, metrics | Agent registry, health, enable/disable, executions |
| `provider` | Capability selection, provider adapter, budget/quota/cost ports | Spring AI clients, OpenAI-compatible client, Redis quotas, encrypted credential store | Provider configuration/test, costs and budget status |
| `upload` | Asset/version lifecycle, checksum, virus-scan and storage ports | MinIO/S3 client, antivirus integration, backup adapter | Asset upload/read/delete and presigned URLs |
| `analytics` | Snapshot collection, profit and learning policies | YouTube/Instagram insights clients, JPA, scheduled jobs | Analytics summaries, learning rules |
| `dashboard` | Read models, notification and live-update ports | Query projections, STOMP broker integration, email/webhook senders | Dashboard queries, alerts, calendar, WebSocket feeds |
| `app` | Composition root only | Spring Boot configuration and module wiring | Application entry point |

The specified runtime module set is `common`, `auth`, `workflow`, `agent`,
`provider`, `upload`, `analytics`, `dashboard`, and `app`. `app` is the
composition root; it is not a domain module.

## Dependency rules

1. `domain` has no Spring, persistence, web, or vendor SDK dependency.
2. `application` depends on domain and declares ports; it does not depend on
   concrete infrastructure adapters.
3. `infrastructure` implements ports and may depend on framework/vendor
   libraries.
4. `api` invokes application use cases and maps transport DTOs. DTOs are
   records; entities are never serialized directly.
5. Cross-module calls use an exposed application port or an event/command
   contract. No module reaches into another module's repositories.
6. `common` contains stable technical primitives only; domain-specific rules
   remain in their owning module.
7. `app` wires adapters and scans `com.subba.videofactory`; no business logic
   belongs in the bootstrap class.

## Representative flow

`POST /api/workflows` enters through `workflow.api`, invokes a workflow
application use case, persists the aggregate through a workflow-owned
repository port, and emits a command through the Kafka adapter. Agent results
return through the workflow event port. At the approval boundary, the
dashboard/auth surface records an authorized `ApprovalDecided` event; the
workflow resumes only after that event is persisted. Publishing's application
use case re-reads all preconditions before invoking the platform adapter.
