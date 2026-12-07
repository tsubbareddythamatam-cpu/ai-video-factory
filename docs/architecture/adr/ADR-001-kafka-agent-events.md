# ADR-001: Kafka for agent events

- **Status:** Accepted
- **Date:** 2026-12-07

## Context

Workflow steps and agent executions can take longer than an HTTP request and
must survive process restarts. Multiple consumers need to react to lifecycle,
content, cost, publishing, and analytics events without synchronous coupling.

## Decision

Use Kafka for workflow commands and asynchronous domain events. Define
versioned, CloudEvents-style envelopes with an event ID, event type,
workflow/project correlation, timestamp, and payload. Consumers are
idempotent, retry transient failures with bounded backoff, and route exhausted
messages to per-topic DLQs. PostgreSQL remains the source of truth; events do
not replace aggregate persistence.

## Consequences

- Producers and consumers can scale independently and failures are buffered.
- Event schemas, compatibility, retention, observability, and DLQ operations
  must be maintained.
- Delivery is treated as at-least-once; handlers must deduplicate and use
  database transactions/outbox-style publication where consistency requires
  it.
- Kafka is an operational dependency; local development may use a
  single-node KRaft broker, but production requires a resilient deployment.

## Alternatives considered

- Synchronous in-process calls: simpler, but insufficient for long-running
  steps, independent retries, and durable fan-out.
- Redis Pub/Sub: low operational overhead, but does not provide the required
  durable event log and replay behavior.
