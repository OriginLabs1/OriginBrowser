<div align="center">

<img src="brand/origin-mark.svg" width="84" alt="Origin Browser mark">

# Origin Browser

**Nothing follows you here.**

A privacy-hardened Android browser built on GeckoView.
Strict protections on by default. A local privacy ledger. Open extensions with one policy chokepoint.
No account. No telemetry. No Play Store.

[Website](https://originbrowser.cculture.net) · [Download](https://originbrowser.cculture.net/download/) · [Documentation](https://originbrowser.cculture.net/docs/) · [Releases](https://github.com/OriginLabs1/OriginBrowser/releases)

</div>

---

## Status: v0.0.1 alpha

This is a **preview**, not a daily driver. It is honest about that everywhere.

| Area | State |
| --- | --- |
| GeckoView 161 runtime (arm64-v8a) | ✅ |
| Strict ETP · HTTPS-only · cookie isolation · query stripping | ✅ |
| Encrypted DNS (DoH first) · Global Privacy Control | ✅ |
| Privacy Ledger (weekly, local, batched writes) | ✅ |
| Ledger Home · browser chrome · sheets · Extensions | ✅ |
| Extension policy engine + unit tests | ✅ |
| Signed release · SHA-256 · build attestation | ✅ |
| WebExtension install / AMO bridge | ⏳ v0.1 |
| Tabs · history · downloads · per-site exceptions | ⏳ v0.2 |
| F-Droid reproducible build | ⏳ v1.0 |

Full, current list: [docs/ROADMAP.md](docs/ROADMAP.md).

## Why it aims to be small

Gecko's native libraries dominate install size — the price of a real engine. Origin
keeps its own footprint small: a thin Kotlin/Compose shell with **no** navigation, DI,
image-loading, analytics, attribution or Play Services dependencies. The engine starts
lazily, so the Ledger Home appears without paying Gecko's startup cost. Fonts are static
TTFs bundled in the APK, not fetched at runtime.

Release packaging uses compressed native libraries (`useLegacyPackaging = true`) to
reduce APK download size; Android extracts them on install. For the smallest delivery,
AAB/split APKs by ABI should be used when publishing infrastructure supports it.

## Hard defaults

Set once in `OriginApplication`, not exposed as switches:

- `AntiTracking.STRICT` including social, cryptomining and fingerprinting categories
- `HTTPS_ONLY` — plain-text loads are refused, not silently upgraded
- `ACCEPT_FIRST_PARTY_AND_ISOLATE_OTHERS` cookies; **none** in private mode
- query parameter stripping, cookie purging, Global Privacy Control
- DoH first via `https://mozilla.cloudflare-dns.com/dns-query`
- login autofill disabled, console output disabled, no remote debugging
- permission prompts are deny-by-default

## Architecture

```
OriginApplication ── LedgerStore (SharedPreferences, local only)
        │
        └── GeckoRuntime (lazy) ── GeckoSession (one, in the alpha)
                 ├── NavigationDelegate
                 ├── ProgressDelegate
                 ├── ContentDelegate
                 └── ContentBlocking.Delegate ──► LedgerStore.record()
```

- `navigation/UrlResolver` — address semantics, JVM-tested, no Android types
- `extensions/ExtensionPolicyEngine` — pure-Kotlin policy chokepoint, bounded audit log
- `ui/*` — Compose screens with a single state holder (`AppModel`)

More: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md), [website docs](https://originbrowser.cculture.net/docs/architecture/).

## Build

Requirements: JDK 21, Android SDK with platform 37.2 and build-tools 37, ~3 GB disk.

```bash
git clone https://github.com/OriginLabs1/OriginBrowser.git
cd OriginBrowser
echo "sdk.dir=$ANDROID_HOME" > local.properties
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

Release builds read signing material from the environment and run R8:

```bash
export ORIGIN_KEYSTORE_PATH=/secure/origin-release.jks
export ORIGIN_KEYSTORE_PASSWORD=…
export ORIGIN_KEY_ALIAS=origin
export ORIGIN_KEY_PASSWORD=…
./gradlew :app:assembleRelease
```

See [docs/BUILD.md](docs/BUILD.md) for the full toolchain and verification steps.

## Install

Download the arm64 APK from [Releases](https://github.com/OriginLabs1/OriginBrowser/releases),
allow installs from that source, and open the file. Verify with:

```bash
sha256sum origin-browser-0.0.1-alpha-arm64-v8a.apk
gh attestation verify origin-browser-0.0.1-alpha-arm64-v8a.apk --repo OriginLabs1/OriginBrowser
```

No Google Play build exists, by design.

Signing certificate SHA-256:
`f3b9f7c80988a2b81a19022c370c2e824a2a8f6f664884537652d33846632fab`

## Extensions

Origin will run real WebExtensions. Every request passes one policy function before it
leaves the browser:

```kotlin
evaluate("ublock@origin", "https://tracker.example/pixel")
// → Deny(HOST_NOT_GRANTED) + local AuditEntry
```

The policy core and its tests ship in this alpha; the GeckoView bridge is v0.1.
See [docs/EXTENSIONS.md](docs/EXTENSIONS.md).

## Security

Report vulnerabilities privately to **security@cculture.net** or through GitHub's
private vulnerability reporting. Do not open a public issue. See [SECURITY.md](SECURITY.md).

## License

- Origin Browser: **MPL-2.0** — see [LICENSE](LICENSE).
- GeckoView and Gecko: © Mozilla, MPL-2.0.
- Google Sans: used under Google Fonts license terms — see [NOTICE](NOTICE).

Origin is an independent project. It is not affiliated with or endorsed by Mozilla.
