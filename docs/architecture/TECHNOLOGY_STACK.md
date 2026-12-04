\# NEXUS — Technology Stack



\## 1. Document Information



\*\*Version:\*\* 1.0  

\*\*Date:\*\* 2026-12-04  

\*\*Status:\*\* Selected baseline — Pending implementation and integration validation.



\## 2. Purpose



This document defines the technologies, frameworks, libraries, development tools, and infrastructure selected for the initial implementation of NEXUS.



The technology stack must support the architectural decisions established in ADR-001 through ADR-008.



Technology selection prioritizes:



\- Long-term maintainability.

\- Security and active support.

\- Framework compatibility.

\- Development productivity.

\- Automated testing.

\- Reproducible environments.

\- Operational simplicity.

\- Scalability and extensibility.



The platform must avoid unnecessary technology adoption and premature infrastructure complexity.



\## 3. Backend Technology Stack



| Technology | Baseline Version | Purpose |

|---|---|---|

| Java | 25 LTS | Primary backend language |

| Eclipse Temurin | 25.0.4.1 | OpenJDK distribution |

| Spring Boot | 4.1.3 | Microservice framework |

| Spring Framework | Boot-managed | Core application framework |

| Spring MVC | Boot-managed | Business REST APIs |

| Spring WebFlux | Boot-managed | Reactive API Gateway |

| Spring Security | 7.1.3 | Authentication and authorization |

| Spring Security Authorization Server | 7.1.3 | OAuth 2.0 and OpenID Connect |

| Spring Cloud | 2025.1.5 | Distributed application infrastructure |

| Spring Cloud Gateway | Cloud-managed | API Gateway and BFF |

| Spring Data JPA | Boot-managed | Persistence abstraction |

| Hibernate ORM | 7.4.15.Final | Object-relational mapping |

| Jakarta Validation | Boot-managed | Input validation |

| Maven | 3.9.16 | Build and dependency management |

| Spring Kafka | 4.1.3 | Kafka integration |

| Flyway | 12.4.0 | Database migrations |



Managed dependency versions must be inherited from the corresponding Spring Boot or Spring Cloud dependency management configuration.



Individual dependency versions must not be overridden without documented justification and compatibility validation.



\## 4. Java Development Standards



Java 25 LTS will be the initial language and runtime baseline.



The project may use stable language features, including:



\- Records.

\- Sealed classes.

\- Pattern matching.

\- Switch expressions.

\- Modern collection APIs.

\- Optional.

\- Java Time API.

\- Virtual threads where appropriate.



Preview and incubating features must not be introduced into production code without explicit architectural justification.



Business domain models must remain independent of Spring and infrastructure-specific frameworks.



The Java version used by local development, CI pipelines, and runtime containers must remain aligned.



\## 5. Backend Architectural Standards



Business microservices will follow Hexagonal Architecture and Domain-Driven Design principles.



Initial architectural areas:



\- Domain.

\- Application.

\- Infrastructure.



Each microservice will independently own:



\- Business logic.

\- Application use cases.

\- Persistence adapters.

\- API contracts.

\- Database migrations.

\- Automated tests.



The API Gateway will use an infrastructure-oriented structure rather than unnecessarily reproducing the complete business service architecture.



\## 6. Build and Dependency Management



Maven will be used as the backend build system.



The repository will use a parent Maven project to establish shared build conventions and dependency management.



The initial structure will support:



\- Independent microservice modules.

\- Common Java version configuration.

\- Spring Boot dependency management.

\- Spring Cloud BOM integration.

\- Consistent Maven plugin configuration.

\- Automated unit and integration testing.

\- Dependency security scanning.



Maven Wrapper will be committed to the repository.



Each service must remain independently buildable and deployable.



The parent project must not introduce shared business logic or persistence coupling between services.



Shared libraries must only be introduced when justified by stable technical requirements.



\## 7. Frontend Technology Stack



| Technology | Baseline Version | Purpose |

|---|---|---|

| Angular | 22.3.2 | Frontend framework |

| Angular CLI | Compatible 22.x | Project tooling |

| Angular Material | 22.3.2 | UI component library |

| TypeScript | 6.0.x | Primary frontend language |

| Node.js | 24.23.0 LTS | Frontend build runtime |

| npm | Compatible bundled release | Package management |

| RxJS | 7.8.x | Reactive programming |

| SCSS | Toolchain-managed | Application styling |

| HTML | HTML5 | Semantic document structure |

