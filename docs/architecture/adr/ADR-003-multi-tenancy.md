\# ADR-003 — Adoption of Shared Multi-Tenancy Architecture



\## 1. Status



Accepted — Pending implementation and validation.



\*\*Date:\*\* 2026-12-03



\## 2. Context



NEXUS is a SaaS business management platform designed to support multiple independent small and medium-sized businesses.



Each organization represents an independent tenant within the platform.



Organizations will manage their own employees, customers, projects, tasks, notifications, and operational information.



Although organizations will share the same application infrastructure, their business data and authorization boundaries must remain isolated.



A multi-tenancy strategy must be selected to balance security, operational complexity, scalability, development effort, and infrastructure costs.



The selected strategy must prevent unauthorized cross-tenant access across APIs, persistence operations, asynchronous communication, and background processing.



\## 3. Decision Drivers



The following factors influence this architectural decision:



\- Tenant data isolation.

\- Security and confidentiality.

\- Infrastructure costs.

\- Operational complexity.

\- Ease of organization onboarding.

\- Database migration management.

\- Scalability.

\- Maintainability.

\- Compatibility with microservices architecture.

\- Backup and recovery complexity.

\- Development effort.

\- Privacy and data protection requirements.

\- Automated security testing.



\## 4. Considered Alternatives



\### 4.1 Database per Tenant



Each organization would have an independent database within each relevant microservice.



Advantages:



\- Strong structural separation between tenant data.

\- Independent backup and recovery capabilities.

\- Greater flexibility for tenant-specific database configuration.

\- Reduced risk of accidental cross-tenant queries.



Disadvantages:



\- Increased infrastructure and operational costs.

\- More complex database provisioning.

\- Increased database connection management complexity.

\- Database migrations must be executed across multiple tenant databases.

\- Greater monitoring and maintenance requirements.

\- Increased development effort.



This approach may be appropriate for organizations with strict contractual, regulatory, or operational isolation requirements.



\### 4.2 Schema per Tenant



Each organization would have an independent database schema within a shared database.



Advantages:



\- Structural separation between tenant tables.

\- Shared database infrastructure.

\- Potential support for tenant-specific schema configurations.

\- Reduced risk of accidentally mixing tenant records when schema selection is correctly enforced.



Disadvantages:



\- Increased schema management complexity.

\- Database migrations must be applied across multiple schemas.

\- Dynamic schema selection must be managed securely.

\- Connection pooling and schema context management require additional care.

\- Operational complexity increases with the number of tenants.



This approach provides an intermediate level of structural separation between database-per-tenant and shared-schema models.



\### 4.3 Shared Schema with Tenant Identifier



Organizations would share the same application infrastructure, database schema, and business tables within each relevant microservice.



Each tenant-owned resource would contain an organization identifier.



Advantages:



\- Reduced infrastructure costs.

\- Simplified organization provisioning.

\- Centralized database migrations within each service.

\- Efficient utilization of database resources.

\- Reduced operational complexity.

\- Simpler connection management.

\- Suitable foundation for a multi-tenant SaaS platform targeting small and medium-sized businesses.



Disadvantages:



\- Greater dependence on application-level authorization.

\- Increased risk of cross-tenant data exposure if queries are incorrectly scoped.

\- More complex tenant-specific backup and recovery.

\- Potential resource contention between organizations.

\- Greater need for comprehensive security testing.

\- Additional complexity when deleting or exporting individual tenant data.



\## 5. Decision



NEXUS will adopt a Shared Schema with Tenant Identifier multi-tenancy architecture.



Each business microservice will maintain its own independent database, as established by the system architecture.



Within each service database, tenant-owned business tables will be shared by multiple organizations.



Every tenant-owned resource must be associated with an immutable organization identifier.



The organization identifier will be represented using a UUID.



The system will enforce logical tenant isolation through:



\- Backend authentication.

\- Organization membership validation.

\- Organization-scoped RBAC.

\- Resource-level authorization.

\- Tenant-scoped persistence operations.

\- Tenant-aware database constraints.

\- Secure event processing.

\- Automated isolation testing.



Database-level Row-Level Security may be introduced as an additional defense mechanism following technical validation.



\## 6. Tenant Definition



An organization represents the primary tenant boundary within NEXUS.



Each organization has:



\- A globally unique organization identifier.

\- Independent organizational configuration.

\- Independent membership information.

\- Organization-specific role assignments.

