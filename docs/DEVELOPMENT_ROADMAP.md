\# NEXUS — Development Roadmap



\## 1. Document Information



\*\*Version:\*\* 1.0  

\*\*Date:\*\* 2026-12-07  

\*\*Status:\*\* Initial development roadmap — Subject to continuous improvement.



\## 2. Purpose



This document defines the implementation strategy, development priorities, milestones, dependencies, deliverables, and acceptance criteria for NEXUS.



The roadmap translates the project's functional requirements, non-functional requirements, architectural decisions, domain model, security strategy, and technology stack into an incremental development plan.



The primary objective is to deliver a functional, secure, maintainable, and demonstrable multi-tenant SaaS platform.



Development will prioritize working software, automated testing, architectural consistency, and continuous delivery over unnecessary complexity.



\## 3. Development Objectives



The initial development cycle aims to:



\- Implement a functional multi-tenant business management platform.

\- Establish independent microservice ownership boundaries.

\- Apply Hexagonal Architecture and Domain-Driven Design principles.

\- Implement standards-based authentication and authorization.

\- Enforce organization and resource-level security.

\- Support reliable asynchronous communication.

\- Provide a functional and responsive Angular frontend.

\- Establish automated testing and continuous integration.

\- Demonstrate distributed system reliability through failure recovery tests.

\- Produce a deployable and technically documented portfolio project.



\## 4. Development Principles



Development must follow these principles:



\- Deliver functionality incrementally.

\- Prioritize business value and technical correctness.

\- Implement security from the beginning.

\- Introduce infrastructure only when required.

\- Test business behavior and architectural boundaries.

\- Maintain reproducible development environments.

\- Keep documentation aligned with implementation.

\- Avoid premature optimization.

\- Avoid unnecessary abstractions.

\- Prefer maintainable solutions over technology accumulation.

\- Record significant architectural changes through ADRs.

\- Distinguish planned capabilities from implemented and verified functionality.



\## 5. Priority Classification



\### 5.1 P0 — Core



Capabilities required for the initial functional release.



\- User registration and authentication.

\- Account verification and recovery.

\- Organization management.

\- Organization invitations and memberships.

\- Organization-scoped RBAC.

\- Tenant and resource isolation.

\- Customer management.

\- Project management.

\- Task management.

\- Task assignments and comments.

\- In-app notifications.

\- Basic operational dashboard.

\- Essential audit records.

\- Automated business and security testing.

\- Continuous integration.

\- Reliable publication of critical integration events.



\### 5.2 P1 — Extended



Capabilities that extend the initial platform.



\- Multi-factor authentication.

\- Platform administration.

\- Viewer role.

\- Team management.

\- Advanced workload management.

\- Advanced reporting.

\- Notification preferences.

\- Additional notification channels.

\- Advanced audit capabilities.

\- Internationalization.

\- Distributed session storage where justified.

\- Advanced operational monitoring.



Some P1 security or operational controls may become mandatory before a public production deployment.



\### 5.3 P2 — Future



Capabilities outside the initial implementation scope.



\- Subscription management and billing.

\- Workflow automation.

\- AI-assisted business operations.

\- External integrations.

\- Native mobile applications.

\- Custom organizational roles.

\- Advanced analytics.

\- Dedicated tenant infrastructure.

\- Kubernetes-based deployment.

\- CDC-based event publication.



Future capabilities must be evaluated according to actual requirements.



\## 6. Roadmap Overview



| Phase | Name | Initial Status |

|---|---|---|

| 0 | Product Vision and Requirements | Documented |

| 1 | Architecture and Security | Documented |

| 2 | Technology Stack Definition | Documented |

| 3 | Documentation Finalization | In progress |

| 4 | Infrastructure Setup | Planned |

| 5 | Identity Service | In progress |

| 6 | Organization Service | Planned |

| 7 | API Gateway, BFF and Angular Foundation | Planned |

| 8 | CRM Service | Planned |

| 9 | Project Service | Planned |

| 10 | Event-Driven Architecture and Notification Service | Planned |

| 11 | Frontend Completion | Planned |

| 12 | Production Readiness | Planned |

| 13 | Deployment and Portfolio | Planned |



A documented phase does not imply that its corresponding functionality has been implemented or verified.



\## 7. Phase 0 — Product Vision and Requirements



\*\*Status:\*\* Documented.



\### Objectives



\- Define the product vision.

\- Identify the target audience.

\- Establish the initial business scope.

\- Define functional and non-functional requirements.

\- Classify implementation priorities.



\### Deliverables



\- PROJECT\_VISION.md

\- FUNCTIONAL\_REQUIREMENTS.md

\- NON\_FUNCTIONAL\_REQUIREMENTS.md



\### Completion Criteria



\- Product objectives are defined.

\- Target users are identified.

\- Core business capabilities are documented.

\- Initial release priorities are established.

\- Non-functional requirements are documented.



Requirements remain subject to refinement during implementation.



\## 8. Phase 1 — Architecture and Security



\*\*Status:\*\* Documented.



\### Objectives



\- Establish service boundaries.

\- Define data ownership.

\- Design the domain model.

\- Define authentication and authorization strategies.

\- Establish tenant isolation.

\- Document architectural trade-offs.



\### Deliverables



\- SYSTEM\_ARCHITECTURE.md

\- DOMAIN\_MODEL.md

\- SECURITY.md

\- ADR-001 through ADR-008.



\### Architectural Baseline



\- Microservices.

\- Hexagonal Architecture.

\- Domain-Driven Design.

\- Shared-schema multi-tenancy.

\- Database per Service.

\- REST and Kafka communication.

\- OAuth 2.0 and OpenID Connect.

\- Organization-scoped RBAC.

\- API Gateway and Backend for Frontend.

\- Transactional Outbox and Idempotent Consumers.



\### Completion Criteria



\- Major architectural decisions are documented.

\- Service responsibilities are established.

\- Security boundaries are defined.

\- Architectural risks and trade-offs are identified.

\- Implementation validation requirements are documented.



\## 9. Phase 2 — Technology Stack Definition



