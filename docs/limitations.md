# Limitations and Non-Goals

## Hard Constraints

- Android sandbox and scoped storage limit unrestricted file access.
- Background execution is heavily constrained and OEM-fragile.
- Accessibility automation is powerful but policy-sensitive and brittle.
- Samsung adds useful surfaces but also extra battery/process management behaviors.
- On-device LLM performance on phones varies significantly by model, thermals, and battery state.
- Package visibility is restricted on modern Android; broad installed-app discovery is not a safe default.
- Persisted URI/document access must be modeled explicitly; raw path assumptions will break.

## v1 Non-Goals

- no root-required features;
- no claim of universal app automation;
- no unauthenticated remote control;
- no full plugin marketplace;
- no `MANAGE_EXTERNAL_STORAGE`-style broad file-manager posture;
- no dependence on Samsung Knox or enterprise device-owner APIs for the consumer build;
- no screenshots-first UI testing program in phase 1.

## Distribution Constraint

- Consumer direct APK / GitHub release is the initial safest path.
- Google Play compatibility is a secondary goal for the constrained feature subset, not the primary design center.

## Testing Constraint

UI screenshot/golden testing is not required initially. Priority should go to unit, instrumentation, policy, permission, endpoint, storage, and background-behavior tests on both Pixel/AOSP and Samsung devices.