\- Independent business resources.

\- Organization-specific operational information.



Organizations may share infrastructure but must not share unauthorized access to business information.



A user may belong to multiple organizations.



Tenant identity must remain independent of user identity.



\## 7. Tenant-Owned and Global Resources



Resources must be explicitly classified according to their ownership scope.



\### 7.1 Global Resources



Examples:



\- User accounts.

\- Authentication credentials.

\- Global refresh sessions.

\- Predefined role and permission definitions.

\- Platform-level configuration.



Global resources must be protected through appropriate identity or platform-level authorization policies.



They must not be assigned an organization identifier unnecessarily.



\### 7.2 Tenant-Owned Resources



Examples:



\- Organization memberships.

\- Organization invitations.

\- Teams.

\- Customers.

\- Customer contacts.

\- Projects.

\- Tasks.

\- Task assignments.

\- Task comments.

\- Organization-scoped notifications.

\- Organization-scoped audit records.



Tenant-owned resources must have an explicit or securely enforced relationship with exactly one organization.



Ownership must not be inferred exclusively from client-provided information.



\### 7.3 Platform Administration



Platform-level administration must be separated from organization-level administration.



Platform administrators must not automatically receive unrestricted access to tenant business data.



Any cross-tenant administrative capability must be explicitly defined, authorized, restricted, and audited.



\## 8. Multi-Tenancy and Microservices



Multi-tenancy and database-per-service are independent architectural decisions.



Database-per-service defines how data is owned by individual microservices.



Multi-tenancy defines how data belonging to different organizations is isolated within those services.



The initial architecture will use the following logical databases:



| Database | Ownership scope |

|---|---|

| nexus\_identity | Global user identities and authentication information |

| nexus\_organization | Organizations, memberships, teams and authorization information |

| nexus\_crm | Shared customer data with tenant isolation |

| nexus\_project | Shared project and task data with tenant isolation |

| nexus\_notification | Shared notifications with tenant and recipient isolation |



Each service must independently enforce its applicable tenant boundaries.



A microservice must not access another microservice's database to validate tenant ownership.



Cross-service validation must use documented service contracts.



\## 9. Tenant Context



\### 9.1 Tenant Identification



The tenant context identifies the organization within which an operation is requested.



Organization-scoped REST endpoints should explicitly include the organization identifier.



Example:



```http

GET /api/v1/organizations/{organizationId}/customers

```



The organization identifier supplied by a client represents a requested organizational context.



It does not represent proof of membership or authorization.



\### 9.2 Tenant Context Validation



Before executing a protected tenant-scoped operation, the system must:



1\. Validate the authenticated identity.

2\. Resolve the requested organization identifier.

3\. Validate organization status.

4\. Verify active organization membership.

5\. Resolve current organizational permissions.

6\. Verify resource ownership.

7\. Evaluate resource-specific authorization.

8\. Execute the requested operation.



The operation must be rejected when any required security condition is not satisfied.



\### 9.3 Tenant Context Propagation



The validated organization context must be propagated explicitly through application use cases and persistence ports.



Tenant-owned operations must not depend exclusively on implicit global state.



Tenant context must be safely propagated across:



\- HTTP requests.

\- Application use cases.

\- Inter-service communication.

\- Kafka consumers.

\- Scheduled jobs.

\- Asynchronous execution.



Thread-local context must not be treated as a universal solution for reactive or asynchronous execution.



The tenant context must never leak between unrelated requests.



\## 10. Tenant-Aware Authorization



NEXUS will combine organization-scoped RBAC with resource-level authorization.



Access decisions must evaluate:



\- User identity.

\- Account status.

\- Organization status.

\- Membership status.

\- Assigned organizational role.

\- Required permission.

\- Resource ownership.

\- Resource-specific relationships.



A user may have different roles in different organizations.



Example:



| User | Organization | Role |

|---|---|---|

| User A | Organization Alpha | ORGANIZATION\_OWNER |

| User A | Organization Beta | TEAM\_MEMBER |

| User B | Organization Alpha | PROJECT\_MANAGER |



Permissions granted within one organization must never be automatically applied to another organization.



The Organization Service will be the authoritative source for organizational memberships and permissions.



The initial implementation will validate required membership and permission information synchronously.



If authorization information cannot be verified, protected operations must fail closed.



\## 11. Persistence-Level Isolation



\### 11.1 Tenant Identifier



Tenant-owned persistence models must include an organization identifier wherever required to enforce isolation.



