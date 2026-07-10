# Android Hermes Agent Implementation Plan

> **For Hermes:** Use subagent-driven-development skill to implement this plan task-by-task.

**Goal:** Build an open-source, Android-native, safe-by-default AI agent MVP with auditable actions, explicit permission control, and a small, realistic capability set on modern Android.

**Architecture:** Use a layered Kotlin multi-module architecture with platform-agnostic core contracts, Android adapter modules, and Compose-based trust surfaces. Keep security, policy, and audit logic central so future integrations cannot bypass them.

**Tech Stack:** Kotlin, Gradle, AndroidX, Jetpack Compose, Room, DataStore, Hilt, WorkManager, kotlinx.serialization, JUnit, MockK, Turbine, Robolectric where useful, Android instrumentation tests.

---

## Planning Assumptions

- Minimum target: modern Android baseline oriented around Android 14+ behavior.
- Initial distribution target: GitHub releases/direct APK and developer builds; Google Play compatibility is desirable only for the constrained feature subset and is not assumed for advanced automation features.
- Code, docs, comments, APIs, and commit messages must be in English.
- UI screenshot/golden testing is not required in phase 1.
- Future implementation may be delegated to weaker coding agents; therefore, every step must be explicit.

## Definition of Done for MVP

- User can onboard, understand risks, and grant/revoke capabilities.
- User can ingest shared text or documents, run a safe action, and inspect audit history.
- User can enable a localhost-only endpoint and pair a client securely, while same-device companion integrations prefer Binder/AIDL.
- Notifications and storage workflows function within approved scopes.
- Unit and instrumentation tests cover core policy, endpoint auth, storage adapters, and critical happy/failure paths.

---

### Task 1: Create the Gradle multi-module Android project skeleton

**Objective:** Establish the repository as a real Android/Kotlin workspace with explicit modules and baseline build logic.

**Files:**
- Create: `settings.gradle.kts`
- Create: `build.gradle.kts`
- Create: `gradle/libs.versions.toml`
- Create: `gradle.properties`
- Create: `app/build.gradle.kts`
- Create: `core/core-model/build.gradle.kts`
- Create: `core/core-policy/build.gradle.kts`
- Create: `core/core-agent/build.gradle.kts`
- Create: `platform-android/storage/build.gradle.kts`
- Create: `platform-android/notifications/build.gradle.kts`
- Create: `platform-android/endpoint/build.gradle.kts`
- Create: `platform-android/speech/build.gradle.kts`
- Create: `testing/build.gradle.kts`
- Create: `.gitignore`

**Step 1: Write failing structural verification test**

Create a lightweight repo verification script or Gradle convention test that asserts all planned modules are included in `settings.gradle.kts`.

**Step 2: Run test to verify failure**

Run: `python /tmp/hermes-verify-android-skeleton.py`
Expected: FAIL because Gradle files do not exist yet.

**Step 3: Write minimal implementation**

Add module declarations, version catalog, Android/Kotlin plugin setup, and baseline dependency placeholders.

**Step 4: Run test to verify pass**

Run: `python /tmp/hermes-verify-android-skeleton.py`
Expected: PASS

**Step 5: Commit**

```bash
git add .
git commit -m "build: initialize Android multi-module workspace"
```

---

### Task 2: Define the core action and audit data model

**Objective:** Create stable, versioned domain models that every future adapter must use.

**Files:**
- Create: `core/core-model/src/main/kotlin/.../ActionRequest.kt`
- Create: `core/core-model/src/main/kotlin/.../ActionResult.kt`
- Create: `core/core-model/src/main/kotlin/.../AuditEvent.kt`
- Create: `core/core-model/src/main/kotlin/.../CapabilityScope.kt`
- Create: `core/core-model/src/test/kotlin/...`

**Step 1: Write failing test**

Add tests covering serialization, enum stability, and required fields.

**Step 2: Run test to verify failure**

Run: `./gradlew :core:core-model:testDebugUnitTest`
Expected: FAIL

**Step 3: Write minimal implementation**

Implement data classes and serialization annotations.

**Step 4: Run test to verify pass**

Run: `./gradlew :core:core-model:testDebugUnitTest`
Expected: PASS

**Step 5: Commit**

```bash
git add .
git commit -m "feat: add core action and audit models"
```

---

### Task 3: Implement the risk tier and approval policy engine

