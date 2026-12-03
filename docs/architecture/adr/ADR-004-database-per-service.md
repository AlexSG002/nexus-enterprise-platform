\# ADR-004 — Adoption of Database per Service



\## 1. Status



Accepted — Pending implementation and validation.



\*\*Date:\*\* 2026-12-03



\## 2. Context



NEXUS will follow a microservices architecture in which each business service represents an independent bounded context.



Each service manages different business capabilities, domain models, business rules, and persistence requirements.



Allowing multiple services to directly access shared business tables would introduce dependencies between their internal data models.



These dependencies could reduce service autonomy, complicate independent deployments, and increase the impact of database schema changes.



A persistence architecture must be selected to establish explicit data ownership while supporting security, maintainability, scalability, and distributed business workflows.



The selected approach must also support the shared-schema multi-tenancy strategy established in ADR-003.



\## 3. Decision Drivers



The following factors influence this architectural decision:



\- Independent data ownership.

\- Service autonomy.

\- Loose coupling.

\- Independent database migrations.

\- Data integrity.

\- Transactional consistency.

\- Tenant isolation.

\- Database security.

\- Independent scalability.

\- Maintainability.

\- Backup and recovery.

\- Operational complexity.

\- Distributed consistency requirements.

\- Compatibility with Hexagonal Architecture and Domain-Driven Design.



\## 4. Considered Alternatives



\### 4.1 Shared Database



All business microservices would access a common database and potentially share business tables.



Advantages:



\- Simplified infrastructure.

\- Direct relational queries across business capabilities.

\- Simpler transaction management.

\- Reduced data duplication.

\- Easier cross-domain reporting.

\- Lower initial implementation effort.



Disadvantages:



\- Tight coupling between service data models.

\- Database changes may affect multiple services.

\- Reduced service autonomy.

\- Increased risk of bypassing business rules.

\- More complex ownership boundaries.

\- Potential cross-service security violations.

\- Reduced independent deployment capabilities.



This approach may be suitable for simpler systems but does not align well with the intended service independence of NEXUS.



\### 4.2 Schema per Service



Each service would own an independent schema within a shared database.



Advantages:



\- Explicit logical data ownership.

\- Reduced infrastructure requirements.

\- Independent schema organization.

\- Potentially independent schema migrations.

\- Simpler database administration.



Disadvantages:



\- Services share database-level resources.

\- Cross-schema queries may introduce unwanted coupling.

\- Database-level backup and recovery remain shared concerns.

\- Independent database scaling is limited.

\- Strict permission configuration is required.



This approach is a valid alternative when service ownership is enforced through database permissions and architectural constraints.



\### 4.3 Database per Service



Each business microservice would own an independent logical database.



Advantages:



\- Explicit data ownership.

\- Independent database credentials.

\- Independent schema migrations.

\- Reduced persistence coupling.

\- Independent database deployment and scaling capabilities.

\- Clearer security boundaries.

\- Greater flexibility when evolving service-specific persistence requirements.



Disadvantages:



\- Increased operational complexity.

\- No direct cross-service relational joins.

\- Distributed consistency challenges.

\- Additional communication requirements.

\- Potential duplication of reference information.

\- More complex reporting and data aggregation.

\- Increased backup and recovery coordination.



\## 5. Decision



NEXUS will adopt the Database per Service pattern.



Each business microservice will own an independent logical database and will be exclusively responsible for its business data.



PostgreSQL will be used as the initial relational database technology across all business microservices.



For local development, multiple logical databases may be hosted within a shared PostgreSQL instance.



However:



\- Each service must have independent database credentials.

\- Each service must manage its own database schema.

\- Each service must own its database migrations.

\- Services must not directly access databases owned by other services.

\- Services must not share JPA entities across bounded contexts.

\- Cross-service data access must occur through documented APIs or asynchronous events.



Independent logical databases do not require independent physical database servers.



Physical database deployment strategies may evolve according to operational requirements.



\## 6. Database Ownership



The initial database distribution will be:



| Service | Database | Owned Business Data |

|---|---|---|

| Identity Service | nexus\_identity | Users, credentials, authentication sessions |

| Organization Service | nexus\_organization | Organizations, memberships, invitations, teams and authorization data |

| CRM Service | nexus\_crm | Customers, contacts and customer activity |

| Project Service | nexus\_project | Projects, tasks, assignments, comments and project activity |

| Notification Service | nexus\_notification | Notifications, preferences and processing records |



Each service is the authoritative source of truth for the business data it owns.



Other services may maintain references or derived representations of that data but must not modify the authoritative data directly.



The API Gateway must not access business service databases.



