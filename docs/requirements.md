# Requirements Specification: Android Hermes Agent

**Date:** 2026-07-10  
**Project name:** `android-hermes-agent`  
**Audience:** coding agent / engineering implementer  
**Language requirement:** All code, comments, documentation, examples, package names, API names, and public-facing text must be written in English.  
**Intended quality level:** Open-source-ready, maintainable, security-conscious, Android-platform-realistic.

---

## 1. Executive Summary

Android Hermes Agent is a proposed open-source Android-native AI agent platform inspired by Hermes/OpenClaw concepts. The system should provide a trustworthy device-resident control plane for user-approved actions, local context access, hybrid local/cloud reasoning, and auditable automation.

The MVP must respect modern Android sandbox, permission, and policy boundaries. It must explicitly avoid misleading claims about unrestricted system control. The core value is not "root-like control" but a well-designed orchestration layer over legitimate Android surfaces.

---

## 2. Core Vision

Build an Android agent platform with strict separation between:

- **agent core**: planning, tool routing, policy checks, audit events, state;
- **Android capability adapters**: notifications, intents, shares, widgets, file/document access, media capture, speech, optional accessibility-guided tasks;
- **model runtime adapters**: local inference, remote inference, or hybrid;
- **user trust surfaces**: onboarding, permission center, action approvals, logs, kill switch.

The implementation must be built as if it may become a serious open-source infrastructure component for mobile agent workflows.

---

## 3. Primary Goal

Build a working MVP that demonstrates this safe roundtrip:

```text
User or external caller
        |
        | Authenticated local request / in-app action
        v
Policy gate + agent core
        |
        | Explicitly permitted Android capability adapter
        v
Android system or first-party app integration surface
```

The MVP must prove that a user can invoke a small set of safe actions, inspect what happened, revoke permissions, and continue using the app offline.

---

## 4. Non-Goals

Explicit non-goals for v1:

1. Do not promise arbitrary full-phone control.
2. Do not bypass Android sandbox or OEM security controls.
3. Do not expose an unauthenticated LAN or internet-facing control endpoint.
4. Do not automate banking, password-manager, or other high-risk apps by default.
5. Do not require root, custom ROMs, or enterprise ownership enrollment for the consumer MVP.
6. Do not build plugin execution from untrusted third-party code in v1.

---

## 5. Architecture

Separate the system into explicit layers:

```text
UI surfaces (Compose screens, notifications, widgets, tiles)
    ↓
Application layer (use cases, policy, audit, session state)
    ↓
Core contracts (tool model, capability interfaces, approval model)
    ↓
Android adapter layer (permissions, services, intents, storage, speech, endpoint host)
    ↓
System / external targets (Android OS, selected apps, local or remote model providers)
```

### Layer responsibilities

- **UI surfaces**: onboarding, permission grants, settings, task feed, action approvals, logs.
- **Application layer**: intent parsing, workflow orchestration, approval gating, error handling.
- **Core contracts**: stable interfaces for tools, models, policies, audit records.
- **Android adapter layer**: all platform APIs, service lifecycles, storage, IPC, background execution.
- **External targets**: the only place where OEM/API quirks are handled.

The core must not directly depend on Compose UI classes or raw Android framework APIs where avoidable.

---

## 6. Protocol / Data Model

Define a stable internal action envelope before feature expansion.

```json
{
  "version": 1,
  "requestId": "uuid",
  "source": "app|widget|tile|share|notification|localhost",
  "timestamp": "ISO-8601",
  "actor": { "type": "user|local-client", "id": "string" },
  "intent": "summarize_notification|save_note|search_files|run_workflow",
  "args": {},
  "policy": { "approval": "required|not-required", "scope": ["notes", "media"] },
  "result": { "status": "success|denied|failed", "artifacts": [] }
}
```

Requirements:

- Version every persisted record and public/local API.
- Define approval semantics and replay protection.
- Define cancellation, timeout, and background continuation behavior.
- Define large-payload limits and attachment handling.

---

## 7. Security Requirements

Default posture: deny by default, allow explicitly.

Must include:

- local endpoint authentication with pairing or user-issued token;
- least-privilege capability grants;
- action approval flow for high-risk operations;
- encrypted-at-rest secrets handling using Android Keystore;
- redacted logs and structured audit events;
- localhost-only endpoint by default;
- rate limits, session expiry, and kill switch;
- no background microphone/camera/screen capture without active platform-compliant foreground disclosure.

Accessibility-powered automation, if included, must be opt-in, isolated, prominently disclosed, and disabled by default.

---

## 8. MVP Scope

Must include:

1. Android app shell with onboarding and permission center.
2. Core capability registry and policy gate.
3. Small safe toolset:
   - ingest shared text/files;
   - summarize and save notes locally;
   - inspect approved documents selected through SAF;
   - read and act on notifications in constrained ways;
   - local authenticated localhost endpoint for explicit user workflows.
4. Audit feed and action history.
5. Local-first state with optional remote model provider.
6. Tests and reproducible developer setup.
7. Documentation set.

May come later:

- accessibility-driven multi-step UI automation;
- Samsung Knox enterprise mode;
- IME/keyboard mode;
- cross-device sync;
- plugin marketplace;
- LAN control and remote relay.

---

## 9. Documentation Requirements

Required docs:

- `README.md`: positioning, quickstart, project status, warnings.
- `docs/architecture.md`: module boundaries and lifecycle.
- `docs/security.md`: threat model, permissions, policy risks.
- `docs/limitations.md`: platform constraints and non-goals.
- `docs/requirements.md`: this implementation brief.
- `docs/plans/2026-07-10-android-agent-implementation-plan.md`: detailed execution plan.

---

## 10. Testing and Acceptance Criteria

The planning phase is done when:

1. Planning docs are internally consistent.
2. Security and limitations are explicitly documented.
3. The implementation plan is detailed enough for lower-capability coding agents.
4. A repository exists with structured docs and future module placeholders.

The MVP implementation will be done when:

1. Gradle sync succeeds.
2. Static analysis and unit tests pass.
3. Instrumentation tests pass on at least Pixel emulator and one Samsung device.
4. The app can execute the approved MVP workflows.
5. Audit history and permission revocation work.
6. Unsafe defaults are not enabled.

Suggested future verification commands:

```bash
./gradlew ktlintCheck detekt testDebugUnitTest connectedDebugAndroidTest
```

---

## 11. Implementation Instructions for the Coding Agent

Prioritize:

1. Clear module boundaries and capability interfaces.
2. Restrictive security defaults.
3. Minimal but real Android integrations.
4. Testability with emulator-first workflows.
5. Accurate documentation of platform limitations.

Do not prioritize:

- flashy UI polish before trust/safety surfaces;
- broad app automation claims;
- cloud dependency for basic functionality;
- Samsung-specific enterprise features in the consumer MVP.

Success criterion:

A developer can clone the repository, understand the constraints, implement the planned modules incrementally, run tests, and validate a small but secure Android agent workflow.