\*\*Status:\*\* Documented — Compatibility validation pending.



\### Objectives



\- Establish the initial technology baseline.

\- Select compatible framework versions.

\- Define build and dependency management.

\- Select testing and infrastructure tools.

\- Identify technologies intentionally deferred.



\### Deliverable



\- TECHNOLOGY\_STACK.md



\### Completion Criteria



\- The proposed backend stack is documented.

\- The proposed frontend stack is documented.

\- Database and messaging technologies are selected.

\- Testing tools are identified.

\- Dependency management policies are defined.



Actual compatibility must be verified during infrastructure setup.



\## 10. Phase 3 — Documentation Finalization



\*\*Status:\*\* Complete for M1 readiness.



\*\*Priority:\*\* P0.



\### Objectives



\- Consolidate the initial planning documentation.

\- Resolve inconsistencies between architectural documents.

\- Establish a reliable development tracking mechanism.



\### Tasks



\- \[x] Draft DEVELOPMENT\_ROADMAP.md.

\- [x] Review SYSTEM\_ARCHITECTURE.md against accepted ADRs for contradictions that block M1; track later-phase decisions in their implementation phases.

\- [x] Align tenant-owned public API routes under the organization context; keep internal service communication private and separately authenticated.

\- [x] Confirm the BFF owns browser sessions and limited frontend composition; business services retain business rules and data.

\- [x] Keep in-app notifications P0; defer event infrastructure and Outbox implementation to the event-driven milestone, while requiring Outbox for critical events there.

\- [x] Keep initial dashboard read composition in the BFF; each service owns its audit records.

\- [x] Align browser authentication with the BFF session model and require service-side authorization for organization resources.

\- [x] Review domain ownership boundaries needed for M1; revalidate detailed domain invariants when each service is implemented.

\- \[ ] Create DEVELOPMENT\_LOG.md.

\- [x] Update README.md with the current implementation state and next milestone.

\- [x] Commit the documentation changes.



\### Deliverables



\- Updated architecture documentation.

\- Initial development roadmap.

\- Development log.

\- Updated project README.



\### Acceptance Criteria



\- No known unresolved architectural contradictions prevent implementation.

\- The roadmap reflects the agreed project scope.

\- Pending technical decisions are explicitly identified.

\- Documentation accurately distinguishes design from implementation.

\- The next development tasks are clearly defined.



\## 11. Phase 4 — Infrastructure Setup



\*\*Status:\*\* In progress.



\*\*Priority:\*\* P0.



\### Objectives



Establish a reproducible development environment and create a minimal, executable Identity Service shell. M1 proves the build, database, migration, test, and CI foundations; it does not implement login.



\### Dependencies



\- Phase 3 completion.

\- Access to the project repository.

\- Required local development tools.



\### Tasks



\#### Development Environment



\- [x] Install and verify Java 25 LTS.

\- [x] Verify Git and Docker availability.

\- [x] Verify Docker Compose.

\- [x] Validate Maven and Java compatibility.

\- [x] Document local development prerequisites.



\#### Maven Foundation



\- [x] Create the root Maven parent project using the Spring Boot parent.

\- [x] Configure Spring Boot dependency management through the Spring Boot parent.

\- [x] Defer the Spring Cloud BOM until a Spring Cloud component is introduced; do not add unused platform dependencies in M1.

\- [x] Configure the Java compilation baseline for Java 25.

\- [x] Generate Maven Wrapper pinned to Maven 3.9.16.

\- [x] Inherit common build plugin management from the Spring Boot parent.

\- [x] Validate dependency resolution with the Maven Wrapper.



\#### Infrastructure



\- [x] Create the root Compose configuration for the local PostgreSQL service.

\- [x] Configure the pinned PostgreSQL 18.7 image, loopback-only port, health check, and persistent volume.

\- [x] Provision the Identity Service database and database identity; add other service databases with their respective services in later milestones.

\- [x] Define the Identity Service database identity with least privilege in the first-start initialization script.

\- [x] Verify the Identity Service role is not a superuser, cannot create databases or roles, can connect to its own database, and cannot connect to postgres; repeat cross-service checks when other service databases exist.

\- [x] Configure a named persistent volume using the PostgreSQL 18 data mount path.

\- [x] Create .env.example with placeholders for local-only credentials and the port.

\- [x] Keep .env ignored by Git; only the placeholder template is tracked.

\- [x] Add a PostgreSQL readiness health check to Compose.



\#### Initial Identity Service



\- [x] Add services/identity-service as a child Maven module and confirm that the Maven reactor validates both the root and Identity module.

\- [x] Initialize a minimal Spring Boot application in that module. Keep it inside the root Maven build.

\- [x] Establish only the package skeleton needed for the initial application. Add domain and use-case adapters when corresponding behavior is implemented.

\- \[x] Configure database connectivity using the least-privilege application role and confirm startup health.

\- \[x] Configure Flyway with PostgreSQL support.

\- \[x] Create and apply V1 to the local Identity database.

\- \[x] Enable Hibernate schema validation (ddl-auto: validate) where applicable.

\- \[x] Configure Spring Boot Actuator.

\- [x] Add and run a Testcontainers integration check for V1, the users table, and email uniqueness locally.



\#### Continuous Integration



\- \[x] Configure GitHub Actions.

\- \[x] Configure Maven Wrapper execution.

\- \[x] Configure automated compilation and tests.

\- \[x] Verify Testcontainers execution in CI.

\- \[x] Document the build and startup commands.



\### Deliverables



\- Root pom.xml.

\- Maven Wrapper.

\- Docker Compose configuration.

\- PostgreSQL initialization configuration.

\- Environment variable template.

\- Executable Identity Service shell (no user login, OAuth authorization server, or production authentication flow).

\- Initial Flyway migration.

\- Initial integration tests.

\- Functional CI workflow.



\### Acceptance Criteria



\- The repository can be cloned and configured using documented instructions.

\- PostgreSQL and the Identity Service database start with the documented local configuration.

\- The minimal Identity Service starts and exposes the configured health endpoints.

\- Database migrations execute correctly.

