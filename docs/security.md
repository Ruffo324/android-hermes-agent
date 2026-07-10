# Security and Platform Constraints

## Threat Model

### Assets
- user content selected for processing;
- action history and audit logs;
- paired local endpoint credentials;
- remote provider credentials;
- device capability grants.

### Threats
- malicious local apps attempting to call the endpoint;
- accidental over-broad capability grants;
- log leakage of sensitive content;
- prompt-induced unsafe action chains;
- OEM background execution breakage causing inconsistent behavior;
- policy rejection by Play Store for misleading automation or abusive accessibility use.

## Trust Boundaries

1. User intent and explicit approvals.
2. App core policy engine.
3. Android capability adapters.
4. External model providers.
5. Other apps and local clients.

## Platform Reality

### Feasible without root
- share-sheet ingestion;
- document picker / SAF-based file access;
- notification listener based read/limited actions;
- widgets, tiles, shortcuts, app intents;
- localhost service with explicit auth;
- speech in/out;
- controlled media/file processing;
- optional accessibility-based automation with strong caveats.

### Feasible but high-friction / policy-sensitive
- accessibility-driven cross-app automation;
- screen capture with MediaProjection;
- always-on foreground capabilities;
- broad notification or usage data analysis;
- LAN exposure of device control endpoints.

### Consumer-impractical or out-of-scope
- arbitrary silent control of any app;
- unrestricted filesystem crawling outside approved scopes;
- durable hidden background service immune to OEM battery policies;
- enterprise-only policy APIs on unmanaged consumer devices.

## Distribution Guidance

### Google Play
Treat Play as a constrained target. Accessibility, SMS/call-log, broad device control claims, and deceptive background behavior are policy risk zones.

### F-Droid / direct APK
Likely better for the most experimental versions, especially if the project includes optional accessibility automation or local endpoint hosting.

### Enterprise / Samsung Knox
Separate track. Valuable later, but do not couple the open consumer MVP to enterprise ownership assumptions.

## Security Defaults

- deny all capabilities until granted;
- keep endpoint localhost-only by default;
- require explicit pairing token for external clients;
- store secrets in Keystore-backed encrypted storage;
- redact logs by default;
- show persistent indicators for active background or automation modes;
- provide one-tap global disable switch.