Example:



```java

@Entity

@Table(name = "customers")

public class CustomerJpaEntity {



&#x20;   @Id

&#x20;   private UUID id;



&#x20;   @Column(

&#x20;       name = "organization\_id",

&#x20;       nullable = false,

&#x20;       updatable = false

&#x20;   )

&#x20;   private UUID organizationId;



&#x20;   private String name;

}

```



The organization identifier must not be modified through ordinary business operations.



Persistence annotations must remain within infrastructure models in accordance with ADR-002.



\### 11.2 Tenant-Scoped Queries



Repository operations for tenant-owned resources must include the organization identifier.



Examples:



```java

Optional<CustomerJpaEntity> findByIdAndOrganizationId(

&#x20;   UUID customerId,

&#x20;   UUID organizationId

);



Page<CustomerJpaEntity> findAllByOrganizationId(

&#x20;   UUID organizationId,

&#x20;   Pageable pageable

);

```



Unscoped persistence operations must not be exposed through ordinary tenant-facing application ports.



Tenant isolation must apply to:



\- Individual resource retrieval.

\- Collection retrieval.

\- Search.

\- Filtering.

\- Pagination.

\- Aggregations.

\- Updates.

\- Deletion.

\- Bulk operations.

\- Data exports.



\### 11.3 Tenant-Aware Indexes



Database indexes must support common tenant-scoped access patterns.



Illustrative example:



```sql

CREATE INDEX idx\_customers\_org\_status

ON customers (organization\_id, status);

```



Index selection must be validated against actual query patterns and execution plans.



\### 11.4 Tenant-Scoped Uniqueness



Business identifiers that are only required to be unique within an organization must use tenant-scoped uniqueness constraints.



Example:



```sql

ALTER TABLE teams

ADD CONSTRAINT uq\_teams\_org\_name

UNIQUE (organization\_id, name);

```



Global identifiers and tenant-scoped business uniqueness must be distinguished explicitly.



\### 11.5 Tenant-Aware Relationships



Local database relationships must prevent associations between resources belonging to different organizations.



Where appropriate, composite foreign keys must include the organization identifier.



Example:



```sql

ALTER TABLE projects

ADD CONSTRAINT uq\_projects\_org\_id

UNIQUE (organization\_id, id);



ALTER TABLE tasks

ADD CONSTRAINT fk\_tasks\_project\_tenant

FOREIGN KEY (organization\_id, project\_id)

REFERENCES projects (organization\_id, id);

```



This constraint prevents a task belonging to one organization from referencing a project belonging to another organization.



Foreign keys must only reference tables owned by the same service.



Cross-service relationships must be validated through service contracts and appropriate consistency mechanisms.



\## 12. Defense in Depth



Tenant isolation must not depend on a single security control.



The platform must enforce isolation through multiple complementary layers:



1\. Authentication.

2\. Organization membership validation.

3\. Permission evaluation.

4\. Resource-level authorization.

5\. Application use case validation.

6\. Tenant-scoped persistence operations.

7\. Database constraints.

8\. Automated security testing.

9\. Security auditing.



PostgreSQL Row-Level Security may provide an additional database-level protection mechanism.



Its adoption requires validation of:



\- Database role configuration.

\- Connection pooling.

\- Transaction-scoped tenant context.

\- Administrative operations.

\- Background processing.

\- Migration behavior.

\- Potential policy bypass mechanisms.



Row-Level Security must complement rather than replace application-level authorization.



\## 13. Tenant Isolation in Asynchronous Communication



Business events associated with tenant-owned resources must contain the organization identifier.



Illustrative event:



```json

{

&#x20; "eventId": "event-uuid",

&#x20; "eventType": "TaskAssigned",

&#x20; "eventVersion": 1,

&#x20; "organizationId": "organization-uuid",

&#x20; "actorUserId": "user-uuid",

&#x20; "data": {

&#x20;   "taskId": "task-uuid",

&#x20;   "assigneeMemberId": "member-uuid"

&#x20; }

}

```



Event consumers must validate:



\- Event structure.

\- Event version.

\- Producer authorization and topic trust boundary.

\- Tenant context.

\- Relevant business identifiers.

\- Resource ownership where applicable.

\- Recipient eligibility where applicable.

\- Duplicate processing.



Consumers must not reuse tenant context from previously processed messages.



Background jobs and event consumers must establish an explicit execution context for each tenant-specific operation.