| Vitest | Angular CLI-compatible | Unit testing |

| Playwright | Compatible stable release | Browser end-to-end testing |



Exact frontend package versions must be recorded in package-lock.json.



CI installations must use npm ci.



Angular package versions must remain compatible with the selected framework and compiler versions.



\## 8. Frontend Architecture



Angular will follow a feature-oriented architecture.



Initial frontend capabilities will include:



\- Standalone components.

\- Signals.

\- RxJS.

\- Lazy-loaded routes.

\- Reactive forms.

\- HTTP interceptors.

\- Route guards.

\- Angular Material components.

\- Responsive layouts.

\- Strict TypeScript configuration.



The initial frontend will use client-side rendering.



Server-side rendering is not required for the authenticated business application.



State management will initially use Angular services, Signals, and RxJS.



NgRx or equivalent centralized state management libraries may be introduced if application complexity justifies their adoption.



Angular must communicate with business microservices through the API Gateway and BFF.



OAuth access and refresh tokens must not be stored in browser-accessible application storage.



\## 9. Database Technology Stack



| Technology | Baseline Version | Purpose |

|---|---|---|

| PostgreSQL | 18.7 | Primary relational database |

| PostgreSQL JDBC Driver | Boot-managed | Database connectivity |

| HikariCP | Boot-managed | Connection pooling |

| Hibernate ORM | 7.4.15.Final | Persistence implementation |

| Flyway | 12.4.0 | Schema evolution |

| Flyway PostgreSQL Module | Boot-managed | PostgreSQL migration support |



PostgreSQL will be standardized across all initial business microservices.



The database architecture will follow ADR-003 and ADR-004.



Initial logical databases:



\- nexus\_identity

\- nexus\_organization

\- nexus\_crm

\- nexus\_project

\- nexus\_notification



Each service must use independent database credentials and migrations.



Tenant-owned resources must enforce organization-scoped persistence boundaries.



Hibernate must not automatically modify production database schemas.



Database migrations must remain version-controlled and independently executable.



\## 10. Messaging Technology Stack



| Technology | Baseline Version | Purpose |

|---|---|---|

| Apache Kafka Broker | 4.3.2 | Event distribution |

| Apache Kafka Java Client | 4.2.2, Boot-managed | Kafka client |

| Spring Kafka | 4.1.3 | Spring messaging integration |

| KRaft | Kafka-managed | Cluster metadata management |

| JSON | Versioned contracts | Event serialization |

| JSON Schema | Compatible stable tooling | Event contract validation |



Kafka will support asynchronous communication between business microservices.



The initial messaging architecture will follow:



\- Event-driven communication.

\- Transactional Outbox.

\- Polling Publisher.

\- Idempotent Consumers.

\- Transactional Inbox.

\- At-least-once delivery within the supported recovery model.

\- Controlled retries.

\- Dead Letter Topics.

\- Explicit event versioning.



Broker and client compatibility must be validated through integration tests.



A single Kafka node is acceptable for local development but does not establish production-level availability.



Debezium and Kafka Connect are not required for the initial implementation.



\## 11. Security Technology Stack



| Technology or Standard | Purpose |

|---|---|

| Spring Security | Application security |

| OAuth 2.0 | Delegated authorization |

| OpenID Connect | User authentication |

| Authorization Code + PKCE | Browser authentication flow |

| JWT | Access token representation |

| RS256 | Asymmetric token signing |

| JWKS | Public verification key distribution |

| Argon2id | Password hashing |

| Bouncy Castle | Cryptographic support where required |

| RBAC | Organization-scoped authorization |

| Resource-Level Authorization | Individual resource access control |

| HttpOnly Cookies | Browser session credentials |

| CSRF Tokens | Request forgery protection |

| TLS | Communication protection |



Security implementations must comply with SECURITY.md, ADR-006, and ADR-007.



Spring's standard authorization server and resource server capabilities must be preferred over custom protocol implementations.



Refresh token hashing, token family reuse detection, session revocation, and concurrent token refresh must be validated explicitly.



No framework default must be assumed to satisfy the complete NEXUS security policy without verification.



\## 12. API Design and Documentation



REST APIs will use:



\- HTTP and HTTPS.

\- JSON request and response representations.

\- OpenAPI 3.

\- Explicit API versioning.

\- Jakarta Validation.

\- Consistent error responses.

\- Organization-scoped resource identifiers.



