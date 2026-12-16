# NEXUS Development Log

This log records repository state and completed development outcomes. A documented plan is not evidence that its implementation exists.

## 2026-12-08 — M1 readiness

- Reviewed the pre-M1 documentation for the agreed starting scope.
- Standardized tenant-owned public API examples under /api/v1/organizations/{organizationId}/....
- Confirmed the initial dashboard may use limited read composition in the BFF; business data and rules remain owned by their services.
- Clarified that M1 creates a Maven multi-module foundation and an executable Identity Service shell.
- Limited M1 database provisioning to Identity Service; other service databases are added with those services.
- Clarified the Definition of Done so checks are proportional to documentation, configuration, and behavior changes.
- Updated the README to state that the implementation structure has not been created yet.
- No application code, infrastructure, tests, or CI workflow has been implemented as part of this documentation update.
- No commit was created.

## Next

Start M1 with a tool/version check, then create the root Maven parent and Maven Wrapper. Add the Identity Service as a child module after the parent build resolves dependencies. Follow Phase 4 / M1 in docs/DEVELOPMENT_ROADMAP.md.
## 2026-12-09 — Maven root and Wrapper

- Verified the local toolchain: Temurin Java 25.0.5.1, Maven 3.9.16, Git, and Docker Compose.
- Created the root POM using Spring Boot 4.1.3 dependency and plugin management, with Java 25 and the com.nexus groupId.
- Generated the Maven Wrapper using the only-script distribution, pinned to Maven 3.9.16.
- Ran the Wrapper's non-recursive validate goal under Java 25; it passed.
- Deferred Spring Cloud dependency management until the Gateway module is introduced.
- The Identity Service module, Docker Compose setup, database, migrations, tests, and CI are not implemented yet.

## Next

Next create Docker Compose and the PostgreSQL database identity for Identity Service. Then add Identity as a child Maven module and build only its minimal Spring Boot shell. Do not implement login in M1.
## 2026-12-09 — PostgreSQL Compose configuration

- Added a PostgreSQL 18.7 Compose service, bound only to localhost.
- Added a named persistent volume at the PostgreSQL 18 data mount path.
- Added a first-start script that creates the Identity database and a non-superuser application role with no database/role creation privileges.
- Added .env.example placeholders; .env remains excluded from Git.
- Added a readiness health check and line-ending rules for cross-platform shell scripts.
- docker compose config -q passed using the placeholder template. The database container has not been started, so the role and database have not yet been provisioned or runtime-verified.

## Next

Copy .env.example to .env, replace both placeholder passwords with different local secrets, then start PostgreSQL and verify that the container reports healthy.

## 2026-12-10 — PostgreSQL started and permissions checked

- The user ran docker compose up -d and reported that PostgreSQL 18.7 reached healthy status.
- The user ran a database privilege query for nexus_identity_app.
- Reported result: rolsuper, rolcreatedb, and rolcreaterole are false; the role can connect to nexus_identity and cannot connect to postgres.
- This verifies local database provisioning and the initial application-role permissions; the Identity Service application itself has not been created.
- No application code was changed.

## Next

Review the Identity Service responsibilities and create its minimal Maven/Spring Boot module as the next M1 implementation step, only after agreeing its structure.

## 2026-12-10 — Identity Maven module registered

- Added services/identity-service as a child module of the root Maven project.
- The user ran mvnw validate; the reactor included the parent POM and Identity Service JAR module, and both reported SUCCESS.
- The module currently contains its Maven POM only; there is no Spring Boot application class or service behavior yet.
- No Java application code was added by this step.


## 2026-12-10 — Executable Identity Service shell

- Added the minimal Spring Boot application to the existing Identity Maven module, with WebMVC and Actuator.
- The Identity module clean verify build completed successfully, and /actuator/health returned UP.
- Updated the root Maven properties to Logback 1.6.8 and Tomcat 11.0.29 in response to dependency vulnerability findings.
- Maven dependency trees confirmed Logback 1.6.8 and Tomcat 11.0.29. The Tomcat tree did not contain OpenWebBeans.
- The service is not yet connected to PostgreSQL. Flyway, the first migration, persistence integration tests, and CI remain pending.
- IntelliJ Package Checker findings should be refreshed. The Maven-resolved versions above are the verification evidence.

## Next

Connect Identity Service to PostgreSQL with its least-privilege role, add Flyway V1 and schema validation, then cover startup and migration with Testcontainers before adding GitHub Actions.

