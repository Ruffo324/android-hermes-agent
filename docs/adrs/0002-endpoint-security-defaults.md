# ADR 0002: Endpoint Security Defaults

## Status
Accepted

## Decision
All programmable endpoints are localhost-only, disabled by default, and protected by explicit client pairing plus scoped authorization.

## Rationale
Mobile agent software should not expose device control to the LAN or internet by accident.