Any persistence required for BFF sessions must remain independent of business service persistence.



\## 7. Database Technology



\### 7.1 PostgreSQL



PostgreSQL will be used as the initial persistence technology because it provides capabilities relevant to NEXUS:



\- Relational data modeling.

\- ACID transactions.

\- Referential integrity.

\- Unique and check constraints.

\- Transaction isolation mechanisms.

\- Concurrency control.

\- UUID support.

\- JSONB support.

\- Advanced indexing capabilities.

\- Row-Level Security capabilities.

\- Compatibility with Hibernate and Spring Data JPA.

\- Compatibility with Flyway and Testcontainers.



The platform does not assume that PostgreSQL is universally superior to other relational database technologies.



MySQL and MariaDB are valid alternatives, but standardizing on PostgreSQL reduces initial technology fragmentation.



\### 7.2 Polyglot Persistence



The Database per Service pattern allows services to use different persistence technologies when justified by their requirements.



However, NEXUS will initially standardize on PostgreSQL.



Additional database technologies must not be introduced without a documented business or technical justification.



Redis, Elasticsearch, MongoDB, and other persistence systems are not mandatory components of the initial architecture.



\## 8. Persistence Architecture



Each microservice must follow the persistence boundaries established in ADR-002.



The domain and application layers must remain independent of concrete database technologies.



The persistence infrastructure will use:



\- Spring Data JPA.

\- Hibernate.

\- PostgreSQL.

\- Flyway.

\- Persistence adapters.

\- Domain-to-persistence mappings.



Example dependency structure:



&#x20;   Application Service

&#x20;       -> Repository Port

&#x20;           -> Persistence Adapter

&#x20;               -> Spring Data JPA Repository

&#x20;                   -> PostgreSQL



This represents runtime execution flow.



Source code dependencies must continue to point towards the business core.



Persistence-specific entities, annotations, queries, and mappings must remain inside infrastructure adapters.



\## 9. Database Access Restrictions



A microservice must not:



\- Execute SQL queries against another service's database.

\- Modify tables owned by another service.

\- Access another service's database credentials.

\- Share database repositories across bounded contexts.

\- Define JPA relationships across service boundaries.

\- Create cross-service database views or foreign data wrappers to bypass ownership boundaries.

\- Introduce shared business tables.

\- Depend directly on another service's physical database schema.



If a service requires information owned by another service, it must use:



1\. A documented synchronous API.

2\. A local projection maintained through business events.

3\. An explicitly documented data integration mechanism.



Direct database access must not be used as a fallback when a remote service is unavailable.



\## 10. Cross-Service References



Relationships between resources owned by different microservices must use stable business identifiers.



Example:



```java

public class Project {



&#x20;   private UUID id;

&#x20;   private UUID organizationId;

&#x20;   private UUID customerId;

&#x20;   private UUID managerMemberId;

}

```



The Project Service owns the Project aggregate.



However:



\- The customer is owned by CRM Service.

\- The organization member is owned by Organization Service.

\- The organization is owned by Organization Service.



The Project Service stores identifiers rather than shared entities.



A cross-service reference must not be represented through a JPA relationship such as:



```java

@ManyToOne

private CustomerJpaEntity customer;

```



JPA relationships remain permitted between persistence entities owned by the same microservice.



Cross-service references must be validated using service contracts or appropriate local projections.



No distributed foreign key constraints are permitted.



\## 11. Referential Integrity



\### 11.1 Local Referential Integrity



Relationships between entities owned by the same microservice should use appropriate database constraints.



Examples:



\- Task to Project.

\- CustomerContact to Customer.

\- TeamMembership to Team.

\- TaskAssignment to Task.



Tenant-aware relationships must use composite foreign keys where appropriate, as established in ADR-003.



\### 11.2 Cross-Service Referential Integrity



Relationships between resources owned by different microservices cannot rely on ordinary database foreign keys.



The application must enforce relevant business rules through external reference validation.



Example:



Before creating a project associated with a customer, Project Service must verify that:



\- The customer exists.

\- The customer belongs to the same organization.

\- The customer is eligible for new project associations.

\- The requested operation is authorized.



The CRM Service remains responsible for the authoritative customer information.



\### 11.3 External Reference Lifecycle



Services must define how changes to externally referenced resources affect existing business data.



Initial rules:



\- Archived customers must not be associated with new projects.

\- Existing projects may retain references to archived customers.

\- Removed organization members must not receive new assignments.

\- Historical project and task assignments may retain references to former members.

\- Suspended organizations must not allow ordinary business operations.

\- Permanent deletion must follow explicit privacy and lifecycle procedures.