An event describing a past business action must not automatically grant authorization for a new privileged operation.



\## 14. Tenant Isolation in Caching



If caching is introduced, tenant-owned cache entries must include the organization identifier in their cache keys.



Example:



```text

customer:{organizationId}:{customerId}

```



User-specific or permission-dependent cached responses must additionally account for the relevant authorization context.



Authorization information must not be cached in a manner that permits unacceptable delays in membership or permission revocation.



Tenant-specific cache entries must be invalidated when required by resource changes or organization lifecycle operations.



Distributed caching is not mandatory for the initial release.



\## 15. Tenant Lifecycle



\### 15.1 Organization Provisioning



Creating a new organization must:



\- Generate a unique organization identifier.

\- Create the organization record.

\- Create the initial owner membership.

\- Establish default organizational configuration.

\- Enable the organization's initial business capabilities.



Organization creation must not require provisioning a new database or schema for each service.



Organization creation and initial owner membership must be transactionally consistent within the Organization Service.



\### 15.2 Organization Suspension



Suspended organizations must not allow ordinary business operations.



Historical data must be retained according to the platform's retention policies.



Organization suspension must be enforced by tenant authorization controls.



\### 15.3 Organization Archival and Deletion



Organization archival must prevent new operational activity according to the defined lifecycle rules.



Permanent deletion must be treated as a dedicated, authorized operation.



Deletion procedures must account for:



\- All relevant service databases.

\- Derived projections.

\- Notifications.

\- Cached data.

\- Outbox records.

\- Kafka retention.

\- Audit records.

\- Backups.

\- Applicable retention obligations.



Tenant deletion must support controlled, recoverable, and auditable processing across service boundaries.



The system must not assume a single distributed database transaction can delete all tenant information.



\## 16. Backup and Recovery



The shared-schema model introduces additional complexity for tenant-specific recovery.



Database backups will initially operate at the service database level.



Tenant-specific exports and restoration procedures require dedicated mechanisms.



Restoring a single organization must not overwrite or expose data belonging to other organizations.



Backup access must be restricted and audited.



Production backup and recovery procedures must be documented and tested before production readiness is declared.



\## 17. Resource Isolation and Noisy Neighbor Risk



Shared infrastructure may allow one organization to consume resources that affect other organizations.



Potential examples:



\- Excessive API requests.

\- Large data exports.

\- Expensive database queries.

\- High event production rates.

\- Excessive background processing.



The platform should introduce appropriate protections:



\- Request rate limiting.

\- Pagination limits.

\- Request size limits.

\- Query optimization.

\- Resource consumption monitoring.

\- Organization-specific quotas where justified.

\- Controlled asynchronous processing.



Tenant-specific resource quotas may be introduced progressively according to observed requirements.



\## 18. Error Handling



Unauthorized cross-tenant operations must not disclose unnecessary information about resource existence or ownership.



The platform must distinguish between:



\- Missing or invalid authentication.

\- Invalid organization membership.

\- Insufficient permissions.

\- Resources unavailable within the authorized tenant context.

\- Authorization service unavailability.



The API should use consistent responses:



\- 401 for missing or invalid authentication.

\- 403 for denied organizational or operation-level authorization.

\- 404 for resources not available within the authorized tenant context.

\- 503 when required authorization information cannot be verified due to service unavailability.



Error responses must not reveal information belonging to another tenant.



Relevant denied operations must be audited according to the security policy.



\## 19. Testing Strategy



Tenant isolation must be verified through automated unit, integration, and end-to-end tests.



Tests must create at least two independent organizations.



\### 19.1 Read Isolation



Tests must verify that users cannot:



\- Retrieve another organization's customer.

\- Retrieve another organization's project.

\- Retrieve another organization's task.

\- Retrieve unauthorized notifications.

\- Obtain another organization's information through search, filters, pagination, or dashboards.



\### 19.2 Write Isolation



Tests must verify that users cannot:



\- Modify another organization's resources.

\- Delete another organization's resources.

\- Assign tasks to members of another organization.

\- Associate projects with customers from another organization.

\- Create invalid cross-tenant relationships.

\- Change a resource's organization identifier.

\- Bypass tenant isolation through bulk operations.



\### 19.3 Authorization Tests



Tests must verify:



\- Different roles for the same user in different organizations.

\- Organization switching.

\- Membership suspension.

\- Membership removal.

\- Role changes.

\- Organization suspension.

