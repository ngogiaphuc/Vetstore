# VetStore security and configuration audit

## Remediation

- Replaced the leaked-looking Azure connection-string value in `.env.example`
  with an empty placeholder.
- Removed unsafe secret defaults from application examples.
- JWT configuration requires a base64 key of at least 32 bytes and validates
  the issuer during token parsing.
- Google ID tokens are signature-, issuer-, audience-, expiry-, verified-email-,
  nonce-, and replay-checked server-side.
- VNPay callbacks are checked with constant-time HMAC comparison before
  database mutation, then validated against trusted owner, appointment,
  amount, merchant, and transaction state.
- Appointment slots and payment callbacks use database constraints,
  pessimistic locks, optimistic versions, and final-state idempotency.
- Email templates HTML-escape all dynamic values and transport errors are
  best-effort.
- Production startup validates required external configuration; local and H2
  test modes remain usable without provider credentials.
- Containers run the backend and frontend as non-root/least-privileged
  processes, expose health checks, and do not embed credentials.

## Dependency evidence

- `npm audit` before remediation: 22 findings (9 moderate, 11 high,
  2 critical).
- `npm audit fix`, followed by tests/build: 0 findings.
- Maven direct dependencies: CVE scan was clean after upgrading Spring Boot
  from 3.2.5 to 3.5.15 and JJWT to 0.12.6.
- Raw evidence: `npm-audit-before.json`, `npm-audit-after.json`, and
  `maven-cve-results.json` in this directory.

## Residual risk

Third-party effectiveness cannot be proven without authorized Google, SMTP,
and VNPay configuration. No production or merchant credentials were used or
fabricated. Container builds are defined and compose configuration passes,
but local image building could not be executed because the Docker daemon was
not available.
