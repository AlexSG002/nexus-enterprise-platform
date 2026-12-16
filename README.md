# NEXUS

NEXUS is a multi-tenant SaaS business management platform. Product and architecture decisions are documented under docs/.

## Current state

The repository has a root Maven parent and Wrapper, plus a Docker Compose PostgreSQL 18.7 container reported healthy. The Identity database and least-privilege application role have been provisioned. Identity now includes WebMVC, Actuator, Spring Data JPA, Flyway, and the PostgreSQL JDBC driver. Its datasource uses environment variables and the limited application role; Hibernate schema validation is enabled. The local service starts successfully, and Actuator reports UP, including the database health check. Maven resolves Logback 1.6.8, Tomcat 11.0.29, Hibernate 7.4.18.Final, and PostgreSQL JDBC 42.7.15 after dependency security updates. Flyway V1 creates the users table and was applied locally. The Testcontainers integration test passed locally for V1, the users table, and equivalent email rejection. GitHub Actions passed the Maven build and all three Testcontainers tests on the feature pull request.

M1 — Reproducible Development Foundation is in progress. PostgreSQL, the Identity database, and the executable Identity Service shell are ready. Identity has connected to PostgreSQL using its limited application role. The initial Flyway migration has been applied locally. The migration has been verified locally with Testcontainers. The workflow passed on the feature pull request. M1 is ready for final review and integration.

M1 does not implement user login or OAuth flows. Those are part of M2.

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

## Next M1 work

- Confirm the final pull request checks and integrate M1. Then begin M2 Identity work.

The Maven reactor, including all declared modules, can be checked from the repository root with mvnw.cmd validate. The detailed scope and acceptance criteria are in docs/DEVELOPMENT_ROADMAP.md, Phase 4 / M1.

## Documentation workflow

I use AI tools to help draft and organize technical documentation. I review the content against the implementation and remain responsible for architectural decisions and validation of results.

## Documentation

- Product requirements: docs/requirements/
- Architecture and ADRs: docs/architecture/
- Security: docs/security/SECURITY.md
- Roadmap and Definition of Done: docs/DEVELOPMENT_ROADMAP.md
- Progress log: docs/DEVELOPMENT_LOG.md