**Objective:** Centralize permission and approval logic so no adapter can act without policy evaluation.

**Files:**
- Create: `core/core-policy/src/main/kotlin/.../RiskTier.kt`
- Create: `core/core-policy/src/main/kotlin/.../ApprovalPolicy.kt`
- Create: `core/core-policy/src/main/kotlin/.../CapabilityPolicyEngine.kt`
- Create: `core/core-policy/src/test/kotlin/...`

**Step 1: Write failing tests**

Cover low/medium/high-risk actions, revoked scopes, expired grants, and localhost-client scope checks.

**Step 2: Run test to verify failure**

Run: `./gradlew :core:core-policy:testDebugUnitTest`
Expected: FAIL

**Step 3: Write minimal implementation**

Implement deterministic policy evaluation returning allow/deny/require-approval decisions.

**Step 4: Run test to verify pass**

Run: `./gradlew :core:core-policy:testDebugUnitTest`
Expected: PASS

**Step 5: Commit**

```bash
git add .
git commit -m "feat: add capability policy engine"
```

---

### Task 4: Build the core agent orchestration interface

**Objective:** Define how the app accepts an action request, checks policy, calls an adapter, and records an audit result.

**Files:**
- Create: `core/core-agent/src/main/kotlin/.../AgentOrchestrator.kt`
- Create: `core/core-agent/src/main/kotlin/.../CapabilityHandler.kt`
- Create: `core/core-agent/src/main/kotlin/.../ExecutionContext.kt`
- Create: `core/core-agent/src/test/kotlin/...`

**Step 1: Write failing tests**

Cover success, denial, approval-required, adapter error, timeout, and audit persistence callback.

**Step 2: Run test to verify failure**

Run: `./gradlew :core:core-agent:testDebugUnitTest`
Expected: FAIL

**Step 3: Write minimal implementation**

Implement orchestration using injected policy and handler interfaces.

**Step 4: Run test to verify pass**

Run: `./gradlew :core:core-agent:testDebugUnitTest`
Expected: PASS

**Step 5: Commit**

```bash
git add .
git commit -m "feat: add agent orchestrator core"
```

---

### Task 5: Create local persistence for settings, grants, clients, and audit history

**Objective:** Establish local-first state management.

**Files:**
- Create: `app/src/main/.../data/db/*`
- Create: `app/src/main/.../data/store/*`
- Create: `app/src/test/...`
- Create: `app/src/androidTest/...`

**Step 1: Write failing tests**

Add tests for CRUD on grants, paired clients, audit history ordering, and settings defaults.

**Step 2: Run tests to verify failure**

Run: `./gradlew :app:testDebugUnitTest`
Expected: FAIL

**Step 3: Write minimal implementation**

Use Room for structured entities and DataStore for app settings.

**Step 4: Run tests to verify pass**

Run: `./gradlew :app:testDebugUnitTest`
Expected: PASS

**Step 5: Commit**

```bash
git add .
git commit -m "feat: add local persistence for agent state"
```

---

### Task 6: Build onboarding and trust declaration flows

**Objective:** Make risk, limitations, and capability grants explicit from first launch.

**Files:**
- Create: `app/src/main/.../ui/onboarding/*`
- Create: `app/src/main/.../ui/components/*`
- Create: `app/src/androidTest/...`

**Step 1: Write failing tests**

Add instrumentation tests for onboarding progression, disclaimer acknowledgement, and grant summary visibility.

**Step 2: Run test to verify failure**

Run: `./gradlew :app:connectedDebugAndroidTest`
Expected: FAIL

**Step 3: Write minimal implementation**

Implement Compose onboarding screens with concise capability explanations and a kill-switch explanation.

**Step 4: Run test to verify pass**

Run: `./gradlew :app:connectedDebugAndroidTest`
Expected: PASS for targeted onboarding tests

**Step 5: Commit**

```bash
git add .
git commit -m "feat: add onboarding and trust declaration flow"
```

---

### Task 7: Implement the permission center and revocation UX

**Objective:** Provide one place to inspect and revoke all app capabilities and paired clients.

**Files:**
- Create: `app/src/main/.../ui/permissions/*`
- Modify: `app/src/main/.../navigation/*`
- Test: `app/src/androidTest/...`

**Step 1: Write failing tests**

Cover rendering of granted capabilities, revocation confirmation, and paired-client deletion.

**Step 2: Run test to verify failure**