## 2026-12-11 — Identity connected to PostgreSQL

- Added Spring Data JPA, Flyway, Flyway PostgreSQL support, and the PostgreSQL JDBC driver to the Identity module; the JDBC driver is runtime-scoped.
- Pinned Hibernate ORM to 7.4.18.Final and PostgreSQL JDBC to 42.7.15 through root Maven properties after reviewing dependency vulnerability findings.
- Configured the Identity datasource from environment variables, enabled Flyway, and set Hibernate schema handling to validate.
- The user reported mvnw -pl services/identity-service clean verify succeeded after the persistence dependencies were added; Maven reported no test sources to run.
- After configuring the datasource, the user started Identity and reported Actuator health UP, including database connectivity. Credentials remain in the local .env and are not documented or committed.
- No versioned Flyway migration, Testcontainers persistence test, or CI workflow has been added yet.

## Next

Define the first Identity schema migration from the approved domain model, run it against the local database, and inspect its effects. Then add a Testcontainers migration/persistence check and GitHub Actions workflow.

## 2026-12-16 — Initial Identity migration

- Added V1__create_users.sql with the global users table, account status check, and a unique index on lower(btrim(email)).
- The local startup log reports that Flyway validated and applied one migration to the previously empty public schema, reaching version 1.
- Hibernate initialized and Identity started on port 8080. No JPA repositories or entities are implemented yet.
- The index enforces the proposed case-insensitive, trimmed email policy. Duplicate-email behavior has not yet been covered by an automated test.
- The startup log also reports the default open-in-view warning. Revisit this setting when persistence mappings and web behavior are added.
- Testcontainers and CI remain pending.

## Next

Add a Testcontainers integration test that starts PostgreSQL, runs Flyway V1, and verifies the schema and email uniqueness. Then configure GitHub Actions.

## 2026-12-16 — Identity migration integration tests

- Added IdentityMigrationTest using Spring Boot, Testcontainers, and PostgreSQL 18.7.
- Verified that Flyway recorded V1, the users table exists, and equivalent emails are rejected by the unique index.
- The local Maven clean verify run reported 3 tests, 0 failures, 0 errors, 0 skipped, and BUILD SUCCESS.
- Added test dependencies, excluded JSONassert and its android-json dependency, and resolved Commons Codec 1.23.0 and Objenesis 3.6.
- GitHub Actions and verification of the tests in CI remain pending.

## Next

Configure GitHub Actions to run the Maven Wrapper build and Testcontainers tests. Then review the M1 acceptance criteria.

## 2026-12-16 — GitHub Actions configuration

- Added ci.yml to build and verify the Maven project on pushes to main and pull requests targeting main.
- Configured Java 25, Maven caching, and the Maven Wrapper on an Ubuntu runner.
- The local full-reactor clean verify run reported 3 tests passing and BUILD SUCCESS.
- The workflow has not yet been verified on GitHub Actions. The local build does not execute the workflow.

## Next

Push the feature branch and open a pull request to main. Check the GitHub Actions result, then review the remaining M1 acceptance criteria.

## 2026-12-16 — M1 CI verification

- GitHub Actions run 49844640283 passed on pull request 1 at commit 9497275.
- The Ubuntu job started PostgreSQL 18.7 through Testcontainers, applied Flyway V1, and reported 3 tests passing with BUILD SUCCESS.
- Added local build and Identity startup instructions to the README.
- The final pull request checks and merge remain pending after this documentation update.

## Next

Confirm the final pull request checks, merge the feature branch, and begin M2 Identity planning.

## 2026-12-16 — M2 PKCE feasibility

- Added the Spring OAuth2 Authorization Server starter to Identity and test-scoped Spring Security support.
- Added a test-only confidential BFF client requiring PKCE, with a five-minute opaque access token and refresh-token rotation configured.
- Verified OAuth2 metadata, rejection of missing PKCE, issuance of an authorization code with S256, successful code exchange, and rejection of an incorrect verifier.
- The reported module clean verify run passed 9 tests with no failures, errors, or skips. PostgreSQL tests use Testcontainers.
- The authorization tests use a simulated user and test-only security configuration. OIDC, signed JWTs, production login, durable authorization storage, and refresh-token reuse detection remain unverified.

## Next

Continue the Phase 5 feasibility work with OIDC and RS256 signing, followed by persistence, refresh-token lifecycle and revocation tests. Keep production credentials and signing keys out of the repository.