\- The Identity Service database identity has only its intended database privileges.

\- Health endpoints report the expected status.

\- Maven builds complete successfully.

\- The applicable Maven and Testcontainers checks pass locally and in CI.

\- No credentials are committed to the repository.



\### Milestone



M1 — Reproducible Development Foundation.

M1 excludes functional authentication/login, organization RBAC, Gateway/BFF implementation, Angular, Kafka, and Outbox code. Those belong to later milestones.



\## 12. Phase 5 — Identity Service



\*\*Status:\*\* In progress.



\*\*Priority:\*\* P0.



\### Objectives



Implement global user identity, account lifecycle, authentication, and authorization server capabilities.



\### Dependencies



\- Functional infrastructure foundation.

\- PostgreSQL and Flyway.

\- Validated Spring Security dependencies.



\### Tasks



\#### Security Feasibility Validation



\- \[ ] Validate the selected Spring authorization server implementation.

- [x] Verify Authorization Code Flow with PKCE in test-only configuration (S256, missing challenge and incorrect verifier).

\- \[ ] Evaluate persistent OAuth authorization storage.

\- \[ ] Validate refresh token rotation capabilities.

\- \[ ] Evaluate token family reuse detection.

\- \[ ] Define account and session revocation semantics.

\- \[ ] Evaluate framework limitations before implementing custom extensions.



If the proposed identity architecture cannot satisfy the security requirements reliably, the decision must be reviewed before proceeding.



\#### Domain and Application



\- \[ ] Implement the User aggregate.

\- \[ ] Implement email and credential-related value objects.

\- \[ ] Implement account lifecycle transitions.

\- \[ ] Implement user registration.

\- \[ ] Implement email verification.

\- \[ ] Implement account profile management.

\- \[ ] Implement password change and recovery.

\- \[ ] Implement account suspension and deactivation policies.



\#### Persistence



\- \[ ] Create identity database migrations.

\- \[ ] Implement persistence entities and mappings.

\- \[ ] Implement repository ports and adapters.

\- \[ ] Enforce unique normalized email addresses.

\- \[ ] Implement secure credential persistence.

\- \[ ] Implement required authorization persistence.



\#### Authentication



\- \[ ] Configure Spring Security.

\- \[ ] Configure Argon2id password hashing.

\- \[ ] Configure OAuth client registration.

\- \[ ] Configure OpenID Connect.

\- \[ ] Configure authorization code handling.

\- \[ ] Configure PKCE.

\- \[ ] Implement RS256 signing key management.

\- \[ ] Expose the required JWKS endpoint.

\- \[ ] Configure access token claims and validation policies.



\#### Session Management



\- \[ ] Implement refresh token lifecycle.

\- \[ ] Implement refresh token rotation.

\- \[ ] Implement session expiration.

\- \[ ] Implement token reuse detection.

\- \[ ] Implement session revocation.

\- \[ ] Implement account status validation.

\- \[ ] Implement authentication-related audit records.



\#### Account Communication



\- \[ ] Select an email delivery mechanism.

\- \[ ] Implement secure account verification delivery.

\- \[ ] Implement password recovery delivery.

\- \[ ] Provide controlled development email testing.



\#### Testing



\- \[ ] Domain unit tests.

\- \[ ] Application use case tests.

\- \[ ] Persistence integration tests.

\- \[ ] Authentication integration tests.

\- \[ ] OAuth and OIDC flow tests.

\- \[ ] Token lifecycle tests.

\- \[ ] Revocation tests.

\- \[ ] Architecture tests.



\### Deliverables



\- Functional Identity Service.

\- User registration and account lifecycle.

\- Standards-based authorization server.

\- Secure credential management.

\- Verified token issuance and validation.

\- Session management.

\- API documentation.

\- Automated security tests.



\### Acceptance Criteria



\- Users can register and verify their accounts.

\- Valid users can authenticate.

\- Invalid credentials are rejected.

\- Passwords are never stored in plaintext.

\- OAuth authorization codes cannot be reused.

\- Access tokens satisfy the defined security profile.

\- Expired and invalid tokens are rejected.

\- Refresh and session lifecycle behavior is verified.

\- Account suspension and revocation follow documented security semantics.

\- Automated tests pass.



\### Milestone



M2 — Functional Identity and Authentication.



\## 13. Phase 6 — Organization Service



\*\*Status:\*\* Planned.



\*\*Priority:\*\* P0.



\### Objectives



Implement organizations, memberships, invitations, organizational authorization, and tenant boundaries.



\### Dependencies



\- Identity Service.

\- Authenticated user identities.

\- Service-to-service authentication contracts.



\### Tasks



\#### Organization Management



\- \[ ] Implement the Organization aggregate.

\- \[ ] Implement organization creation.

\- \[ ] Implement organization configuration.

\- \[ ] Create the initial owner membership atomically.

\- \[ ] Implement organization lifecycle rules.



\#### Membership Management



\- \[ ] Implement the OrganizationMember aggregate.

\- \[ ] Implement member invitation.

\- \[ ] Implement invitation acceptance and expiration.

\- \[ ] Implement secure invitation token handling.

\- \[ ] Implement membership suspension and removal.

\- \[ ] Support users belonging to multiple organizations.



\#### Authorization



\- \[ ] Implement predefined organizational roles.

\- \[ ] Implement role-to-permission mappings.

\- \[ ] Implement permission validation.

\- \[ ] Implement role assignment restrictions.

\- \[ ] Implement last active owner protection.

\- \[ ] Implement ownership transfer.

\- \[ ] Expose restricted internal authorization APIs.



\#### Persistence and Security



\- \[ ] Create organization database migrations.

\- \[ ] Implement tenant-scoped persistence.

\- \[ ] Implement membership uniqueness constraints.

\- \[ ] Implement concurrency protections.

\- \[ ] Implement organization audit records.



\#### Testing



\- \[ ] Organization domain tests.

\- \[ ] Membership lifecycle tests.

\- \[ ] Role assignment tests.

\- \[ ] Privilege escalation tests.

\- \[ ] Cross-tenant isolation tests.

