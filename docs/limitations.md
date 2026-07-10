# Limitations and Non-Goals

## Hard Constraints

- Android sandbox and scoped storage limit unrestricted file access.
- Background execution is heavily constrained and OEM-fragile.
- Accessibility automation is powerful but policy-sensitive and brittle.
- Samsung adds useful surfaces but also extra battery/process management behaviors.
- On-device LLM performance on phones varies significantly by model, thermals, and battery state.

## v1 Non-Goals

- no root-required features;
- no claim of universal app automation;
- no unauthenticated remote control;
- no full plugin marketplace;
- no screenshots-first UI testing program in phase 1.

## Testing Constraint

UI screenshot/golden testing is not required initially. Priority should go to unit, instrumentation, policy, permission, endpoint, and background-behavior tests.
