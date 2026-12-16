# NEXUS

NEXUS is a multi-tenant SaaS business management platform. Product and architecture decisions are documented under docs/.

## Current state

M1 established the Maven parent and Wrapper, local PostgreSQL 18.7 with a limited Identity application role, an executable Identity Service, Flyway V1, and CI. The Identity service connects to PostgreSQL and reports UP locally. The migration and email uniqueness were verified with Testcontainers, and the M1 pull request checks passed.

M2 is in progress on the identity security feasibility branch. The Identity module includes the Spring OAuth2 Authorization Server starter. Test-only configuration and tests verify a confidential BFF client, mandatory PKCE, rejection of missing challenges and incorrect verifiers, and a successful S256 code exchange. The latest reported module build passed 9 tests. The exchange uses opaque test tokens and a simulated user.

Production authorization configuration, real login, OIDC, signed JWTs, persistent authorizations, and refresh-token reuse and revocation guarantees remain pending.

## Start local PostgreSQL

1. Copy .env.example to .env.
2. Open .env and replace both CHANGE_ME_LOCAL_ONLY values with different local passwords. Keep .env private; Git ignores it.
3. From the repository root, run docker compose config -q to check the Compose configuration.
4. Run docker compose up -d to start PostgreSQL.
5. Run docker compose ps to check that the container is healthy.

The Compose file binds PostgreSQL to 127.0.0.1 on port 5432. The database is nexus_identity and the application role is nexus_identity_app. The administrator account is only for local database initialization; Identity Service uses the limited application role.

The named Docker volume preserves database data when the container stops. docker compose down stops the container without deleting the data. The initialization script runs only when PostgreSQL initializes an empty data directory.

## Build and start Identity locally

From the repository root in PowerShell, run the full build and integration tests with Docker Desktop running.

    .\mvnw.cmd clean verify

Start PostgreSQL with docker compose up -d. Set the Identity database password to the value in your local .env in the same PowerShell window.

    $env:IDENTITY_DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Enter IDENTITY_DB_PASSWORD from .env' -AsSecureString)).Password
    .\mvnw.cmd -pl services/identity-service spring-boot:run

Check http://localhost:8080/actuator/health. After stopping Identity with Ctrl+C, clear the session variable with $env:IDENTITY_DB_PASSWORD = $null.

## Next M2 work

Continue Phase 5 security feasibility in docs/DEVELOPMENT_ROADMAP.md. Evaluate OIDC and RS256 signing with test keys, then authorization persistence and refresh-token lifecycle guarantees.

The Maven reactor can be checked from the repository root with mvnw.cmd validate.

## Documentation workflow

I use AI tools to help draft and organize technical documentation. I review the content against the implementation and remain responsible for architectural decisions and validation of results.

## Documentation

- Product requirements: docs/requirements/
- Architecture and ADRs: docs/architecture/
- Security: docs/security/SECURITY.md
- Roadmap and Definition of Done: docs/DEVELOPMENT_ROADMAP.md
- Progress log: docs/DEVELOPMENT_LOG.md