\- \[ ] Concurrent owner modification tests.

\- \[ ] Internal authorization API tests.



\### Deliverables



\- Functional Organization Service.

\- Organization and membership management.

\- Invitation workflow.

\- Predefined RBAC model.

\- Internal authorization contracts.

\- Tenant isolation tests.



\### Acceptance Criteria



\- An authenticated user can create an organization.

\- The initial owner membership is created atomically.

\- Users can belong to multiple organizations.

\- Roles remain independent between organizations.

\- Unauthorized role assignments are rejected.

\- The last active owner cannot be removed or demoted.

\- Suspended memberships cannot perform unauthorized operations.

\- Cross-tenant access is rejected.

\- Authorization failures are handled predictably.



\### Milestone



M3 — Multi-Tenant Organizations and RBAC.



\## 14. Phase 7 — API Gateway, BFF and Angular Foundation



\*\*Status:\*\* Planned.



\*\*Priority:\*\* P0.



\### Objectives



Establish secure browser authentication and the initial frontend application.



\### Dependencies



\- Identity Service.

\- Organization Service.

\- Validated OAuth and OIDC contracts.



\### Tasks



\#### API Gateway



\- \[ ] Initialize the Gateway module.

\- \[ ] Configure Spring Cloud Gateway.

\- \[ ] Configure explicit service routes.

\- \[ ] Configure trusted downstream destinations.

\- \[ ] Configure request timeouts.

\- \[ ] Configure trusted header handling.

\- \[ ] Prevent unintended internal endpoint exposure.



\#### Backend for Frontend



\- \[ ] Register the confidential BFF OAuth client.

\- \[ ] Implement OIDC login.

\- \[ ] Configure server-side session management.

\- \[ ] Implement secure session cookies.

\- \[ ] Implement session-bound CSRF protection.

\- \[ ] Implement server-side token storage.

\- \[ ] Implement Token Relay.

\- \[ ] Implement coordinated token refresh.

\- \[ ] Implement session information endpoint.

\- \[ ] Implement logout and revocation coordination.



\#### Angular Foundation



\- \[ ] Initialize the Angular application.

\- \[ ] Configure the selected frontend toolchain.

\- \[ ] Configure Angular Material.

\- \[ ] Establish feature-based application structure.

\- \[ ] Configure application routing.

\- \[ ] Implement authentication session handling.

\- \[ ] Implement login and logout navigation.

\- \[ ] Implement CSRF request integration.

\- \[ ] Implement authenticated application layout.

\- \[ ] Implement organization selection.

\- \[ ] Implement organization creation and invitation acceptance interfaces.

\- \[ ] Configure frontend error handling.



\#### Testing



\- \[ ] Gateway routing tests.

\- \[ ] Browser session tests.

\- \[ ] CSRF tests.

\- \[ ] Token relay tests.

\- \[ ] Concurrent refresh tests.

\- \[ ] Angular unit tests.

\- \[ ] Initial browser end-to-end authentication tests.



\### Deliverables



\- Functional API Gateway and BFF.

\- Initial Angular application.

\- Browser authentication workflow.

\- Organization selection interface.

\- Secure frontend-to-backend communication.



\### Acceptance Criteria



\- A user can authenticate through the browser.

\- OAuth tokens remain server-side.

\- Protected API requests require a valid session.

\- State-changing browser requests enforce CSRF protection.

\- Downstream services independently validate access tokens.

\- Users can select an authorized organization.

\- Unauthorized organization access is rejected.

\- Logout invalidates the appropriate session state.

\- A complete browser authentication workflow can be demonstrated.



\### Milestone



M4 — First Interactive Application.



\## 15. Phase 8 — CRM Service



\*\*Status:\*\* Planned.



\*\*Priority:\*\* P0.



\### Objectives



Implement tenant-owned customer management capabilities.



\### Dependencies



\- Organization authorization contracts.

\- Gateway routing.

\- Authenticated user context.



\### Tasks



\- \[ ] Initialize CRM Service.

\- \[ ] Implement Customer aggregate.

\- \[ ] Implement CustomerContact model.

\- \[ ] Implement customer creation.

\- \[ ] Implement customer retrieval.

\- \[ ] Implement customer updates.

\- \[ ] Implement customer lifecycle transitions and archival.

\- \[ ] Implement customer contact management.

\- \[ ] Implement filtering, search, and pagination.

\- \[ ] Implement tenant-scoped repositories.

\- \[ ] Implement customer-specific authorization.

\- \[ ] Implement internal customer reference validation API.

\- \[ ] Implement customer activity and audit records.

\- \[ ] Define required CRM integration event contracts.

\- \[ ] Implement outbox persistence when reliable publication becomes necessary.

\- \[ ] Implement Angular customer list and detail interfaces.

\- \[ ] Implement customer creation and editing forms.

\- \[ ] Implement unit and integration tests.

\- \[ ] Implement cross-tenant access tests.



\### Deliverables



\- Functional CRM Service.

\- Customer and contact management.

\- Documented REST contracts.

\- Angular CRM feature.

\- Tenant-aware persistence.

\- Automated business and security tests.



\### Acceptance Criteria



\- Authorized users can manage customers.

\- Customers belong to exactly one organization.

\- Search, filtering, and pagination preserve tenant isolation.

\- Archived customers follow the defined lifecycle rules.

\- Unauthorized customer access is rejected.

\- Required customer reference validation is available to other services.

\- The CRM workflow can be demonstrated through Angular.



\## 16. Phase 9 — Project Service



\*\*Status:\*\* Planned.



\*\*Priority:\*\* P0.



\### Objectives



Implement project and task management with explicit business rules and cross-service references.



\### Dependencies



\- Organization Service.

\- CRM Service.

\- Internal authorization and reference validation contracts.



\### Tasks



\#### Project Management



\- \[ ] Initialize Project Service.

\- \[ ] Implement Project aggregate.

\- \[ ] Implement project creation.

\- \[ ] Implement customer association.

\- \[ ] Implement project membership.

\- \[ ] Implement project lifecycle transitions.

\- \[ ] Implement project archival.

