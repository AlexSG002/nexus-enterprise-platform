# NEXUS

NEXUS is a multi-tenant SaaS business management platform. Product and architecture decisions are documented under docs/.

## Current state

The repository contains the planning documents, a root Maven parent POM, and the Maven Wrapper pinned to 3.9.16. It does not yet contain the Identity Service module, an Angular application, Docker Compose configuration, or a working CI pipeline.

M1 — Reproducible Development Foundation is in progress. The root Maven parent and Wrapper are ready; the remaining work is the Identity Service shell, local PostgreSQL infrastructure, its first Flyway migration, integration checks, and CI.

M1 does not implement user login or OAuth flows. Those are part of M2.

## Starting M1

Work in this order:

1. Check the installed Java, Git, Docker, Docker Compose, and Maven versions against docs/architecture/TECHNOLOGY_STACK.md.
2. Create the root Maven parent build and Maven Wrapper.
3. Add the Identity Service as a module under services/identity-service.
4. Add local PostgreSQL and the Identity Service database configuration.
5. Make the service start, apply its first Flyway migration, and expose health checks.
6. Add the applicable Testcontainers check and GitHub Actions workflow.

The root POM can be checked with the Maven Wrapper using the non-recursive validate goal. Service startup commands will be documented after the Identity module exists. The detailed scope and acceptance criteria are in docs/DEVELOPMENT_ROADMAP.md, Phase 4 / M1.

## Documentation

- Product requirements: docs/requirements/
- Architecture and ADRs: docs/architecture/
- Security: docs/security/SECURITY.md
- Roadmap and Definition of Done: docs/DEVELOPMENT_ROADMAP.md
- Progress log: docs/DEVELOPMENT_LOG.md
