# NEXUS

NEXUS is a multi-tenant SaaS business management platform. Product and architecture decisions are documented under docs/.

## Current state

The repository has a root Maven parent and Wrapper, plus a Docker Compose PostgreSQL 18.7 container reported healthy. The Identity database and application role have been provisioned; the role is not a superuser and cannot create databases or roles. The Identity Service Maven module is registered and validates in the Maven reactor, but it does not yet contain a Java application. Angular and CI are still pending.

M1 — Reproducible Development Foundation is in progress. PostgreSQL and the Identity database are ready. The next step is to initialize the minimal Spring Boot application inside the existing Identity Service module and connect it to this database.

M1 does not implement user login or OAuth flows. Those are part of M2.

## Start local PostgreSQL

1. Copy .env.example to .env.
2. Open .env and replace both CHANGE_ME_LOCAL_ONLY values with different local passwords. Keep .env private; Git ignores it.
3. From the repository root, run docker compose config -q to check the Compose configuration.
4. Run docker compose up -d to start PostgreSQL.
5. Run docker compose ps to check that the container is healthy.

The Compose file binds PostgreSQL to 127.0.0.1 on port 5432. The database is nexus_identity and the application role is nexus_identity_app. The administrator account is only for local database initialization; the future Identity Service must use the limited application role.

The named Docker volume preserves database data when the container stops. docker compose down stops the container without deleting the data. The initialization script runs only when PostgreSQL initializes an empty data directory.

## Next M1 work

- Initialize a minimal Spring Boot application inside services/identity-service.
- Connect it to PostgreSQL, add a Flyway migration, and expose health checks.
- Add the relevant Testcontainers check and GitHub Actions workflow.

The Maven reactor, including all declared modules, can be checked from the repository root with mvnw.cmd validate. The detailed scope and acceptance criteria are in docs/DEVELOPMENT_ROADMAP.md, Phase 4 / M1.

## Documentation

- Product requirements: docs/requirements/
- Architecture and ADRs: docs/architecture/
- Security: docs/security/SECURITY.md
- Roadmap and Definition of Done: docs/DEVELOPMENT_ROADMAP.md
- Progress log: docs/DEVELOPMENT_LOG.md