\- \[ ] Implement project filtering and pagination.

\- \[ ] Implement project progress calculation.



\#### Task Management



\- \[ ] Implement Task aggregate.

\- \[ ] Implement standalone and project-associated tasks.

\- \[ ] Implement task creation and modification.

\- \[ ] Implement task assignments.

\- \[ ] Implement task priorities.

\- \[ ] Implement task deadlines.

\- \[ ] Implement task lifecycle transitions.

\- \[ ] Implement task completion and reopening.

\- \[ ] Implement task comments.

\- \[ ] Implement task filtering and search.

\- \[ ] Implement task activity and audit records.



\#### Cross-Service Integration



\- \[ ] Implement organization membership validation.

\- \[ ] Implement customer reference validation.

\- \[ ] Enforce cross-tenant relationship restrictions.

\- \[ ] Implement required local database constraints.

\- \[ ] Define project and task integration event contracts.

\- \[ ] Persist required integration events transactionally.



\#### Frontend



\- \[ ] Implement project list and detail interfaces.

\- \[ ] Implement project creation and editing.

\- \[ ] Implement task list and management interfaces.

\- \[ ] Implement assignment controls.

\- \[ ] Implement task comments.

\- \[ ] Implement status and progress visualization.



\#### Testing



\- \[ ] Domain invariant tests.

\- \[ ] Project lifecycle tests.

\- \[ ] Task lifecycle tests.

\- \[ ] Assignment validation tests.

\- \[ ] Concurrent modification tests.

\- \[ ] Cross-service reference tests.

\- \[ ] Resource authorization tests.

\- \[ ] Tenant isolation tests.



\### Deliverables



\- Functional Project Service.

\- Project and task management.

\- Employee assignment workflows.

\- Angular project and task features.

\- Business and integration tests.



\### Acceptance Criteria



\- Authorized users can create and manage projects.

\- Project customer references are validated.

\- Invalid cross-tenant associations are rejected.

\- Only eligible members can receive new task assignments.

\- Business lifecycle rules are enforced.

\- Concurrent updates are handled according to the defined consistency strategy.

\- Project progress is calculated consistently.

\- Project and task workflows can be demonstrated through Angular.



\### Milestone



M5 — Core Business Management.



\## 17. Phase 10 — Event-Driven Architecture and Notification Service



\*\*Status:\*\* Planned.



\*\*Priority:\*\* P0.



\### Objectives



Implement reliable asynchronous communication and in-app notification processing.



\### Dependencies



\- Event-producing business capabilities.

\- Versioned integration event contracts.

\- PostgreSQL infrastructure.



\### Tasks



\#### Kafka Infrastructure



\- \[ ] Configure Kafka through Docker Compose.

\- \[ ] Configure KRaft.

\- \[ ] Configure approved topics.

\- \[ ] Validate producer and consumer connectivity.

\- \[ ] Establish event serialization and schema validation.

\- \[ ] Establish stable partition keys.

\- \[ ] Configure consumer groups.



\#### Transactional Outbox



\- \[ ] Finalize the outbox persistence model.

\- \[ ] Implement outbox migrations.

\- \[ ] Implement integration event mapping.

\- \[ ] Implement atomic business and event persistence.

\- \[ ] Implement Polling Publisher.

\- \[ ] Prevent overlapping publisher executions.

\- \[ ] Implement publication acknowledgments.

\- \[ ] Implement retry and backoff policies.

\- \[ ] Implement failed event recovery.

\- \[ ] Implement ordering requirements where applicable.

\- \[ ] Implement published-event cleanup.



\#### Notification Service



\- \[ ] Initialize Notification Service.

\- \[ ] Implement Notification aggregate.

\- \[ ] Implement Kafka consumers.

\- \[ ] Implement Transactional Inbox.

\- \[ ] Implement processed-event persistence.

\- \[ ] Implement duplicate notification prevention.

\- \[ ] Implement notification recipient validation.

\- \[ ] Implement notification retrieval.

\- \[ ] Implement read and unread status.

\- \[ ] Implement notification pagination.

\- \[ ] Implement Dead Letter Topic handling.

\- \[ ] Implement Angular notification interface.



\#### Reliability Testing



\- \[ ] Test atomic business and outbox persistence.

\- \[ ] Test business transaction rollback.

\- \[ ] Test Kafka unavailability.

\- \[ ] Test publisher recovery.

\- \[ ] Test duplicate publication.

\- \[ ] Test duplicate event consumption.

\- \[ ] Test consumer failure before and after database commit.

\- \[ ] Test concurrent duplicate processing.

\- \[ ] Test tenant isolation during asynchronous processing.



\### Deliverables



\- Functional Kafka infrastructure.

\- Transactional Outbox implementation.

\- Polling Publisher.

\- Idempotent Consumers.

\- Notification Service.

\- In-app notification interface.

\- Failure recovery integration tests.



\### Acceptance Criteria



\- Critical business changes and outbox records commit atomically.

\- Temporary Kafka failures do not silently discard committed events.

\- Pending events remain recoverable.

\- Duplicate deliveries do not create duplicate protected notifications.

\- Consumer offsets are confirmed only after safe processing.

\- Failed events remain observable and recoverable.

\- Notifications respect organization and recipient boundaries.

\- A complete task assignment notification workflow can be demonstrated.



\### Milestone



M6 — Reliable Event-Driven Communication.



\## 18. Phase 11 — Frontend Completion



\*\*Status:\*\* Planned.



\*\*Priority:\*\* P0.



\### Objectives



Complete the initial user experience and integrate all core business capabilities.



Frontend development must occur incrementally throughout the preceding business phases.



This phase consolidates and improves the existing functionality rather than starting the frontend from scratch.



\### Tasks



\- \[ ] Complete application navigation.

\- \[ ] Complete organization switching.

\- \[ ] Complete employee and membership management.

\- \[ ] Complete customer management interfaces.

\- \[ ] Complete project management interfaces.

\- \[ ] Complete task management interfaces.

\- \[ ] Complete notification interfaces.

\- \[ ] Implement basic organization dashboard.

\- \[ ] Implement authorized API composition.

