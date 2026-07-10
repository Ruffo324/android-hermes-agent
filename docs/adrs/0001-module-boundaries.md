# ADR 0001: Module Boundaries

## Status
Accepted

## Decision
The project will separate core orchestration, policy, and Android adapter responsibilities into distinct Gradle modules.

## Rationale
This preserves testability, keeps Android framework details out of the core, and allows safe delegation of implementation work.
