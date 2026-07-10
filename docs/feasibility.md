# Feasibility Summary

## Overall Verdict

An open-source Android-native AI agent is feasible if the product is framed as a **safe orchestration layer over legitimate Android surfaces**, not as unrestricted system control.

## Deployment Tracks

| Track | Verdict | Why |
| --- | --- | --- |
| Consumer direct APK / GitHub release | Green | Most useful Android surfaces are available with explicit consent and realistic scope. |
| F-Droid style privacy-oriented distribution | Green | Good fit for local-first, experimental, and policy-sensitive optional features. |
| Google Play consumer distribution | Yellow | Achievable for a constrained feature set, but Accessibility, overlays, SMS/call-log, and aggressive automation are policy risks. |
| Samsung Knox / enterprise managed deployment | Green | Stronger control and policy surfaces exist, but only with managed/licensed enterprise enrollment. |
| Consumer “full phone control” vision | Red | Not realistic without root/system privileges and would violate platform/policy boundaries. |

## Best v1 Capability Set

- chat / request execution surface;
- onboarding + permission center;
- share-sheet ingestion;
- SAF-based document access;
- MediaStore-managed media workflows;
- notification listener;
- audit trail;
- authenticated localhost endpoint;
- optional same-device Binder/AIDL companion-app integration;
- WorkManager-based deferred tasks;
- optional remote model provider abstraction.

## Features to Delay

- accessibility-driven cross-app automation;
- IME/keyboard mode;
- LAN or internet-exposed control endpoints;
- Samsung Knox enterprise controls;
- strong local on-device LLM runtime assumptions;
- broad package discovery or whole-device indexing.

## Design Rules

1. Default deny.
2. Explicit and revocable consent.
3. Audit every meaningful action.
4. Prefer URI/capability handles over raw paths.
5. Prefer event-driven triggers over “always-on agent brain” assumptions.
6. Treat Samsung as a test matrix priority, not as a separate magical platform.
