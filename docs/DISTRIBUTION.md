# Distribution

Origin does not ship on Google Play. Releases are direct, signed and verifiable.

## Channels

| Channel | Status | Notes |
| --- | --- | --- |
| GitHub Releases | Active | Canonical APK, `SHA256SUMS`, attestation, notes |
| originbrowser.cculture.net/download | Active | Curated page linking the same artifact |
| Obtainium | Supported by design | Tracks the GitHub release feed |
| F-Droid | Planned (v1.0) | Requires a reproducible build |
| Google Play | Not used | No Play Services, no store gatekeeping |

## Release process

```
tag vX.Y.Z-alpha
 → android.yml      tests + debug build on push
 → release.yml      decode keystore → assembleRelease → verify → checksum
                    → actions/attest-build-provenance → upload to release
 → pages.yml        deploy website/ to Cloudflare Pages
```

## Signing

- Key stored base64 in GitHub Actions secrets (`ORIGIN_KEYSTORE_BASE64`, passwords).
- Never in the repository; `.gitignore` covers `*.jks`, `*.keystore`, `keystore.properties`.
- Same key for every release so updates install in place.
- Certificate SHA-256 fingerprint is published on the download page.

## Artifacts

- `origin-browser-<version>-arm64-v8a.apk` — signed release APK
- `SHA256SUMS` — checksum file
- GitHub attestation — Sigstore-backed provenance for the APK digest

## Update path

Obtainium users get update notifications from GitHub. Manual users re-download. The
app does not self-update and does not check for updates in the background — an update
checker is a network call Origin does not need.

## Versioning

`0.0.x-alpha` until the browsing loop and extension bridge are complete. `versionCode`
increments on every public build. Changelog: [`CHANGELOG.md`](../CHANGELOG.md).