Springdoc OpenAPI 3.2.1 is the proposed documentation integration for Spring Boot 4.1.



Swagger UI may be provided in controlled development environments.



Public production access to API documentation must be evaluated according to security requirements.



Business APIs must not expose internal persistence models.



Internal service contracts must remain explicitly documented.



API and event contracts will be maintained under docs/api/.



\## 13. Testing Technology Stack



| Technology | Baseline Version | Purpose |

|---|---|---|

| JUnit Jupiter | 6.0.3 | Java testing |

| Mockito | 5.23.0 | Mock-based testing |

| AssertJ | Boot-managed | Fluent assertions |

| Spring Boot Test | 4.1.3 | Spring integration testing |

| Spring Security Test | 7.1.3 | Security testing |

| Testcontainers | 2.0.5 | Container-based integration testing |

| MockMvc | Boot-managed | MVC endpoint testing |

| WebTestClient | Boot-managed | Reactive endpoint testing |

| ArchUnit | To be pinned | Architecture validation |

| JaCoCo | Java 25-compatible release | Coverage reporting |

| WireMock | Compatible stable release | HTTP dependency simulation |

| Vitest | CLI-compatible | Frontend unit testing |

| Playwright | Compatible stable release | Browser E2E testing |



Testing must cover:



\- Domain invariants.

\- Application use cases.

\- Persistence behavior.

\- REST contracts.

\- Authentication.

\- Authorization.

\- Tenant isolation.

\- Kafka communication.

\- Event idempotency.

\- Transactional Outbox.

\- Infrastructure failure recovery.

\- Representative end-to-end workflows.



The project's initial coverage objective is at least 80% for critical business logic.



Coverage measurements must not replace meaningful behavioral and security tests.



\## 14. Mapping and Supporting Libraries



The project may use:



\- Jackson for JSON serialization.

\- MapStruct for repetitive model mapping.

\- Resilience4j for circuit breakers and resilience mechanisms.

\- SLF4J and Logback for logging.

\- Micrometer for application instrumentation.



Spring-managed versions must be preferred where available.



Independently managed libraries must be pinned and validated before adoption.



Manual mapping remains acceptable for simple domain and persistence transformations.



Lombok is not required for the initial implementation.



Supporting libraries must not introduce unnecessary framework coupling into the domain layer.



\## 15. Containerization and Infrastructure



| Technology | Purpose |

|---|---|

| Docker Engine | Application containers |

| Docker Compose v2 | Local infrastructure orchestration |

| Eclipse Temurin container images | Java runtime |

| PostgreSQL container image | Database |

| Apache Kafka container image | Messaging |

| Nginx | Public ingress and static content hosting |



Initial local infrastructure:



\- One PostgreSQL instance with five independent logical databases.

\- One Kafka broker/controller node using KRaft.

\- Independently deployable Spring Boot services.

\- Angular development environment.

\- API Gateway and BFF.



Infrastructure components will be introduced incrementally.



Redis, Prometheus, and Grafana are not mandatory for the first development milestone.



Docker images must use explicit version tags.



Release deployments should pin image digests where practical.



Container builds should use multi-stage builds and restricted runtime privileges.



The exact Docker Engine and Compose versions will be recorded after local environment validation.



\## 16. Continuous Integration and Deployment



GitHub Actions will provide the initial CI/CD platform.



The pipeline will progressively include:



\- Maven compilation.

\- Java unit tests.

\- Java integration tests.

\- Architecture tests.

\- Angular compilation.

\- Frontend unit tests.

\- Static analysis.

\- Dependency scanning.

\- Container builds.

\- Container vulnerability scanning.

\- Deployment workflows.



CI must be introduced during the infrastructure foundation phase.



Automated tests must be executed before merging significant business changes.



Production deployment automation will be introduced after the corresponding environment has been defined and secured.



\## 17. Observability



| Technology | Purpose |

|---|---|

| Spring Boot Actuator | Health and management endpoints |

| Micrometer | Metrics instrumentation |

| SLF4J / Logback | Structured logging |

| Prometheus | Metrics collection |

| Grafana | Monitoring dashboards |

| OpenTelemetry | Distributed tracing |



Initial observability requirements:



\- Service health endpoints.

\- Structured application logs.

\- Correlation identifiers.

\- Request latency.

\- Error metrics.



Advanced metrics must be introduced as the corresponding infrastructure becomes operational.



These may include:



\- Kafka consumer lag.

\- Outbox backlog.

