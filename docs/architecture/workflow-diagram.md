# Workflow diagram

```mermaid
stateDiagram-v2
    [*] --> CREATED
    CREATED --> RESEARCHING
    RESEARCHING --> SCRIPTING: research and policy checks pass
    SCRIPTING --> VISUALS: script accepted
    VISUALS --> VIDEO: visual assets ready
    VIDEO --> VALIDATING: rendered or uploaded video ready
    VALIDATING --> WAITING_APPROVAL: validation PASS and copyright risk not HIGH
    VALIDATING --> FAILED: validation FAIL
    WAITING_APPROVAL --> PUBLISHING: human decision APPROVED
    WAITING_APPROVAL --> REJECTED: human decision REJECTED
    PUBLISHING --> PUBLISHED: platform confirms delivery
    PUBLISHING --> FAILED: non-retryable error or retries exhausted
    PUBLISHED --> ANALYSING
    ANALYSING --> DONE

    RESEARCHING --> FAILED: research/compliance failure
    SCRIPTING --> FAILED: unrecoverable generation failure
    VISUALS --> FAILED: unrecoverable generation failure
    VIDEO --> PAUSED_FOR_APPROVAL: manual clip required
    PAUSED_FOR_APPROVAL --> VIDEO: clip uploaded
    PAUSED_FOR_APPROVAL --> CANCELLED: cancelled
    WAITING_APPROVAL --> CANCELLED: cancelled
    REJECTED --> SCRIPTING: reviewer requests script changes
    REJECTED --> VISUALS: reviewer requests visual changes
    REJECTED --> VIDEO: reviewer requests video changes

    FAILED --> RETRY: retry policy permits another attempt
    RETRY --> RESEARCHING: failed research step
    RETRY --> SCRIPTING: failed script step
    RETRY --> VISUALS: failed visual step
    RETRY --> VIDEO: failed video step
    RETRY --> VALIDATING: failed validation step
    RETRY --> PUBLISHING: transient publishing failure
    RETRY --> FAILED: attempts exhausted

    DONE --> [*]
    CANCELLED --> [*]
```

## Transition rules

- Every transition is persisted with the initiating event, timestamp, and
  expected prior state; stale or duplicate commands do not advance state.
- The workflow saves a checkpoint after each completed step and dispatches
  the next command only after persistence succeeds.
- `FAILED` is retryable only under the step's retry policy (maximum three
  attempts with exponential backoff). Permanent failures remain failed.
- `WAITING_APPROVAL` creates one pending approval and notification. Only an
  authorized human decision can leave this state; timeout raises a reminder,
  not an implicit approval.
- `REJECTED` requires a reviewer comment and a requested return stage. It
  never dispatches publishing.
- `PUBLISHING` is guarded again at execution time by validation, copyright,
  approval, and idempotency checks.
