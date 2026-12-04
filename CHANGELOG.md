# Changelog

All notable changes to Origin Browser are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses
[Semantic Versioning](https://semver.org/spec/v2.0.0.html) with an explicit
`-alpha` suffix while the browsing loop is incomplete.

## [0.0.2-alpha] — 2026-12-04

### Changed
- Redesigned the native mobile UI/UX (Compose): new home command center, browser chrome, bottom bar, sheets, and Extensions screen, keeping the Origin color palette.
- Replaced all app and website typography with **Google Sans** only (removed Instrument Serif/Sora fonts and OFL font files).
- Renamed “Extensions Hub” to **Extensions** across app, docs, and website.
- Compressed native libraries in APK packaging (`useLegacyPackaging = true`) to reduce download size; Android extracts them on install.

### Fixed
- Privacy Ledger category snapshot is now Compose-observable, so category breakdowns update reliably.
- Added `enableOnBackInvokedCallback` manifest opt-in and cleaned deprecated AutoMirrored icon usage.

## [0.0.1-alpha] — 2026-12-03

First public build. Arm64 only, Android 8.0+.

### Added
- GeckoView 161 runtime with a hardened configuration: strict tracking protection,
  HTTPS-only, first-party cookie isolation, no private-mode cookies, query parameter
  stripping, cookie purging, Global Privacy Control, DoH-first resolution, login
  autofill disabled, console output disabled and remote debugging off.
- Privacy Ledger: per-category weekly counters stored locally in private
  SharedPreferences, updated in memory and flushed at page boundaries.
- Ledger Home with an animated trust pulse, weekly total, session count and quiet
  quick paths.
- Browser surface: single GeckoView session, address pill with per-page block count,
  progress hairline, back/forward/reload/stop, share and copy address, HTTPS-only
  error state.
- System link handling: `http`/`https` VIEW intents (single task, in-place) and a
  browser-role request so Origin can be chosen as the default browser.
- Extensions: sources, trust pipeline, honest alpha status, policy core summary.
- Sheets: menu, ledger breakdown, protections matrix, about.
- Extension policy engine: signature-agnostic profile model, four denial reasons,
  wildcard host matching and a bounded 256-entry audit log, with unit tests.
- URL resolver with HTTPS upgrades, localhost exception, DuckDuckGo search fallback
  and compact host display, with unit tests.
- Signed release pipeline: R8 release build, checksums, GitHub build attestation,
  direct distribution and Obtainium-compatible releases.
- Website at `originbrowser.cculture.net`: product pages, documentation, download.

### Known limitations
- No tabs, history, bookmarks or downloads manager.
- No WebExtension installation; the GeckoView bridge is v0.1.
- No per-site protection exceptions.
- English only.
- Not reproducible bit-for-bit; F-Droid work is planned.

[0.0.2-alpha]: https://github.com/OriginLabs1/OriginBrowser/releases/tag/v0.0.2-alpha
[0.0.1-alpha]: https://github.com/OriginLabs1/OriginBrowser/releases/tag/v0.0.1-alpha
