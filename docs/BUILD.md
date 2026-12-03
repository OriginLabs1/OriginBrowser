# Building Origin Browser

The release workflow runs exactly these steps. Anything else is local convenience.

## Toolchain

| Tool | Version | Why |
| --- | --- | --- |
| JDK | 21 | AGP 9 requires 17+; CI uses 21 |
| Gradle | 9.9.2 | Pinned by `gradle/wrapper` |
| Android platform | 37.2 | GeckoView 161 requires compileSdk 37.2 |
| Build-tools | 37.0.0 | Packaging and apksigner |
| NDK | 27.3.13750724 | Declared for toolchain compatibility; Origin has no native code |

Disk: roughly 3 GB once the Gradle cache and the 93 MB arm64 GeckoView artifact are
present. `local.properties` must point at the SDK and is git-ignored.

```bash
echo "sdk.dir=$ANDROID_HOME" > local.properties
```

## Debug

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

Output: `app/build/outputs/apk/debug/app-debug.apk`, application id
`cc.origin.browser.debug`.

## Release

Signing material is read from the environment; no key enters the repository.

```bash
export ORIGIN_KEYSTORE_PATH=/secure/origin-release.jks
export ORIGIN_KEYSTORE_PASSWORD=…
export ORIGIN_KEY_ALIAS=origin
export ORIGIN_KEY_PASSWORD=…
./gradlew :app:assembleRelease
```

Without those variables the variant builds unsigned. R8 runs with resource shrinking;
`app/proguard-rules.pro` keeps GeckoView's public surface.

Output: `app/build/outputs/apk/release/app-release.apk`. The release workflow renames
it to `origin-browser-<version>-arm64-v8a.apk` before publishing.

## Verify

```bash
sha256sum origin-browser-0.0.1-alpha-arm64-v8a.apk
apksigner verify --print-certs origin-browser-0.0.1-alpha-arm64-v8a.apk
gh attestation verify origin-browser-0.0.1-alpha-arm64-v8a.apk \
  --repo OriginLabs1/OriginBrowser
```

## Variants

- **arm64-v8a** is the only published ABI. The per-ABI artifact is 93 MB instead of a
  239 MB fat AAR.
- For an emulator, change `abiFilters` and the GeckoView dependency to `x86_64`
  (or `geckoview` for the fat artifact). Do not publish that build.
- `debug` adds an application id suffix so it can coexist with a release install.

## Website

`website/` is a dependency-free static site. Serve it locally with any static file
server:

```bash
cd website && python3 -m http.server 8080
```

Fonts are self-hosted under the SIL OFL; no request leaves the site for type.

## Reproducibility

Not yet bit-for-bit: GeckoView AAR packaging and R8 ordering may differ between
machines. The published checksum and attestation identify the exact artifact. F-Droid
reproducibility is tracked for v1.0.
