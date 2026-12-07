# Domain model

## Bounded contexts

| Context | Responsibility | Primary aggregates |
|---|---|---|
| Identity | Users, roles, login sessions, authorization, audit trail | `User`, `Role`, `AuditLog` |
| Workflow | Durable production state, step execution, retries, checkpoints, approval wait | `Workflow`, `WorkflowStep`, `Checkpoint`, `Approval` |
| Agents | Agent registry, execution history, short- and long-term memory | `Agent`, `AgentExecution`, `AgentMemory` |
| Providers | Provider capabilities, encrypted credentials, quotas, usage costs | `Provider`, `ProviderCredential`, `CostRecord` |
| Content | Video projects, scripts/scenes, assets, versions, copyright and experiments | `VideoProject`, `VideoScene`, `Asset`, `AssetVersion`, `CopyrightCheck`, `ABTest`, `ABTestVariant`, `ContentCalendarItem` |
| Publishing | Approved delivery to external platforms and delivery records | `PublishingRecord` (owned by Publishing), `VideoProject` reference |
| Analytics | Performance snapshots, alerts, notifications, derived learning | `AnalyticsSnapshot`, `Alert`, `Notification` |

`PublishingRecord` is required as a durable record of platform delivery even
though it is not included in the initial Stage 3 entity inventory. It records
the platform, external identifier, URL, status, idempotency key, and zero-cost
publishing operation.

## Aggregate boundaries

- `Workflow` owns ordered `WorkflowStep` state and references its project.
  A step result is committed before the next command is dispatched.
- `VideoProject` owns production metadata and references scenes and assets.
  Binary media remains in object storage, not in the aggregate/database.
- `Approval` is a separate aggregate so each decision can be authorized,
  audited, and transitioned atomically. Publishing checks the current approval
  state immediately before submission.
- `Agent` is the runtime registry entry; `AgentExecution` is immutable
  execution history. `AgentMemory` is partitioned by agent/channel/project as
  appropriate and is not authoritative workflow state.
- `ProviderCredential` is isolated from provider configuration and stores
  encrypted secret material. Plaintext secrets are never returned by APIs.
- `CostRecord` is append-only usage evidence. All monetary values use
  `BigDecimal` and a currency code.

## Domain events

Events use a versioned envelope containing `eventId`, `type`, `workflowId`,
`timestamp`, and `payload`. Event consumers deduplicate by `eventId`.

| Event | Producer | Typical consumers |
|---|---|---|
| `WorkflowStarted`, `WorkflowStepCompleted`, `WorkflowFailed` | Workflow | Orchestrator, dashboard, alerting |
| `AgentExecutionStarted`, `AgentExecutionCompleted`, `AgentExecutionFailed` | Agents | Workflow, metrics, dashboard |
| `ApprovalRequested`, `ApprovalDecided` | Workflow / Identity | Notification, workflow, audit |
| `AssetCreated`, `AssetDeleted` | Content / Upload | Workflow, dashboard, lifecycle worker |
| `CostRecorded`, `BudgetLimitReached` | Providers | Cost controls, workflow, alerting |
| `CopyrightRiskDetected`, `ValidationCompleted` | Content / Agents | Workflow guards |
| `PublishingRequested`, `PublishingCompleted`, `PublishingFailed` | Publishing | Workflow, notification, analytics |
| `AnalyticsSnapshotRecorded`, `AlertRaised` | Analytics | Learning, dashboard, notification |

Events are facts and are not edited after publication. Commands (for example
`RunWorkflowStep` or `PublishApprovedProject`) express intent and are handled
idempotently by their consumers.

## Key invariants

1. A workflow cannot enter `PUBLISHING` unless validation passed, copyright
   risk is not HIGH, and an approval for the project is `APPROVED`.
2. A project has at most one effective publishing operation per platform and
   idempotency key.
3. A step completion/checkpoint is durable before downstream work is
   dispatched.
4. Every billable provider call emits a `CostRecord`, including calls that
   later fail after billable usage was incurred.
5. Rejected approval decisions retain the decision maker, timestamp, comment,
   and audit entry; they are not overwritten by later requests.
6. External object references are accompanied by checksum and ownership
   metadata.