\- Rejection when authorization information cannot be verified.

\- Prevention of privilege escalation.



\### 19.4 Infrastructure Tests



Tests must verify:



\- Tenant-aware database constraints.

\- Correct persistence query scoping.

\- Safe asynchronous tenant context propagation.

\- Isolation between concurrent requests.

\- Event processing isolation.

\- Cache isolation if caching is introduced.



Integration tests should use PostgreSQL through Testcontainers where appropriate.



Tenant isolation testing must be part of the continuous integration pipeline.



\## 20. Rationale



The shared-schema multi-tenancy model has been selected because NEXUS primarily targets small and medium-sized businesses using a shared SaaS platform.



The model reduces infrastructure costs, simplifies organization provisioning, and allows database migrations to be managed independently within each microservice.



It also provides an opportunity to address meaningful application security and data isolation challenges.



The decision accepts increased application-level security responsibility in exchange for reduced operational complexity.



Database-per-tenant and schema-per-tenant strategies remain valid alternatives for future requirements demanding stronger structural isolation or tenant-specific operational capabilities.



The decision does not imply that logical isolation is automatically sufficient for every regulatory or contractual requirement.



\## 21. Positive Consequences



\- Reduced initial infrastructure costs.

\- Simplified organization provisioning.

\- Centralized database migrations per service.

\- Efficient infrastructure utilization.

\- Reduced operational overhead.

\- Consistent business schemas across organizations.

\- Support for users belonging to multiple organizations.

\- Explicit tenant-aware business and security rules.



\## 22. Negative Consequences



\- Increased responsibility for application-level tenant isolation.

\- Potential cross-tenant information disclosure caused by implementation defects.

\- More complex tenant-specific backup and recovery.

\- Shared resource contention.

\- Additional authorization validation latency.

\- Increased security testing requirements.

\- Complex tenant deletion across distributed services.

\- Limited support for tenant-specific schema customization.



\## 23. Risk Mitigation



The following measures will reduce identified risks:



\- Enforce explicit tenant context in application use cases.

\- Validate organization membership and permissions.

\- Scope all tenant-owned persistence operations.

\- Use tenant-aware uniqueness and relationship constraints.

\- Maintain independent service database credentials.

\- Test cross-tenant access attempts automatically.

\- Prevent unauthorized modification of tenant ownership.

\- Validate tenant context in asynchronous operations.

\- Apply least privilege to database and service identities.

\- Audit relevant authorization failures.

\- Monitor resource consumption.

\- Introduce additional database-level isolation when justified.



\## 24. Validation Criteria



The architectural decision will be validated when:



\- Multiple organizations can use the platform concurrently.

\- Users can belong to multiple organizations with independent roles.

\- Tenant-owned queries enforce the organization boundary.

\- Unauthorized cross-tenant operations are rejected.

\- Local database constraints prevent invalid cross-tenant relationships.

\- Asynchronous operations preserve tenant context.

\- Membership and organization status changes are enforced according to the security policy.

\- Automated isolation tests execute successfully in CI.

\- Organization provisioning does not require independent tenant databases.

\- Tenant-specific export and deletion procedures are documented.

\- Operational limitations of the shared infrastructure are understood and monitored.



No production security or compliance guarantees may be claimed solely on the basis of this architectural decision.



\## 25. Related Documents



\- PROJECT\_VISION.md

\- FUNCTIONAL\_REQUIREMENTS.md

\- NON\_FUNCTIONAL\_REQUIREMENTS.md

\- SYSTEM\_ARCHITECTURE.md

\- DOMAIN\_MODEL.md

\- SECURITY.md

\- ADR-001 — Adoption of Microservices Architecture

\- ADR-002 — Adoption of Hexagonal Architecture

\- ADR-004 — Database per Service

\- ADR-006 — Authentication and Authorization

\- ADR-008 — Transactional Outbox



\## 26. Review Conditions



This decision must be reconsidered if:



\- Customers require dedicated database infrastructure.

\- Regulatory or contractual requirements demand stronger tenant isolation.

\- Shared infrastructure causes unacceptable resource contention.

\- Tenant-specific backup and recovery becomes a critical requirement.

\- Tenant-specific schema customization becomes necessary.

\- The security risks of shared tables cannot be adequately controlled.

\- The number or size of organizations exceeds the validated operating capacity.



A future hybrid multi-tenancy model may be considered if justified by actual business and operational requirements.

