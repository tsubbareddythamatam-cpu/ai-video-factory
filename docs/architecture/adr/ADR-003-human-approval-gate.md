# ADR-003: Human approval is mandatory before publishing

- **Status:** Accepted
- **Date:** 2026-12-07

## Context

Generated media, metadata, copyright assessments, and platform policy
interpretations can be wrong. Unreviewed publication creates reputational,
legal, and platform-policy risk. The system must make the human decision a
technical invariant rather than a dashboard convention.

## Decision

After validation and copyright checks pass, a workflow enters
`WAITING_APPROVAL` and creates a `PENDING` approval with preview metadata. An
authorized human explicitly approves or rejects it. Publishing use cases
re-read and enforce all of the following immediately before the external call:

1. The project has an `APPROVED` approval record.
2. The latest validation result is `PASS`.
3. No applicable copyright check has `HIGH` risk.
4. The operation has not already succeeded for its idempotency key.

Every decision records actor, timestamp, comment, and audit event. Timeout
produces a reminder only; it never approves automatically.

## Consequences

- No scheduled or automated path can publish without a durable human decision.
- Publishing availability depends on an authorized reviewer completing the
  queue.
- Approval state must be checked at the publishing boundary, not trusted from
  a prior UI read or workflow event alone.
- The approval service and publishing adapters require tests for missing,
  pending, rejected, and approved decisions, including retry/idempotency.

## Alternatives considered

- Automatic publish after validation: rejected because model-based checks
  cannot substitute for explicit human authorization.
- Time-based auto-approval: rejected because silence is not consent.
