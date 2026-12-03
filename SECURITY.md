# Security policy

Origin Browser is a privacy tool. A vulnerability in a browser is a vulnerability in
everything that browser touches, so reports are taken seriously and handled privately.

## Reporting

- Email **security@cculture.net** with the subject `Origin security`.
- Or use GitHub's private vulnerability reporting on
  [OriginLabs1/OriginBrowser](https://github.com/OriginLabs1/OriginBrowser/security/advisories/new).
- Do **not** open a public issue, discussion or pull request for an unfixed
  vulnerability.

Please include: affected version, Android version and device, reproduction steps or a
proof of concept, and the impact you believe it has. PGP is available on request.

## Scope

In scope:

- Origin's own code: the hardened runtime configuration, the ledger write path, URL
  resolution, the extension policy chokepoint, intent handling, exported components.
- The release pipeline: signing, checksums, attestations, workflow permissions.
- The website, including the download path and any script served from it.

Out of scope, unless Origin's configuration is the cause:

- Vulnerabilities in GeckoView or Gecko itself — report those to Mozilla.
- Android platform or vendor issues.
- Missing hardening headers on sites you visit with Origin.
- Social engineering, physical access, or a compromised device.

## Response

- Acknowledgement within 3 business days.
- An initial assessment within 10 business days.
- A fix or mitigation plan for confirmed issues, with credit if you want it.
- Coordinated disclosure: please allow 90 days, or until a fix ships, whichever is
  sooner.

There is no bounty programme. There is a real thank-you and a place in the release
notes.

## Supported versions

Only the latest published release receives security fixes while the project is in
alpha.