Run: `./gradlew :app:connectedDebugAndroidTest`
Expected: FAIL

**Step 3: Write minimal implementation**

Implement screens and view models backed by local state.

**Step 4: Run test to verify pass**

Run: `./gradlew :app:connectedDebugAndroidTest`
Expected: PASS for permission-center tests

**Step 5: Commit**

```bash
git add .
git commit -m "feat: add permission center and revocation UI"
```

---

### Task 8: Implement SAF-based document ingestion

**Objective:** Support realistic, policy-compliant file access.

**Files:**
- Create: `platform-android/storage/src/main/kotlin/.../SafDocumentPickerAdapter.kt`
- Create: `platform-android/storage/src/main/kotlin/.../DocumentReader.kt`
- Create: `platform-android/storage/src/test/...`
- Create: `platform-android/storage/src/androidTest/...`

**Step 1: Write failing tests**

Cover URI permission persistence, supported mime type filtering, read failures, and bounded file size handling.

**Step 2: Run test to verify failure**

Run: `./gradlew :platform-android:storage:testDebugUnitTest :platform-android:storage:connectedDebugAndroidTest`
Expected: FAIL

**Step 3: Write minimal implementation**

Implement SAF read flow and adapter-to-core mapping.

**Step 4: Run test to verify pass**

Run: `./gradlew :platform-android:storage:testDebugUnitTest :platform-android:storage:connectedDebugAndroidTest`
Expected: PASS

**Step 5: Commit**

```bash
git add .
git commit -m "feat: add SAF document ingestion adapter"
```

---

### Task 9: Implement share-sheet text/file ingestion

**Objective:** Allow users to send content into the agent from other apps using stable Android surfaces.

**Files:**
- Modify/Create: `app/src/main/AndroidManifest.xml`
- Create: `app/src/main/.../share/*`
- Create: tests under `app/src/androidTest/...`

**Step 1: Write failing tests**

Cover SEND and SEND_MULTIPLE flows, unsupported content, and handoff into core request creation.

**Step 2: Run test to verify failure**

Run: `./gradlew :app:testDebugUnitTest :app:connectedDebugAndroidTest`
Expected: FAIL

**Step 3: Write minimal implementation**

Add intent filters and ingestion handling.

**Step 4: Run test to verify pass**

Run: `./gradlew :app:testDebugUnitTest :app:connectedDebugAndroidTest`
Expected: PASS

**Step 5: Commit**

```bash
git add .
git commit -m "feat: add share sheet ingestion"
```

---

### Task 10: Implement constrained notification listener support

**Objective:** Integrate with one of Android's most useful agent entry points while staying within explicit scope.

**Files:**
- Create: `platform-android/notifications/src/main/kotlin/.../AgentNotificationListenerService.kt`
- Create: `platform-android/notifications/src/main/kotlin/.../NotificationActionMapper.kt`
- Create: unit/instrumentation tests

**Step 1: Write failing tests**

Cover notification parsing, allowlisted package filtering, redaction rules, and disabled-permission behavior.

**Step 2: Run test to verify failure**

Run: `./gradlew :platform-android:notifications:testDebugUnitTest :platform-android:notifications:connectedDebugAndroidTest`
Expected: FAIL

**Step 3: Write minimal implementation**

Implement listener service, filters, and request mapping.

**Step 4: Run test to verify pass**

Run: `./gradlew :platform-android:notifications:testDebugUnitTest :platform-android:notifications:connectedDebugAndroidTest`
Expected: PASS

**Step 5: Commit**

```bash
git add .
git commit -m "feat: add constrained notification listener integration"
```

---

### Task 11: Create the localhost-only endpoint host

**Objective:** Provide a safe programmable interface for explicit local clients, with Binder/AIDL preferred for trusted same-device Android companions and localhost reserved for explicit local integrations.

**Files:**
- Create: `platform-android/endpoint/src/main/kotlin/.../LocalEndpointService.kt`
- Create: `platform-android/endpoint/src/main/kotlin/.../PairingManager.kt`
- Create: `platform-android/endpoint/src/main/kotlin/.../AuthInterceptor.kt`
- Create: `platform-android/endpoint/src/test/...`
- Create: `platform-android/endpoint/src/androidTest/...`

**Step 1: Write failing tests**

Cover disabled-by-default state, localhost binding, token pairing, expired token rejection, replay resistance, and unauthorized access denial.

