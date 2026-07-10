# Security and Platform Constraints

## Threat Model

### Assets
- user content selected for processing;
- action history and audit logs;
- paired local endpoint credentials;
- remote provider credentials;
- device capability grants;
- user-approved document handles and persisted SAF URI grants.

### Threats
- malicious local apps attempting to call the endpoint or spoof intents;
- accidental over-broad capability grants;
- log leakage of sensitive content;
- prompt-induced unsafe action chains;
- OEM background execution breakage causing inconsistent behavior;
- policy rejection by Play Store for misleading automation or abusive accessibility use;
- plugin/model/prompt packages that try to escalate privileges or exfiltrate data.

## Trust Boundaries

1. User intent and explicit approvals.
2. App core policy engine.
3. Android capability adapters.
4. External model providers.
5. Other apps and local clients.
6. Special-access Android surfaces such as Accessibility, notification access, usage stats, overlays, MediaProjection, VPN, and exact alarms.
7. Enterprise-only policy surfaces such as Device Owner/Profile Owner and Samsung Knox.

## Capability Reality Matrix

### Green: realistic on consumer Android without root
- share-sheet ingestion;
- document picker / SAF-based file access;
- app-private storage, app-specific external storage, MediaStore-managed output;
- notification listener based read/limited actions;
- widgets, tiles, shortcuts, app intents;
- usage-stats based coarse context;
- localhost service with explicit auth;
- bound service / Binder / AIDL for trusted companion apps;
- speech in/out;
- biometrics + Android Keystore protected secrets;
- controlled media/file processing.

### Yellow: feasible but brittle, battery-sensitive, or policy-sensitive
- accessibility-driven cross-app automation;
- screen capture with MediaProjection;
- always-on foreground capabilities;
- overlays;
- exact-timed scheduling;
- broad notification or usage-data analysis;
- LAN exposure of device control endpoints;
- IME/keyboard-style deep integration.

### Red: consumer-impractical or out-of-scope
- arbitrary silent control of any app;
- unrestricted filesystem crawling outside approved scopes;
- durable hidden background service immune to OEM battery policies;
- enterprise-only policy APIs on unmanaged consumer devices;
- silent screen capture or privileged inspection of other apps;
- unrestricted package enumeration or other-app private data access.

## Storage and Filesystem Posture

- Treat scoped storage as the baseline.
- Prefer three storage roots:
  1. app-private internal data;
  2. user-granted documents via SAF persisted URI permissions;
  3. shared media via MediaStore.
- Do not design around raw path traversal or `MANAGE_EXTERNAL_STORAGE`.
- Keep indexes and metadata in Room; keep larger blobs in app-private storage.
- Never assume desktop-style whole-phone indexing is possible.

## Background Execution Reality

- Use WorkManager as the durable default.
- Use foreground services only when truly user-visible and compliant with declared foreground-service types.
- Assume background work can be delayed, stopped, or rescheduled.
- Exact alarms are restricted and must not be central to the product model.
- Samsung compatibility must include user guidance for battery settings such as sleeping-app / never-sleeping-app behavior.

## Distribution Guidance

### Google Play
Treat Play as a constrained target.

High-risk areas:
- Accessibility as a core autonomous-agent mechanism;
- SMS/call-log access;
- deceptive overlays;
- misleading or hidden foreground/background behavior;
- broad storage or package-visibility claims.

### F-Droid / direct APK
Best fit for advanced or experimental builds, especially if the project includes optional accessibility automation, local endpoint hosting, or developer-oriented integrations.

### Enterprise / Samsung Knox
Separate track. Valuable later, especially for managed-device deployments, but do not couple the open consumer MVP to enterprise ownership assumptions.

## Samsung / Knox Guidance

- Samsung consumer devices are important primarily because of battery/process-management variance, not because they grant magical extra power to ordinary apps.
- Knox meaningfully improves feasibility only in managed/licensed enterprise deployments.
- Consumer MVP must not rely on Knox.

## Security Defaults

- deny all capabilities until granted;
- keep endpoint localhost-only by default;
- prefer Binder/AIDL for trusted same-device companion apps;
- require explicit pairing token for external clients;
- store secrets in Keystore-backed encrypted storage;
- redact logs by default;
- show persistent indicators for active background, capture, or automation modes;
- provide one-tap global disable switch;
- require explicit approval for sensitive actions;
- fail closed when permissions or policy preconditions are missing.