\- Event publication failures.

\- Authentication failures.

\- Database connection pool utilization.

\- Distributed request traces.



Management endpoints must not expose sensitive information publicly.



\## 18. DevSecOps



The project will progressively introduce:



| Tool | Purpose |

|---|---|

| Dependabot | Dependency update automation |

| CodeQL | Static application security analysis |

| Trivy | Container and dependency scanning |

| OWASP Dependency-Check | Dependency vulnerability analysis |

| npm audit | Frontend dependency analysis |

| CycloneDX | Software Bill of Materials generation |

| GitHub Secret Scanning | Secret detection where available |

| OWASP ZAP | Controlled dynamic security testing |



Tool availability may depend on repository configuration and GitHub plan capabilities.



Dependencies and container images must be reviewed for known vulnerabilities.



The selected baseline must not be interpreted as a guarantee that every dependency is free from vulnerabilities.



High-risk security findings must be addressed before production release or receive an explicitly documented risk exception.



\## 19. Development Environment



Recommended development tools:



\- IntelliJ IDEA.

\- Visual Studio Code.

\- Git.

\- Docker Desktop or a compatible Docker environment.

\- PowerShell for Windows development.

\- Bruno or an equivalent HTTP API testing client.

\- DBeaver or pgAdmin for PostgreSQL inspection.



Development tooling must not introduce mandatory dependencies on proprietary IDE functionality.



The complete project must remain buildable through command-line tools.



\## 20. Repository Structure



&#x20;   nexus-enterprise-platform/

&#x20;   ├── .github/

&#x20;   │   └── workflows/

&#x20;   ├── docs/

&#x20;   │   ├── architecture/

&#x20;   │   │   ├── adr/

&#x20;   │   │   └── TECHNOLOGY\_STACK.md

&#x20;   │   ├── requirements/

&#x20;   │   ├── security/

&#x20;   │   ├── diagrams/

&#x20;   │   └── api/

&#x20;   ├── infrastructure/

&#x20;   ├── services/

&#x20;   │   ├── identity-service/

&#x20;   │   ├── organization-service/

&#x20;   │   ├── crm-service/

&#x20;   │   ├── project-service/

&#x20;   │   ├── notification-service/

&#x20;   │   └── api-gateway/

&#x20;   ├── frontend/

&#x20;   ├── .mvn/

&#x20;   ├── mvnw

&#x20;   ├── mvnw.cmd

&#x20;   ├── pom.xml

&#x20;   ├── .gitignore

&#x20;   ├── .env.example

&#x20;   └── README.md



Service directories and infrastructure configuration will be introduced incrementally.



This structure represents the intended repository organization rather than the current implementation state.



\## 21. Technology Adoption Roadmap



\### Foundation Phase



\- Java 25.

\- Maven Wrapper.

\- Spring Boot.

\- Docker Compose.

\- PostgreSQL.

\- Flyway.

\- JUnit.

\- Mockito.

\- Testcontainers.

\- GitHub Actions.



\### Identity and Organization Phase



\- Spring Security.

\- OAuth 2.0.

\- OpenID Connect.

\- Argon2id.

\- JWT.

\- RBAC.

\- ArchUnit.

\- Security integration testing.



\### Gateway and Frontend Phase



\- Spring Cloud Gateway.

\- Spring WebFlux.

\- Angular.

\- TypeScript.

\- Angular Material.

\- Vitest.

\- Browser session management.



\### Business Services Phase



\- Spring Data JPA.

\- Hibernate.

\- Tenant-aware repositories.

\- OpenAPI.

\- Business integration testing.



\### Event-Driven Phase



\- Apache Kafka.

\- Spring Kafka.

\- Transactional Outbox.

\- Transactional Inbox.

\- Retry and dead-letter mechanisms.

\- Failure injection tests.



\### Production Readiness Phase



\- Prometheus.

\- Grafana.

\- OpenTelemetry.

\- Playwright.

\- Security scanning.

\- Performance testing.

\- Deployment automation.

\- Backup and recovery validation.



\## 22. Deferred Technologies



The following technologies and patterns are intentionally deferred:



| Technology or Pattern | Adoption Condition |

|---|---|

| Redis | Distributed sessions, caching, or rate limiting |

| Kubernetes | Demonstrated orchestration requirements |

| Debezium | Outbox throughput or latency requirements |

| Kafka Connect | CDC or external integration requirements |

| Schema Registry | Increasing event contract complexity |

