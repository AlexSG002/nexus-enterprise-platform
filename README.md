# NEXUS

NEXUS is a multi-tenant SaaS business management platform. Product and architecture decisions are documented under docs/.

## Current state

The repository currently contains planning and architecture documents plus placeholder directories. It does not yet contain a Maven build, a Spring Boot service, an Angular application, Docker Compose configuration, or a working CI pipeline. These are planned deliverables, not existing capabilities.

The next milestone is M1 — Reproducible Development Foundation. M1 will establish the root Maven build and wrapper, local PostgreSQL infrastructure, an executable Identity Service shell with its first Flyway migration, integration checks, and CI.

M1 does not implement user login or OAuth flows. Those are part of M2.

## Starting M1

Work in this order:

1. Check the installed Java, Git, Docker, Docker Compose, and Maven versions against docs/architecture/TECHNOLOGY_STACK.md.
2. Create the root Maven parent build and Maven Wrapper.
3. Add the Identity Service as a module under services/identity-service.
4. Add local PostgreSQL and the Identity Service database configuration.
5. Make the service start, apply its first Flyway migration, and expose health checks.
6. Add the applicable Testcontainers check and GitHub Actions workflow.

Until those files exist, there are no project build or startup commands to run. The detailed scope and acceptance criteria are in docs/DEVELOPMENT_ROADMAP.md, Phase 4 / M1.

## Documentation

- Product requirements: docs/requirements/
- Architecture and ADRs: docs/architecture/
- Security: docs/security/SECURITY.md
- Roadmap and Definition of Done: docs/DEVELOPMENT_ROADMAP.md
- Progress log: docs/DEVELOPMENT_LOG.md