\- \[ ] Implement loading and empty states.

\- \[ ] Implement validation and error messages.

\- \[ ] Implement responsive layouts.

\- \[ ] Review accessibility requirements.

\- \[ ] Review frontend security.

\- \[ ] Implement representative Playwright tests.



\### Deliverables



\- Integrated Angular application.

\- Basic operational dashboard.

\- Responsive business management interfaces.

\- Frontend unit tests.

\- End-to-end test suite.



\### Acceptance Criteria



\- Core business workflows are accessible through the frontend.

\- Organization switching preserves tenant context.

\- Users can only perform authorized operations.

\- Dashboard data respects resource and organization permissions.

\- Partial dependency failures are represented accurately.

\- Essential workflows pass browser end-to-end tests.

\- Accessibility and usability limitations are documented.



\### Milestone



M7 — Functional Core Product.



\## 19. Phase 12 — Production Readiness



\*\*Status:\*\* Planned.



\*\*Priority:\*\* P0 for the intended public deployment.



\### Objectives



Validate the platform's security, reliability, performance, and operational readiness.



This phase completes cross-cutting hardening work. Security, testing, and observability must already be addressed incrementally during earlier phases.



\### Tasks



\#### Security



\- \[ ] Review authentication and authorization configuration.

\- \[ ] Review signing key management.

\- \[ ] Review token and session storage.

\- \[ ] Verify tenant isolation across all services.

\- \[ ] Verify internal communication security.

\- \[ ] Configure production TLS.

\- \[ ] Review database permissions.

\- \[ ] Configure Kafka authentication and authorization.

\- \[ ] Review rate limiting.

\- \[ ] Review privileged account protection and MFA requirements.

\- \[ ] Review data protection and retention procedures.

\- \[ ] Resolve high-risk security findings or document approved exceptions.



\#### Observability



\- \[ ] Configure structured logging.

\- \[ ] Verify correlation identifier propagation.

\- \[ ] Configure Prometheus metrics collection.

\- \[ ] Configure Grafana dashboards.

\- \[ ] Configure distributed tracing where appropriate.

\- \[ ] Monitor Kafka consumer lag.

\- \[ ] Monitor outbox backlog.

\- \[ ] Monitor service health and error rates.

\- \[ ] Establish relevant operational alerts.



\#### DevSecOps



\- \[ ] Configure dependency update automation.

\- \[ ] Configure applicable static analysis.

\- \[ ] Configure dependency vulnerability scanning.

\- \[ ] Configure container image scanning.

\- \[ ] Generate software bills of materials.

\- \[ ] Review GitHub Actions security.

\- \[ ] Review secret management.



\#### Performance and Reliability



\- \[ ] Define representative workloads.

\- \[ ] Establish performance measurement criteria.

\- \[ ] Execute API performance tests.

\- \[ ] Review database indexes.

\- \[ ] Test dependency failures.

\- \[ ] Test application recovery.

\- \[ ] Define backup retention.

\- \[ ] Define recovery objectives.

\- \[ ] Test database restoration.

\- \[ ] Document distributed reconciliation procedures.



\#### Quality Assurance



\- \[ ] Execute the complete automated test suite.

\- \[ ] Review critical business logic coverage.

\- \[ ] Execute end-to-end business workflows.

\- \[ ] Execute security regression tests.

\- \[ ] Review known defects.

\- \[ ] Validate deployment configuration.



\### Acceptance Criteria



\- Core security controls have been implemented and verified.

\- Relevant tenant isolation tests pass.

\- Critical business workflows pass end-to-end tests.

\- Performance is measured against documented workloads.

\- Recovery procedures have been tested.

\- Operational limitations are documented.

\- Required production secrets are protected.

\- The deployment satisfies the defined release security gates.



Completing this phase does not constitute a formal security certification or regulatory compliance guarantee.



\### Milestone



M8 — Release Candidate.



\## 20. Phase 13 — Deployment and Portfolio



\*\*Status:\*\* Planned.



\*\*Priority:\*\* P0 for portfolio release.



\### Objectives



Deploy a demonstrable version of NEXUS and present its technical capabilities accurately.



\### Tasks



\- \[ ] Select the hosting environment.

\- \[ ] Configure the deployment infrastructure.

\- \[ ] Configure domain and HTTPS.

\- \[ ] Build versioned container images.

\- \[ ] Configure production or demonstration environment variables.

\- \[ ] Configure deployment automation.

\- \[ ] Configure monitoring.

\- \[ ] Validate the deployed application.

\- \[ ] Create fictional demonstration data.

\- \[ ] Establish safe demo account restrictions.

\- \[ ] Update the project README.

\- \[ ] Update architectural diagrams.

\- \[ ] Document local startup instructions.

\- \[ ] Publish verified API documentation where appropriate.

\- \[ ] Document implemented features and known limitations.

\- \[ ] Create a demonstration video.

\- \[ ] Add NEXUS to the developer portfolio.

\- \[ ] Create the initial release tag.



\### Deliverables



\- Deployed demonstration application.

\- Reproducible development environment.

\- Updated GitHub repository.

\- Architecture and API documentation.

\- Demonstration video.

\- Portfolio project entry.

\- Initial versioned release.



\### Acceptance Criteria



\- The intended demonstration workflows are available.

\- Demonstration data contains no real customer information.

\- Public access is appropriately restricted.

\- Deployment and startup instructions are reproducible.

\- The documented capabilities match the actual implementation.

\- Known security, performance, and scalability limitations are disclosed.



\### Milestone



M9 — NEXUS v1.0.0 Portfolio Release.



\## 21. Milestone Overview



| Milestone | Outcome | Completion Phase |

|---|---|---|

| M1 | Reproducible development foundation | 4 |

| M2 | Functional identity and authentication | 5 |

| M3 | Multi-tenant organizations and RBAC | 6 |

| M4 | First interactive Angular application | 7 |

| M5 | Core business management | 9 |

| M6 | Reliable event-driven communication | 10 |

| M7 | Functional core product | 11 |

| M8 | Release candidate | 12 |

