# Extension policy

Origin runs real WebExtensions. Network reach is a granted, reviewable, auditable
privilege — not a manifest checkbox.

## Status

v0.0.1 ships the pure-Kotlin policy engine and its tests. The GeckoView
`WebExtensionController` bridge (install, update, request interception) is v0.1. The
contract is fixed first so the bridge cannot quietly widen it.

## Sources

| Source | Trust basis | Target |
| --- | --- | --- |
| Mozilla Add-ons | Mozilla signature and review | v0.1 |
| Origin Collection | Curated, reviewed for permission honesty | v0.1 |
| Signed `.xpi` sideload | Developer signature; explicit user acceptance | v0.2 |

## Pipeline

```
install → verify signature → parse manifest → plain-language permissions
        → bind host grants (explicit or reviewed wildcard) → enable

request → ExtensionPolicyEngine.evaluate(id, url)
        → Allow | Deny(reason) → bounded local AuditEntry
```

## Decisions

```kotlin
enum class DenialReason {
    UNKNOWN_EXTENSION,
    EXTENSION_DISABLED,
    NETWORK_NOT_GRANTED,
    HOST_NOT_GRANTED,
}
```

Evaluation order: profile exists → enabled → `NETWORK` permission → host grant.

## Host matching

- `*` — every host; must be granted deliberately
- `*.example.com` — `example.com` and subdomains
- anything else — exact host
- `example.com.evil.net` does **not** match `*.example.com`
- `evilwikipedia.org` does **not** match `*.wikipedia.org`

These cases are pinned in `ExtensionPolicyEngineTest`.

## Audit log

Every evaluation appends `AuditEntry(extensionId, host, allowed, reason)`, bounded to
256 entries. It lives in process memory in the alpha; a persisted, user-visible screen
lands with the bridge. The data model is already shaped for it.

## What extensions cannot do

- Reach hosts outside their grants, regardless of `<all_urls>`
- Read another extension's storage or the audit log
- Obtain network access implicitly
- Change ETP, HTTPS-only, cookie or DNS policy
- Install silently

## Writing an extension for Origin

Use a standard MV3-style WebExtension. Keep host permissions minimal, declare
`NETWORK` only when you fetch, and expect users to read your grants as sentences. A
request for `<all_urls>` is treated as exactly that: a broad request deserving
scrutiny.
