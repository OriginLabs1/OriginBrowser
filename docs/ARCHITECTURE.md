# Architecture

Origin is a thin shell around a real engine. Gecko renders the web; Origin decides
what it may do and records what it refused.

## Process model

One app process hosts `GeckoRuntime`, which spawns Gecko's own sandboxed content
processes as usual. Origin adds no services, workers, scheduled jobs or background
fetches; Gecko's process services are non-exported. Closing the last activity closes
the session and flushes the ledger.

```
OriginApplication
├─ LedgerStore            private SharedPreferences, no network
└─ GeckoRuntime (lazy)    created on first navigation
     └─ GeckoSession       one session in the alpha
          ├─ NavigationDelegate   back/forward, in-place new-window handling
          ├─ ProgressDelegate     load state, progress, ledger flush
          ├─ ContentDelegate      title
          └─ ContentBlocking.Delegate → category counters
```

## Why the engine is lazy

Launching Origin shows the Ledger Home without paying Gecko's startup cost or holding
engine memory until a navigation happens. The trade-off is a few hundred milliseconds
on the first page load, which is invisible next to the download that follows.

## One session

New-window requests load in the current session; Origin does not create hidden
surfaces. This keeps memory predictable and avoids orphaned sessions. Multi-session
tabs are planned for v0.2 using Gecko's session model, not a WebView workaround.

## State

`AppModel` is a plain state holder owned by `MainActivity`. It exposes:

- the optional `BrowserEngine` (null until first navigation)
- whether the Ledger Home or the browser is visible
- the active sheet (`Menu`, `Ledger`, `Protections`, `About`)
- overlay state for the Extensions Hub

There is no ViewModel factory, DI graph or navigation library. Back handling is a
single `BackHandler` delegating to `AppModel.handleBack()`.

## Ledger

`ContentBlocking.Delegate` fires per blocked resource. `BlockCategory` maps Gecko's
anti-tracking bit flags to short labels. `LedgerStore` keeps counters in memory,
exposes `weekTotal` as Compose state, and writes at page stop and on pause. Weeks roll
over by ISO week; old categories are cleared rather than accumulated forever.

## URL semantics

`UrlResolver` is pure Kotlin and JVM-tested:

- explicit schemes pass through
- `localhost`, `127.0.0.1`, `[::1]` get `http://`
- bare hosts containing a dot get `https://`
- everything else becomes a DuckDuckGo query

This is also where HTTPS-only is reinforced: a user typing a bare host never produces
plain HTTP except on loopback.

## Extensions

`ExtensionPolicyEngine` is the chokepoint. It is deliberately independent of Gecko so
the contract can be tested before the bridge exists. See [EXTENSIONS.md](EXTENSIONS.md).

## Deliberate absences

No sync, account, telemetry, crash upload, experiments, push, background fetch, ad SDK,
attribution library, Play Services, remote configuration or runtime protection toggles.

## Source map

```
app/src/main/java/cc/origin/browser/
  OriginApplication.kt
  BrowserEngine.kt
  LedgerStore.kt
  BlockCategory.kt
  AppModel.kt
  MainActivity.kt
  navigation/UrlResolver.kt
  extensions/ExtensionPolicy.kt
  ui/{OriginApp,BrowserScreen,Home,ExtensionsHub,Sheets,Theme,Glyphs,Components,Format}.kt
app/src/test/java/cc/origin/browser/
  navigation/UrlResolverTest.kt
  extensions/ExtensionPolicyEngineTest.kt
```