| M9 | Portfolio release | 13 |



Each milestone must produce an independently reviewable technical outcome.



\## 22. High-Level Dependency Graph



&#x20;   Documentation Finalization

&#x20;               |

&#x20;       Infrastructure Setup

&#x20;               |

&#x20;         Identity Service

&#x20;               |

&#x20;       Organization Service

&#x20;               |

&#x20;       Gateway / BFF / Angular

&#x20;               |

&#x20;           CRM Service

&#x20;               |

&#x20;         Project Service

&#x20;               |

&#x20;      Event-Driven Architecture

&#x20;               |

&#x20;      Notification Service

&#x20;               |

&#x20;       Frontend Completion

&#x20;               |

&#x20;       Production Readiness

&#x20;               |

&#x20;           Deployment



The graph represents the primary implementation sequence.



Testing, frontend development, documentation, security, and observability must occur incrementally throughout the development process.



Kafka and outbox infrastructure may be introduced earlier when required by business workflows.



\## 23. Estimated Development Schedule



The following schedule represents an initial planning estimate for approximately 20 development hours per week.



| Development Area | Indicative Weeks |

|---|---|

| Infrastructure foundation | Week 1 |

| Identity Service | Weeks 2–4 |

| Organization Service | Weeks 5–6 |

| Gateway, BFF and Angular foundation | Weeks 7–8 |

| CRM Service | Week 9 |

| Project Service | Weeks 10–11 |

| Kafka and Notification Service | Weeks 12–13 |

| Frontend completion | Week 14 |

| Production readiness | Week 15 |

| Deployment and portfolio | Week 16 |



The initial estimate represents approximately 320 development hours.



This estimate is not a delivery commitment.



Actual implementation time may increase due to security requirements, framework limitations, integration defects, testing effort, and operational complexity.



Identity Service, BFF security, and production readiness require particular attention during schedule reassessment.



Scope and schedule must be reviewed after each milestone.



\## 24. Backlog Management



Development work should be organized through GitHub Issues and, where useful, GitHub Projects.



Each issue should include:



\- A descriptive title.

\- Relevant implementation phase.

\- Business or technical objective.

\- Priority.

\- Dependencies.

\- Acceptance criteria.

\- Expected testing requirements.



Suggested issue labels:



\- priority:P0

\- priority:P1

\- priority:P2

\- backend

\- frontend

\- infrastructure

\- security

\- testing

\- documentation

\- bug

\- technical-debt



Work items should be sufficiently small to implement, review, and verify independently.



Large features should be divided into smaller tasks.



\## 25. Development Workflow



Each development task should follow this sequence:



1\. Select the corresponding backlog item.

2\. Review applicable requirements and architectural decisions.

3\. Define acceptance criteria.

4\. Implement the functionality.

5\. Implement or update automated tests.

6\. Execute the required validation.

7\. Review code and security implications.

8\. Update affected documentation.

9\. Create a descriptive commit.

10\. Update the development log.

11\. Push the changes to the repository.



Failures and discovered limitations must be recorded rather than hidden.



\## 26. Branching Strategy



NEXUS will initially use a lightweight trunk-based development approach.



The main branch must represent the latest integrated project state.



Short-lived branches may be created for isolated changes.



Examples:



\- feature/identity-registration

\- feature/organization-membership

\- fix/task-authorization

\- chore/docker-infrastructure

\- docs/architecture-review



Branches should remain small and short-lived.



Changes must be integrated after the required validation has completed.



A permanent develop branch is not required for the initial single-developer workflow.



Pull requests should be used for significant features, architectural changes, and security-sensitive modifications where practical.



Main branch protection and required CI checks should be configured when supported by the repository configuration.



\## 27. Commit Convention



The project will use Conventional Commits.



Format:



&#x20;   type(scope): description



Commit messages must be written in English.



Supported types include:



\- feat

\- fix

\- docs

\- refactor

\- test

\- build

\- ci

\- chore

\- perf

\- style

\- revert



Examples:



&#x20;   chore(infrastructure): configure PostgreSQL development environment



&#x20;   build(maven): configure parent project and dependency management



&#x20;   feat(identity): implement user registration



&#x20;   test(organization): verify tenant isolation



&#x20;   feat(project): implement task assignment



&#x20;   feat(messaging): implement transactional outbox publisher



&#x20;   fix(notification): prevent duplicate event processing



&#x20;   ci(github): configure integration test workflow



Commits should represent coherent, reviewable units of work.



Secrets, credentials, generated build outputs, and unnecessary local configuration must not be committed.



\## 28. Definition of Ready



A task is ready for development when:



\- Its objective is understood.

\- Its priority is defined.

\- Its dependencies are available or explicitly addressed.

\- Relevant business rules are identified.

\- Relevant architectural constraints are understood.

\- Acceptance criteria are established.

\- Required security considerations are identified.



Unresolved implementation details may be investigated through a bounded technical spike.



\## 29. Definition of Done



Apply this checklist in proportion to the task. Documentation-only changes do not need application tests; configuration changes need relevant build or configuration checks; behavior changes need appropriate automated tests.



A development task is complete when:



\- The expected functionality is implemented.

\- Relevant acceptance criteria are satisfied.

\- Business rules are enforced.

\- Applicable security controls are implemented.

\- Tenant isolation is preserved where required.

\- Relevant unit and integration tests are implemented when behavior is changed.

\- Applicable checks pass; if a check does not apply or is not available yet, the task records the evidence used instead.

\- Architectural constraints are respected.

\- Errors are handled consistently.

\- Sensitive information is protected.

\- Affected documentation is updated.

\- The change has been reviewed; in a solo project, this includes a deliberate diff review.

\- Changes are committed.

\- Applicable CI checks pass when a CI workflow exists; otherwise the change passes available local checks and CI is added in M1.



A task is not considered done merely because code has been written.



\## 30. Testing and Quality Gates



Automated quality checks must evolve with the platform.



Initial checks:



\- Java compilation.

\- Domain unit tests.

\- Application unit tests.

\- Persistence integration tests.

\- Architecture validation.



Subsequent checks:



