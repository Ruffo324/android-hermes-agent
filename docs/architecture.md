# Architecture

## High-Level Design

The project should follow a layered, adapter-heavy architecture so that platform-specific Android concerns do not leak into the core orchestration model.

```text
:app (Android UI / dependency wiring)
  -> :feature-home
  -> :feature-onboarding
  -> :feature-permissions
  -> :feature-audit
  -> :feature-automation
  -> :feature-settings
  -> :core-model
  -> :core-policy
  -> :core-agent
  -> :platform-android-storage
  -> :platform-android-notifications
  -> :platform-android-endpoint
  -> :platform-android-speech
  -> :platform-android-accessibility (optional, gated)
  -> :testing
```

## Core Boundaries

### core-model
Stable data structures:
- action requests;
- action results;
- permission grants;
- audit events;
- model execution requests;
- paired-client records;
- persisted SAF/MediaStore resource handles.

### core-policy
Owns:
- capability allowlists;
- approval requirements;
- risk tiers;
- endpoint authorization rules;
- action timeout defaults;
- package-visibility and permission precondition checks.

### core-agent
Owns:
- orchestration;
- tool selection;
- workflow execution;
- cancellation;
- structured error mapping;
- audit emission.

### platform-android-* modules
One adapter module per concern:
- storage/document picker;
- notifications;
- local endpoint/service host;
- speech input/output;
- optional accessibility integration.

Android framework APIs should stay here behind interfaces.

## Endpoint Model

Preferred v1 endpoint model:
1. Binder/AIDL for trusted same-device Android companion apps.
2. localhost-only HTTP or WebSocket service for devtools, explicit local clients, or plugin compatibility.
3. disabled by default;
4. activated from settings by user;
5. first-use pairing token;
6. per-client scope and expiry;
7. visible active-session indicator.

Do not expose a public network listener by default.

## State Model

Use Room for structured local state:
- action history;
- approvals;
- paired clients;
- queued tasks;
- sync markers;
- persisted URI permissions / resource catalog metadata.

Use DataStore for settings/flags.
Use Android Keystore-backed encrypted storage for secrets.

## Storage Abstraction

Use three storage roots:
1. `privateAppData`;
2. `userGrantedDocuments` via SAF;
3. `sharedMedia` via MediaStore.

Prefer URI/capability-based handles over raw filesystem paths.

## Background Execution

Use:
- WorkManager for deferrable background jobs;
- foreground services only when required by platform rules and visibly disclosed;
- exact alarms only if a strong user-facing reason exists.

Avoid building product assumptions on unrestricted background execution or silent always-on loops.

## OEM Compatibility Layer

Abstract:
- battery-optimization education and settings deep links;
- re-registration/recovery after reboot or force-stop;
- Samsung-specific help flows for background reliability;
- hardware-backed keystore capability detection.

## Optional Local Model Support

Hide model runtimes behind interfaces so the app can support:
- remote provider adapters first;
- optional local inference later (e.g. llama.cpp/MediaPipe/ExecuTorch-style adapters);
- hybrid summarization/routing.

The core should not assume model size or on-device feasibility.
