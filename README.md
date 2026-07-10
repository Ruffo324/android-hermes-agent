# Android Hermes Agent

Open-source feasibility and implementation planning repository for a modern Android-native AI agent inspired by Hermes/OpenClaw concepts.

## Vision

Build a secure, Android-first agent platform that can:

- run local and hybrid AI workflows on modern Android devices;
- expose tightly controlled device capabilities through explicit user consent;
- integrate with Android surfaces such as notifications, shares, widgets, quick settings, and app-to-app intents;
- support offline-first operation with optional cloud augmentation;
- remain safe-by-default under Android 14/15 and OEM restrictions, including Samsung-specific behaviors.

## Current Status

This repository currently contains:

- a feasibility-oriented requirements specification;
- an initial architecture document;
- a security and platform constraints document;
- a detailed software development implementation plan suitable for delegation to weaker coding agents.

## Initial Repository Layout

```text
app/                    Android application shell (future)
core/                   platform-agnostic agent core (future)
platform-android/       Android adapters/services/integration layer (future)
testing/                shared test utilities (future)
docs/
  architecture.md
  feasibility.md
  limitations.md
  requirements.md
  security.md
  plans/
    2026-07-10-android-agent-implementation-plan.md
```

## Intended Tech Direction

- Kotlin
- Jetpack Compose
- AndroidX / WorkManager / Room
- Hilt
- kotlinx.serialization
- OkHttp + Retrofit or Ktor client/server components where justified
- optional local inference adapters behind clean interfaces

## Verification

This repo is planning-first. No runnable Android app exists yet.

For this phase, verify the planning artifacts via:

```bash
python /tmp/hermes-verify-android-agent-plan.py
```