| Elasticsearch | Advanced search requirements |

| Eureka | Dynamic service discovery requirements |

| NgRx | Complex frontend state management |

| Terraform | Reproducible cloud infrastructure requirements |

| Saga orchestration | Multi-service business transactions |

| Event Sourcing | Explicit domain requirements |

| Dedicated analytics service | Advanced reporting requirements |



These technologies must not be introduced solely to increase the number of technologies used by the project.



\## 23. Version Management Policy



The initial baseline must be maintained through:



\- Maven dependency management.

\- Spring Boot parent or BOM.

\- Spring Cloud BOM.

\- Maven Wrapper.

\- npm package-lock.json.

\- Explicit Node.js version configuration.

\- Explicit container image versions.

\- Controlled dependency update pull requests.



Production dependencies must not use:



\- SNAPSHOT versions.

\- Release candidates.

\- Uncontrolled dynamic version ranges.

\- Unversioned latest container tags.



Dependency upgrades must be validated through automated tests.



Security updates must be prioritized according to risk.



Framework support windows must be reviewed periodically and before production deployment.



\## 24. Compatibility Validation



The initial technology selection must be validated by confirming:



\- Java compilation and runtime compatibility.

\- Spring Boot and Spring Cloud compatibility.

\- Maven dependency resolution.

\- PostgreSQL connectivity.

\- Flyway migration execution.

\- Hibernate schema validation.

\- Kafka broker and client interoperability.

\- Angular, TypeScript, and Node.js compatibility.

\- Successful Testcontainers execution.

\- Successful CI pipeline execution.



The selected baseline will only be considered validated after these checks have completed successfully.



\## 25. Architectural Alignment



The technology stack supports the following architectural decisions:



| ADR | Supported By |

|---|---|

| ADR-001 — Microservices | Spring Boot, Docker |

| ADR-002 — Hexagonal Architecture | Java, Spring, ArchUnit |

| ADR-003 — Multi-Tenancy | PostgreSQL, Spring Security |

| ADR-004 — Database per Service | PostgreSQL, Flyway, Hibernate |

| ADR-005 — Event-Driven Communication | REST, Kafka, Spring Kafka |

| ADR-006 — Authentication and Authorization | Spring Security, OAuth 2.0, OIDC |

| ADR-007 — Backend for Frontend | Spring Cloud Gateway, WebFlux |

| ADR-008 — Transactional Outbox | PostgreSQL, Kafka, local transactions |



\## 26. Open Implementation Decisions



The following items require further validation:



\- Exact resolved dependency tree.

\- Independently managed library versions.

\- Java 25 compatibility of build and coverage plugins.

\- Authorization server persistence.

\- BFF session storage.

\- Email delivery provider.

\- Kafka production topology.

\- Production hosting infrastructure.

\- Secret management solution.

\- Observability deployment configuration.

\- Performance and infrastructure sizing.



These decisions must be resolved when required by the corresponding implementation phase.



\## 27. Technical References



\- Java / Eclipse Adoptium: https://adoptium.net/

\- Spring Boot System Requirements: https://docs.spring.io/spring-boot/4.1/system-requirements.html

\- Spring Boot Managed Dependencies: https://docs.spring.io/spring-boot/4.1/appendix/dependency-versions/coordinates.html

\- Spring Cloud Compatibility: https://spring.io/projects/spring-cloud/

\- Spring Security: https://docs.spring.io/spring-security/reference/

\- Angular Version Compatibility: https://angular.dev/reference/versions

\- Angular Release Policy: https://angular.dev/reference/releases

\- Node.js Releases: https://nodejs.org/en/about/previous-releases

\- PostgreSQL Versioning Policy: https://www.postgresql.org/support/versioning/

\- Apache Kafka: https://kafka.apache.org/

\- Apache Maven: https://maven.apache.org/

\- Flyway: https://documentation.red-gate.com/flyway

\- Testcontainers: https://testcontainers.com/

\- Springdoc OpenAPI: https://springdoc.org/

\- Docker: https://docs.docker.com/

\- GitHub Actions: https://docs.github.com/actions



\## 28. Conclusion



The selected technology stack provides a modern foundation for implementing NEXUS as a secure, maintainable, multi-tenant SaaS platform.



Technology adoption will remain incremental and driven by actual architectural and business requirements.



The project prioritizes working software, verified security controls, automated testing, and maintainable engineering practices over unnecessary technological complexity.