Cross-service validation does not eliminate all race conditions.



Concurrency-sensitive operations must define how changes occurring between validation and persistence are handled.



\## 12. Transaction Management



\### 12.1 Local Transactions



Each service will use local database transactions to enforce consistency within its ownership boundaries.



Examples:



\- Creating an organization and its initial owner membership.

\- Creating a customer and associated contacts.

\- Assigning an employee to a task.

\- Updating a task status and its completion timestamp.

\- Persisting a business change and its corresponding outbox record.



Local transactions must preserve the relevant business invariants.



\### 12.2 Distributed Transactions



NEXUS will not rely on global ACID transactions across multiple service databases.



A Spring transaction within one microservice must not be assumed to include operations performed by another service.



The initial architecture will avoid distributed two-phase commit mechanisms.



Business processes spanning multiple services must use explicit coordination and failure-handling strategies.



Depending on the requirements, these may include:



\- Synchronous validation.

\- Asynchronous events.

\- Idempotent operations.

\- Transactional Outbox.

\- Compensating actions.

\- Saga patterns.



Saga mechanisms must only be introduced when a business workflow genuinely requires coordinated state changes across multiple services.



\## 13. Distributed Data Consistency



\### 13.1 Strong Local Consistency



Strong transactional consistency is required for operations that maintain critical invariants within a service.



Examples:



\- Preventing duplicate organization memberships.

\- Protecting the last active organization owner.

\- Enforcing task lifecycle transitions.

\- Preventing duplicate task assignments.

\- Maintaining valid local database relationships.



Appropriate transaction isolation, constraints, or locking mechanisms must be used.



A local transaction alone does not guarantee every business invariant under concurrent execution.



\### 13.2 Eventual Consistency



Eventual consistency is acceptable for derived information that does not require immediate synchronization.



Examples:



\- Notification generation.

\- Dashboard projections.

\- Customer display-name projections.

\- Employee workload projections.

\- Cross-service activity feeds.



Eventual consistency must not be used as the sole protection mechanism for authorization revocation or tenant isolation.



\### 13.3 Transactional Outbox



Business events requiring reliable publication must be persisted in an outbox table within the same local transaction as the corresponding business operation.



The outbox publisher will publish committed events to Kafka.



Event consumers must support duplicate detection and idempotent processing.



The detailed implementation will be established in ADR-008.



\## 14. Cross-Service Queries and Reporting



The Database per Service pattern prevents direct relational joins across business service databases within the NEXUS application architecture.



The platform must use alternative mechanisms to retrieve information spanning multiple bounded contexts.



\### 14.1 API Composition



The initial implementation may combine information retrieved through multiple service APIs.



Example:



An organization dashboard may retrieve:



\- Customer statistics from CRM Service.

\- Project and task statistics from Project Service.

\- Membership information from Organization Service.

\- Unread notification counts from Notification Service.



Responses may be combined through a lightweight composition component.



The composition layer must not become the owner of the underlying business data.



Authorization and tenant isolation must be enforced by the participating services.



API composition must use appropriate timeouts and explicit partial-failure handling.



A missing service response must not be silently represented as a valid zero-value metric.



\### 14.2 Local Read Projections



When repeated cross-service queries introduce unacceptable latency or complexity, services may maintain local read projections.



Example:



Project Service may maintain a limited customer reference projection containing:



\- Customer identifier.

\- Organization identifier.

\- Customer display name.

\- Customer lifecycle status.

\- Last known source version.



The projection may be updated through business events produced by CRM Service.



CRM Service remains the authoritative source of customer information.



Projections must:



\- Contain only necessary information.

\- Respect tenant isolation.

\- Support duplicate event processing.

\- Handle stale or out-of-order information where applicable.

\- Support recovery or rebuilding.

\- Avoid becoming an alternative authoritative write model.



\### 14.3 Future Analytics



A dedicated analytics or reporting service may be introduced if business requirements justify it.



The initial architecture will not introduce a separate analytics microservice solely to support basic dashboard functionality.



\## 15. Database Migration Management



Each microservice must independently manage its database schema through Flyway.



Migration files will be stored in:



&#x20;   src/main/resources/db/migration/



Example:



&#x20;   V1\_\_create\_initial\_schema.sql

&#x20;   V2\_\_create\_customer\_contacts.sql

&#x20;   V3\_\_add\_customer\_status.sql

&#x20;   V4\_\_add\_tenant\_indexes.sql



Migration requirements:



\- Database schema changes must be version-controlled.

\- Applied versioned migrations must not be modified.

\- Schema changes must be tested before deployment.

\- Migration history must remain independent per service.

