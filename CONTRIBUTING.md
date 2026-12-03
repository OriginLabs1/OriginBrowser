# Contributing to Origin Browser

Origin is small on purpose. Contributions that keep it small, honest and testable are
welcome.

## Ground rules

- **No new dependencies without a reason.** Every library must earn its size. Compose
  and GeckoView are the baseline; navigation, DI, image loaders and analytics are not.
- **No network calls the user did not ask for.** No telemetry, crash upload,
  experiments, remote config or update pings.
- **Protections are not settings.** Do not add a toggle that weakens a default without
  a documented threat model.
- **Say the alpha part out loud.** If something is incomplete, document it next to the
  feature.

## Getting started

```bash
git clone https://github.com/OriginLabs1/OriginBrowser.git
cd OriginBrowser
echo "sdk.dir=$ANDROID_HOME" > local.properties
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

See [docs/BUILD.md](docs/BUILD.md) for the toolchain.

## What to work on

- Issues labelled `good first issue` are scoped for newcomers.
- The roadmap is in [docs/ROADMAP.md](docs/ROADMAP.md).
- Extension-policy and URL-resolution changes need tests. Both modules are pure Kotlin
  precisely so they can be tested without a device.

## Pull requests

1. One logical change per PR; describe the user-visible effect.
2. Run unit tests locally.
3. Update docs when behaviour or defaults change.
4. Add a changelog entry under `Unreleased` for user-visible changes.
5. Keep the diff boring. This is a browser; clarity beats cleverness.

## Commit style

`area: imperative summary` — for example `ledger: batch writes at page stop`.

## Security

Never open a public issue for a vulnerability. See [SECURITY.md](SECURITY.md).

## License

By contributing you agree that your work is licensed under the Mozilla Public License
2.0, the same licence as the project.
