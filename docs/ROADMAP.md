# Roadmap and status

The website mirrors this page: <https://originbrowser.cculture.net/docs/roadmap/>.

## v0.0.1 alpha — shipped (2026-12-03)

- [x] GeckoView 161 runtime, arm64-v8a, lazy start
- [x] Strict ETP, HTTPS-only, cookie isolation, query stripping, cookie purging, GPC
- [x] DoH-first encrypted DNS
- [x] Privacy Ledger: weekly local counters, batched writes
- [x] Ledger Home, browser chrome, sheets, Extensions Hub
- [x] Extension policy engine and unit tests
- [x] Signed release, SHA-256, build attestation
- [x] Single-session browsing, back/forward, reload/stop, share, copy
- [x] `http`/`https` link handling and browser-role request

## v0.1 — the extension bridge

- [ ] WebExtension install/update from AMO
- [ ] `WebExtensionController` wired to the policy engine
- [ ] Pre-request interception through `ExtensionPolicyEngine`
- [ ] Persisted, visible audit log
- [ ] Plain-language permission and host-grant screens
- [ ] Per-site protection exceptions, revocable

## v0.2 — everyday browsing

- [ ] Multiple Gecko sessions with a compact tab switcher
- [ ] Private tabs, no cookie store
- [ ] Download manager using SAF; no background service
- [ ] Local history and bookmarks, exportable, never synced
- [ ] Signed `.xpi` sideload

## v1.0 — stable

- [ ] Reproducible builds and F-Droid submission
- [ ] Security review of the extension chokepoint and ledger write path
- [ ] Localisation (alpha is English only)
- [ ] Documented key rotation and a stable update channel

## Not planned

Accounts, sync, telemetry, crash upload, experiments, remote configuration, an
advertising business, a built-in VPN, a crypto wallet, a news feed, or a Play Store
build. These conflict with the premise; the premise is the product.

## How progress is reported

Every release has a tag and a changelog. Work in flight is visible in GitHub issues and
pull requests. Dates on the website are targets, not promises.