\- Backward-compatible changes should be preferred during independent deployments.

\- Destructive migrations require explicit review and recovery planning.

\- Production migration execution must follow controlled deployment procedures.



Hibernate must not automatically modify production database schemas.



Schema validation should be enabled where appropriate.



Breaking schema changes should use an expand-and-contract strategy when compatibility with existing application instances is required.



\## 16. Database Security



Each microservice must have independent database credentials.



Database permissions must follow the principle of least privilege.



\### 16.1 Runtime Database Identity



The runtime identity must only receive permissions required for ordinary application operations.



Examples:



\- SELECT.

\- INSERT.

\- UPDATE.

\- DELETE where required by business functionality.



Runtime identities must not receive unnecessary administrative or schema management privileges.



\### 16.2 Migration Database Identity



Production environments should use a separate migration identity for database schema management.



This identity may receive controlled permissions to create or alter database objects owned by the service.



Migration credentials must not be exposed to the ordinary application runtime unnecessarily.



\### 16.3 Access Isolation



Database access configuration must ensure that service identities cannot connect to or query databases owned by other services.



Default public privileges must be reviewed and restricted where necessary.



Database isolation must be verified through tests or infrastructure validation.



\### 16.4 Additional Security Controls



Production database environments must support:



\- Private network access.

\- Encrypted connections.

\- Secure credential management.

\- Controlled administrative access.

\- Credential rotation.

\- Protected backups.

\- Security monitoring.



Credentials must never be committed to source control.



\## 17. Multi-Tenancy Integration



The Database per Service pattern must remain compatible with ADR-003.



Each service database will contain the business resources owned by that service.



Tenant-owned tables will use a shared schema with organization identifiers.



For example, the nexus\_project database may contain projects and tasks belonging to multiple organizations.



The service must enforce:



\- Tenant-scoped queries.

\- Tenant-aware constraints.

\- Organization membership validation.

\- Resource-level authorization.

\- Tenant-aware indexes.

\- Secure asynchronous data processing.



Global identity information does not require an organization identifier when its lifecycle is independent of organization membership.



Data ownership isolation and tenant isolation must be treated as complementary architectural requirements.



\## 18. Concurrency Control



Each microservice must define concurrency strategies according to its business invariants.



Optimistic locking should be used for suitable business entities subject to concurrent modifications.



Illustrative JPA persistence field:



```java

@Version

private Long version;

```



Optimistic locking may detect conflicting updates to the same versioned persistence entity.



Additional mechanisms may be required for invariants involving multiple records.



These include:



\- Unique constraints.

\- Explicit transactional locking.

\- Appropriate transaction isolation levels.

\- Atomic conditional updates.



Concurrency conflicts must be handled through consistent application error responses.



Retries must not introduce duplicated business effects.



\## 19. Backup and Recovery



Each service database must have a documented backup and recovery strategy.



Initial requirements:



\- Regular database backups in deployed environments.

\- Restricted backup access.

\- Encryption of sensitive backups.

\- Documented recovery procedures.

\- Periodic recovery testing before production readiness.

\- Defined retention policies.



Independent service databases provide separate recovery boundaries.



However, restoring one database may create temporary inconsistencies with information stored in other services.



Recovery procedures must account for:



\- External business references.

\- Published events.

\- Outbox records.

\- Consumer processing state.

\- Local read projections.

\- Potential duplicate processing.

\- Data reconciliation.



Recovery Point Objectives and Recovery Time Objectives must be established before production deployment.



\## 20. Local Development Environment



The initial development environment will use a shared PostgreSQL container managed through Docker Compose.



The PostgreSQL instance will host:



\- nexus\_identity.

\- nexus\_organization.

\- nexus\_crm.

\- nexus\_project.

\- nexus\_notification.



Each database must have a dedicated application identity and independent migration configuration.



Persistent Docker volumes must be used where appropriate.



Database initialization scripts must support reproducible environment provisioning.



Local development shortcuts must not undermine the required service ownership boundaries.



Production environments may deploy service databases on independent instances or managed database infrastructure according to actual requirements.



\## 21. Testing Strategy



\### 21.1 Persistence Tests



Integration tests must verify:



\- Correct domain-to-persistence mapping.

\- Database constraints.

\- Repository behavior.

\- Tenant-scoped queries.

\- Transactional behavior.

\- Optimistic locking where applicable.

\- Migration execution.



PostgreSQL integration tests should use Testcontainers.



\### 21.2 Data Ownership Tests



Architecture and infrastructure tests must verify:



\- Services do not depend on other services' persistence implementations.

\- Database credentials are restricted to their intended databases.

