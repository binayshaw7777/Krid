# Publishing Secrets Safety

Krid is being prepared for Maven Central publishing.

## Rules

- Never commit Central Portal credentials.
- Never commit GPG private keys.
- Never commit generated `.asc` signatures.
- Never place real secrets in tracked `.env` files.
- Prefer GitHub Actions secrets for CI publishing.

## Recommended GitHub Actions Secrets

- `CENTRAL_PORTAL_USERNAME`
- `CENTRAL_PORTAL_PASSWORD`
- `ORG_GRADLE_PROJECT_signingInMemoryKey`
- `ORG_GRADLE_PROJECT_signingInMemoryKeyPassword`

## Local Publishing

If you publish locally later, keep credentials in one of these untracked files:

- `gradle.publish.properties`
- `publish.properties`
- `secrets.properties`

These are already ignored by `.gitignore`.

## Important

If a token or password was pasted into chat, screenshots, notes, or a committed file, treat it as exposed and rotate it.

For the token shown in this conversation, rotation is recommended before the first real publish attempt.
