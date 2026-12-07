# ADR-002: Hexagonal architecture in a modular monolith

- **Status:** Accepted
- **Date:** 2026-12-07

## Context

The platform integrates evolving AI providers, storage systems, social
platforms, and messaging infrastructure. Business rules such as workflow
transitions and approval preconditions must remain testable without those
systems. The initial team and deployment model favor one deployable
application over distributed services.

## Decision

Organize each business module into domain, application, infrastructure, and
API layers. Domain/application code defines rules and ports; infrastructure
implements adapters; API maps transport requests to use cases. Deploy as a
modular monolith with `app` as the composition root. Enforce module ownership
and use application ports or events for cross-module communication.

## Consequences

- Domain policies can be unit tested without Spring or external services.
- Provider and platform integrations can be replaced behind ports.
- Module boundaries must be enforced by review and tests; a monolith alone
  does not prevent unwanted dependencies.
- The design permits later extraction of modules, but does not require
  premature microservices or distributed transactions.

## Alternatives considered

- Layered monolith without module boundaries: initially easy, but allows
  business and infrastructure concerns to spread across the codebase.
- Microservices: stronger deployment isolation, but adds network, deployment,
  and consistency costs before independent scaling is demonstrated.