\- Cross-service persistence access is prohibited.

\- Migration histories remain independent.

\- Cross-service references use documented identifiers and contracts.



\### 21.3 Distributed Consistency Tests



Tests must verify:



\- Creation of projects with valid customer references.

\- Rejection of cross-tenant references.

\- Handling of unavailable reference services.

\- Preservation of historical references.

\- Handling of duplicate events.

\- Recovery of pending outbox messages.

\- Correct behavior when external information becomes stale.



\### 21.4 Concurrency Tests



Tests must verify relevant scenarios such as:



\- Concurrent updates to the same task.

\- Duplicate task assignment attempts.

\- Concurrent organization membership modifications.

\- Protection of the last active organization owner.

\- Project completion while related tasks are being modified.



Tests must evaluate the actual guarantees provided by database transactions and concurrency controls.



\## 22. Rationale



Database per Service has been selected because NEXUS follows independent business boundaries established through microservices and Domain-Driven Design.



Each service must retain control over its data model, persistence implementation, and business rules.



The selected approach reduces coupling between services and enables independent database evolution.



PostgreSQL provides the relational and transactional capabilities required by the initial business model.



Using a common database technology and a shared local PostgreSQL instance reduces operational complexity without sacrificing logical data ownership.



The architecture accepts additional distributed consistency and communication requirements in exchange for greater service autonomy.



The decision does not imply that separate databases are necessary for every software system.



A shared database or modular monolith may be more appropriate when operational simplicity and cross-domain transactional consistency are the primary requirements.



\## 23. Positive Consequences



\- Explicit business data ownership.

\- Reduced persistence coupling.

\- Independent schema evolution.

\- Independent database credentials.

\- Clearer security boundaries.

\- Improved service autonomy.

\- Potential independent database scaling.

\- Support for service-specific persistence evolution.

\- Clearer alignment with bounded contexts.



\## 24. Negative Consequences



\- Increased operational complexity.

\- Additional inter-service communication.

\- No direct cross-service relational joins.

\- No assumed global ACID transactions.

\- Potential data duplication.

\- Eventual consistency challenges.

\- More complex reporting.

\- Increased recovery coordination.

\- Potential latency introduced by external reference validation.

\- Additional integration and contract testing requirements.



\## 25. Risk Mitigation



The following measures will reduce identified risks:



\- Standardize on PostgreSQL initially.

\- Use one shared database instance for local development.

\- Enforce independent logical databases and credentials.

\- Manage migrations through Flyway.

\- Validate cross-service references through documented contracts.

\- Apply appropriate communication timeouts.

\- Use Transactional Outbox for critical events.

\- Implement idempotent consumers.

\- Avoid unnecessary data replication.

\- Introduce projections only when justified.

\- Use local database constraints.

\- Test concurrency-sensitive business operations.

\- Document recovery and reconciliation procedures.

\- Avoid introducing additional persistence technologies without demonstrated requirements.



\## 26. Validation Criteria



This decision will be validated when:



\- Every service has an independently owned logical database.

\- Database credentials cannot access unauthorized service databases.

\- Database migrations execute independently.

\- No service directly accesses another service's business tables.

\- Local business transactions preserve required invariants.

\- Cross-service references are validated through documented contracts.

\- Distributed workflows handle partial failures predictably.

\- Tenant isolation is preserved in all relevant databases.

\- Persistence tests execute successfully against PostgreSQL.

\- Database schema evolution does not unnecessarily couple service deployments.

\- Recovery procedures account for distributed consistency.



\## 27. Related Documents



\- SYSTEM\_ARCHITECTURE.md

\- DOMAIN\_MODEL.md

\- NON\_FUNCTIONAL\_REQUIREMENTS.md

\- SECURITY.md

\- ADR-001 — Adoption of Microservices Architecture

\- ADR-002 — Adoption of Hexagonal Architecture

\- ADR-003 — Adoption of Shared Multi-Tenancy Architecture

\- ADR-005 — Event-Driven Communication

\- ADR-006 — Authentication and Authorization

\- ADR-008 — Transactional Outbox



\## 28. Review Conditions



This decision should be reconsidered if:



\- Distributed consistency prevents implementation of essential business workflows.

\- Inter-service query requirements introduce excessive coupling.

\- Operational costs become disproportionate.

\- Database ownership boundaries no longer align with business capabilities.

\- Cross-service reference validation causes unacceptable performance degradation.

\- Recovery and reconciliation complexity exceeds the system's operational capabilities.

\- A service requires a different persistence technology for demonstrated business reasons.



Any significant change to persistence architecture must be documented through a new Architecture Decision Record.

