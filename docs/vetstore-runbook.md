# VetStore completion runbook

## Architecture

- `vetstore-api` is the source backend module and `vetstore-user` is the
  source React/Vite module. The untracked `vetstore-api/target` and
  `vetstore-user/node_modules` directories are preserved runtime/build output
  from the pre-existing environment and are not treated as source.
- Email remains a modular Spring notification boundary inside the backend.
  A separate email deployment was intentionally not introduced: the current
  build, H2/MySQL data model, auth flow, and container topology have no
  service bus or independent deployment mechanism that would preserve
  transaction semantics. `EmailTransport` is the seam for a later service.
  `EMAIL_SERVICE_URL` is reserved and documented but not required.
- Mail failure is best-effort and cannot roll back a committed registration,
  appointment, cancellation, or payment. Registration can resend after the
  configured rate-limit window.

## Local configuration

Copy the two `.env.example` files to local, untracked `.env` files and supply
development values. Never commit a populated `.env`.

Mandatory backend secrets:

- `JWT_SECRET`: base64-encoded random key of at least 32 bytes.
- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` for the MySQL profile.

Google:

- `GOOGLE_OAUTH_CLIENT_ID`
- `VITE_GOOGLE_OAUTH_CLIENT_ID` (same public client ID)
- Authorized browser origins must include the frontend origin.

URLs:

- `CORS_ALLOWED_ORIGINS`
- `APP_PUBLIC_URL`
- `VNPAY_RETURN_URL`
- `VITE_API_BASE_URL`
- `VITE_APP_PUBLIC_URL`

Mail:

- `MAIL_ENABLED`
- `MAIL_HOST`
- `MAIL_PORT`
- `MAIL_USERNAME`
- `MAIL_PASSWORD`
- `MAIL_FROM`
- `MAIL_TLS`
- `EMAIL_SERVICE_URL` is optional/reserved.

VNPay:

- `VNPAY_TMN_CODE`
- `VNPAY_HASH_SECRET`
- `VNPAY_PAYMENT_URL`
- `VNPAY_RETURN_URL`
- `VNPAY_EXPIRY_MINUTES`

For the `production` Spring profile, startup validates mandatory production
configuration and rejects placeholders. Google/VNPay/mail credentials remain
external; validation is not a substitute for merchant/provider authorization.

## Verification

Backend:

```powershell
Set-Location vetstore-api
.\mvnw.cmd "-Dspring.profiles.active=h2" clean verify
```

Frontend:

```powershell
Set-Location vetstore-user
npm ci
npm test
npm run build
```

Containers (no containers are started by CI):

```powershell
docker compose -f vetstore-api\docker-compose.yml config
docker build vetstore-api
docker build vetstore-user
```

The CI workflow runs backend tests/package, frontend tests/build, container
build validation, and a credential-pattern check. It does not provision or
deploy resources.

## API flow

1. `POST /api/auth/register` creates a pending account and dispatches a
   single-use email verification token.
2. `POST /api/auth/verify-email?token=...` activates the account.
3. Normal login issues a backend JWT. Google Identity Services sends an ID
   token to `POST /api/auth/google`; the backend verifies signature, issuer,
   audience, expiry, email verification, nonce, and replay before issuance.
4. `POST /api/appointments` locks the court, validates server prices, and
   reserves exact slot keys.
5. `POST /api/payments/vnpay/create` creates/reuses one trusted pending
   payment and returns a signed VNPay redirect.
6. The browser verifies return data through authenticated
   `/api/payments/vnpay/return`; VNPay verifies asynchronously through public
   `/api/payments/vnpay/ipn`. Both paths lock the transaction and are
   idempotent.

## External blockers

Live checks were not claimed without operator-owned credentials:

- Google OAuth client ID and authorized origins.
- SMTP host/account/app password and verified sender.
- VNPay merchant TMN code, hash secret, payment URL, approved callback/IPN
  domains, and test/live environment.
- Production JWT secret, database credentials, public domains, and CORS
  origins.
- Cloud provider/account, registry, region, resource names, subscription
  IDs, and deployment identities.

No cloud resource was provisioned and no application was deployed.