**Step 2: Run test to verify failure**

Run: `./gradlew :platform-android:endpoint:testDebugUnitTest :platform-android:endpoint:connectedDebugAndroidTest`
Expected: FAIL

**Step 3: Write minimal implementation**

Implement a simple local endpoint, authentication layer, and paired-client persistence.

**Step 4: Run test to verify pass**

Run: `./gradlew :platform-android:endpoint:testDebugUnitTest :platform-android:endpoint:connectedDebugAndroidTest`
Expected: PASS

**Step 5: Commit**

```bash
git add .
git commit -m "feat: add authenticated localhost endpoint"
```

---

### Task 12: Implement audit feed and action-detail UI

**Objective:** Make every meaningful action inspectable.

**Files:**
- Create: `app/src/main/.../ui/audit/*`
- Create: `app/src/androidTest/...`

**Step 1: Write failing tests**

Cover event ordering, detail rendering, sensitive data redaction, and empty-state behavior.

**Step 2: Run test to verify failure**

Run: `./gradlew :app:connectedDebugAndroidTest`
Expected: FAIL

**Step 3: Write minimal implementation**

Implement feed, filters, and event detail screen.

**Step 4: Run test to verify pass**

Run: `./gradlew :app:connectedDebugAndroidTest`
Expected: PASS for audit tests

**Step 5: Commit**

```bash
git add .
git commit -m "feat: add audit history screens"
```

---

### Task 13: Add basic speech input/output adapters

**Objective:** Support hands-free invocation paths without over-committing to continuous assistants.

**Files:**
- Create: `platform-android/speech/src/main/kotlin/...`
- Create: tests under speech module

**Step 1: Write failing tests**

Cover capability availability detection, error mapping, and request conversion.

**Step 2: Run test to verify failure**

Run: `./gradlew :platform-android:speech:testDebugUnitTest`
Expected: FAIL

**Step 3: Write minimal implementation**

Add adapters for one-shot speech input/output hooks that feed into the existing action model.

**Step 4: Run test to verify pass**

Run: `./gradlew :platform-android:speech:testDebugUnitTest`
Expected: PASS

**Step 5: Commit**

```bash
git add .
git commit -m "feat: add speech adapters"
```

---

### Task 14: Add widgets, quick settings tile, and shortcut entry points

**Objective:** Expose low-friction, platform-native entry points.

**Files:**
- Create: `app/src/main/.../widget/*`
- Create: `app/src/main/.../tile/*`
- Create: `app/src/main/.../shortcuts/*`
- Create: related tests

**Step 1: Write failing tests**

Cover entry-point registration and correct request construction from each surface.

**Step 2: Run test to verify failure**

Run: `./gradlew :app:testDebugUnitTest :app:connectedDebugAndroidTest`
Expected: FAIL

**Step 3: Write minimal implementation**

Implement simple launch surfaces for safe actions.

**Step 4: Run test to verify pass**

Run: `./gradlew :app:testDebugUnitTest :app:connectedDebugAndroidTest`
Expected: PASS

**Step 5: Commit**

```bash
git add .
git commit -m "feat: add widget tile and shortcut entry points"
```

---

### Task 15: Integrate optional remote model provider abstraction

**Objective:** Enable useful summarization/classification without coupling the app to one provider.

**Files:**
- Create: `core/core-agent/src/main/kotlin/.../ModelRuntime.kt`
- Create: `app/src/main/.../model/*`
- Create: relevant tests

**Step 1: Write failing tests**

Cover provider selection, offline fallback messaging, timeout handling, and result normalization.

**Step 2: Run test to verify failure**

Run: `./gradlew :core:core-agent:testDebugUnitTest :app:testDebugUnitTest`
Expected: FAIL

**Step 3: Write minimal implementation**

Add provider interface and one simple remote adapter; keep local model integration out of critical path.

**Step 4: Run test to verify pass**

Run: `./gradlew :core:core-agent:testDebugUnitTest :app:testDebugUnitTest`
Expected: PASS

**Step 5: Commit**

```bash
git add .
git commit -m "feat: add pluggable model runtime abstraction"
```

---

### Task 16: Add background job handling with explicit limits

**Objective:** Support deferred work safely under Android background constraints.

**Files:**
- Create: `app/src/main/.../work/*`
- Create: tests for WorkManager integration and cancellation

**Step 1: Write failing tests**