\- REST API integration tests.

\- Authentication and authorization tests.

\- Multi-tenant isolation tests.

\- Kafka integration tests.

\- Idempotency and recovery tests.

\- Angular unit tests.

\- Browser end-to-end tests.

\- Dependency and container security scans.



The initial coverage objective remains at least 80% for critical business logic.



Coverage must not replace meaningful assertions, failure testing, or security validation.



Security-sensitive defects must be resolved before the affected functionality is released.



\## 31. Architectural Change Management



Significant deviations from accepted ADRs must be documented.



Changes may require:



\- An updated architectural document.

\- A new ADR superseding a previous decision.

\- Revised requirements.

\- Updated acceptance criteria.

\- Updated implementation priorities.



The original rationale must remain available for historical traceability.



Architectural changes should be driven by demonstrated requirements rather than technology trends.



\## 32. Development Log



Project progress will be maintained in:



&#x20;   docs/DEVELOPMENT\_LOG.md



Each development entry should record:



\- Date.

\- Completed work.

\- Implemented functionality.

\- Tests executed and actual outcomes.

\- Relevant commits.

\- Architectural decisions.

\- Technical problems encountered.

\- Known limitations.

\- Next development tasks.



Designed, implemented, tested, and deployed functionality must remain distinguishable.



The development log will support project continuity, technical documentation, portfolio preparation, and accurate public progress updates.



\## 33. Project Communication



Public project updates should reflect verifiable progress.



Suitable topics include:



\- Implemented business functionality.

\- Architecture decisions and trade-offs.

\- Development challenges.

\- Technical solutions.

\- Automated testing.

\- Failure recovery demonstrations.

\- Security validation.

\- Deployment milestones.

\- Lessons learned.



Public communications must not claim unverified implementation, test results, performance metrics, or production readiness.



\## 34. Risk Management



| Risk | Potential Impact | Mitigation |

|---|---|---|

| Excessive project scope | Delayed functional release | Prioritize P0 requirements |

| Identity implementation complexity | Security defects and schedule delays | Early framework validation and established protocols |

| Incorrect tenant isolation | Unauthorized data exposure | Scoped repositories, authorization and security tests |

| Dependency incompatibility | Build and runtime failures | Managed dependencies and early integration validation |

| Distributed consistency failures | Lost or duplicated business effects | Transactional Outbox and Idempotent Consumers |

| Excessive infrastructure complexity | Maintenance overhead | Introduce technologies incrementally |

| Frontend integration delays | Reduced demonstrability | Deliver frontend vertical slices throughout development |

| Insufficient testing | Undetected regressions | Automated quality gates |

| Documentation drift | Incorrect architectural understanding | Update documentation during implementation |

| Single-developer workload | Schedule overruns | Small tasks, milestone reviews and scope control |



\## 35. Initial Release Scope



The initial release must support the following representative workflow:



1\. A user registers an account.

2\. The user verifies the account.

3\. The user authenticates.

4\. The user creates an organization.

5\. The organization owner invites another user.

6\. The invited user joins the organization.

7\. An authorized member creates a customer.

8\. An authorized member creates a project.

9\. A project manager creates and assigns a task.

10\. The assigned user receives an in-app notification.

11\. The assigned user updates and completes the task.

12\. The authorized dashboard reflects the resulting business state.

13\. Relevant operations generate audit records.

14\. Unauthorized cross-tenant operations are rejected.



The workflow must be demonstrable through the deployed or locally reproducible application.



P1 and P2 capabilities are not required to complete the initial release unless explicitly promoted by security or business requirements.



\## 36. Success Criteria



The initial NEXUS development cycle will be considered successful when:



\- The platform delivers its defined P0 business capabilities.

\- The core workflows can be demonstrated.

\- Tenant isolation has been verified.

\- Authentication and authorization behavior has been tested.

\- Business services maintain their architectural boundaries.

\- Critical integration events are recoverable.

\- Duplicate event processing is handled safely.

\- Automated tests and CI provide meaningful regression protection.

\- The development environment is reproducible.

\- Documentation accurately represents the implementation.

\- The project can be presented and technically defended in software engineering interviews.



\## 37. Related Documents



\- PROJECT\_VISION.md

\- FUNCTIONAL\_REQUIREMENTS.md

\- NON\_FUNCTIONAL\_REQUIREMENTS.md

\- SYSTEM\_ARCHITECTURE.md

\- DOMAIN\_MODEL.md

\- SECURITY.md

\- TECHNOLOGY\_STACK.md

\- ADR-001 — Microservices Architecture

\- ADR-002 — Hexagonal Architecture

\- ADR-003 — Shared Multi-Tenancy Architecture

\- ADR-004 — Database per Service

\- ADR-005 — Event-Driven Communication

\- ADR-006 — Authentication and Authorization

\- ADR-007 — Backend for Frontend

\- ADR-008 — Transactional Outbox

\- DEVELOPMENT\_LOG.md — Planned.



\## 38. Roadmap Maintenance



This roadmap must be reviewed:



\- After completing each major milestone.

\- When significant technical limitations are discovered.

\- When architectural decisions change.

\- When implementation priorities change.

\- Before a public release.



Progress must be updated according to actual implementation and validation results.



Completed tasks must not be marked as pending, and planned tasks must not be represented as completed.



\## 39. Conclusion



NEXUS will be developed incrementally, with an emphasis on working software, secure business operations, maintainable architecture, automated testing, and reproducible infrastructure.



The roadmap provides direction without preventing necessary technical adaptation.



The project prioritizes engineering quality and demonstrable business functionality over unnecessary technological complexity.



The ultimate goal is to deliver a technically credible software platform that demonstrates practical full-stack development, backend engineering, distributed systems, and software architecture capabilities.



## M2 progress — 2026-12-16

PKCE feasibility was verified in the test environment. The module clean verify reported 9 passing tests. The tests use a simulated user, an in-memory client and opaque access tokens.

The remaining feasibility work includes OIDC and RS256 signing, persistent authorization storage, refresh-token reuse detection and account/session revocation semantics. Production authentication and security configuration remain pending.