Cover queued job persistence, cancellation, battery-policy messaging, and retry behavior.

**Step 2: Run test to verify failure**

Run: `./gradlew :app:testDebugUnitTest`
Expected: FAIL

**Step 3: Write minimal implementation**

Use WorkManager for deferred jobs and foreground services only when justified.

**Step 4: Run test to verify pass**

Run: `./gradlew :app:testDebugUnitTest`
Expected: PASS

**Step 5: Commit**

```bash
git add .
git commit -m "feat: add constrained background job handling"
```

---

### Task 17: Write platform-policy and security docs for implementers and users

**Objective:** Prevent future contributors from building misleading or unsafe features.

**Files:**
- Create/Modify: `README.md`
- Create/Modify: `docs/security.md`
- Create/Modify: `docs/limitations.md`
- Create: `docs/contributing.md`
- Create: `docs/adrs/0001-module-boundaries.md`
- Create: `docs/adrs/0002-endpoint-security-defaults.md`

**Step 1: Write failing verification**

Add a doc-check script that asserts the presence of required safety sections.

**Step 2: Run verification to verify failure**

Run: `python /tmp/hermes-verify-android-docs.py`
Expected: FAIL

**Step 3: Write minimal implementation**

Add docs and ADRs with concrete rules and non-goals.

**Step 4: Run verification to verify pass**

Run: `python /tmp/hermes-verify-android-docs.py`
Expected: PASS

**Step 5: Commit**

```bash
git add .
git commit -m "docs: add architecture and security ADRs"
```

---

### Task 18: Build the MVP integration test lane

**Objective:** Prove the end-to-end safe workflow on representative devices.

**Files:**
- Create: `testing/src/...`
- Create: emulator/device matrix docs under `docs/testing.md`
- Modify: Gradle test wiring as needed

**Step 1: Write failing tests**

Add end-to-end instrumentation tests for:
- onboarding -> permission center;
- share text -> action request -> audit log;
- document pick -> summarize -> audit log;
- endpoint pairing -> authorized request -> audit log;
- notification event -> constrained action mapping.

**Step 2: Run test to verify failure**

Run: `./gradlew connectedDebugAndroidTest`
Expected: FAIL

**Step 3: Write minimal implementation**

Add shared test harnesses, fakes, and emulator instructions.

**Step 4: Run test to verify pass**

Run: `./gradlew connectedDebugAndroidTest`
Expected: PASS on supported emulator/device matrix

**Step 5: Commit**

```bash
git add .
git commit -m "test: add MVP end-to-end instrumentation coverage"
```

---

## Recommended Test Matrix

### Unit tests
- serialization/data-model stability;
- policy engine decisions;
- orchestrator control flow;
- auth token parsing and expiry;
- model runtime abstraction;
- redaction utilities.

### Instrumentation tests
- onboarding and permission flows;
- SAF/document access;
- notification permission states;
- localhost endpoint enable/disable behavior;
- audit-feed rendering and action detail;
- widget/tile/shortcut request creation.

### Contract/security tests
- only localhost binds;
- unauthorized endpoint calls denied;
- revoked capability grants deny action;
- audit log redaction preserved;
- expired approval rejected;
- package-visibility-denied paths fail safely;
- persisted SAF access survives reboot and force-stop recovery where supported.

### Device coverage
- Pixel emulator, latest stable system image;
- Samsung physical device on supported One UI / Android version;
- force-stop, reboot, doze, and battery-optimized vs exempted scenarios must be exercised explicitly;
- at least one mid-tier device for thermal/background sanity.

### Not required in phase 1
- screenshot/golden UI tests;
- broad cross-OEM automation certification;
- enterprise policy APIs.

---

## Phase Summary

### Phase 0: Planning and scaffold
Tasks 1-4

### Phase 1: Trust and state foundations
Tasks 5-7

### Phase 2: Safe Android capabilities
Tasks 8-14

### Phase 3: Model/runtime and deferred work
Tasks 15-16

### Phase 4: Documentation and integration hardening
Tasks 17-18

---

## Execution Notes for Delegated Coding Agents

- Always implement one task at a time.
- Do not edit files outside the task scope unless the task explicitly requires it.
- Run the listed test command before and after implementation.
- If Android API uncertainty appears, document the blocker and reduce scope instead of inventing behavior.
- Never silently add insecure defaults to "make tests pass".
