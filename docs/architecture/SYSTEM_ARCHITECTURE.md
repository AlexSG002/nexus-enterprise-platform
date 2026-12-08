\# NEXUS — System Architecture



\*\*Document version:\*\* 1.0  

\*\*Project:\*\* NEXUS  

\*\*Status:\*\* Draft  

\*\*Architecture style:\*\* Microservices + Hexagonal Architecture  

\*\*Communication:\*\* REST + Apache Kafka  

\*\*Frontend:\*\* Angular  

\*\*Backend:\*\* Java + Spring Boot  

\*\*Database:\*\* PostgreSQL  

\*\*Deployment:\*\* Docker



\---



\## 1. Introduction



\### 1.1 Purpose



This document defines the high-level system architecture of NEXUS.



It describes the main architectural components, microservice boundaries, communication mechanisms, data ownership, and architectural principles that will guide the implementation.



\### 1.2 Architectural Goals



The architecture must:



\- Support multiple independent organizations.

\- Enforce strict logical tenant isolation.

\- Separate business capabilities into independent services.

\- Minimize coupling between services.

\- Support synchronous and asynchronous communication.

\- Facilitate independent testing and deployment.

\- Provide a secure and maintainable foundation.

\- Allow new business capabilities to be introduced progressively.



\### 1.3 Architectural Decisions



NEXUS will follow these architectural principles:



| Area | Decision |

|---|---|

| Backend architecture | Microservices |

| Internal service architecture | Hexagonal Architecture |

| Backend language | Java |

| Backend framework | Spring Boot |

| Persistence | Spring Data JPA / Hibernate |

| Database | PostgreSQL |

| Frontend | Angular |

| Synchronous communication | REST APIs |

| Asynchronous communication | Apache Kafka |

| API entry point | Spring Cloud Gateway |

| Authentication | JWT |

| Authorization | RBAC |

| Containerization | Docker |

| Database migrations | Flyway |

| Automated testing | JUnit 5, Mockito, Testcontainers |



\---



\## 2. High-Level System Architecture



NEXUS will consist of a frontend application, an API Gateway, several independent backend services, and supporting infrastructure.



\### 2.1 Main Components



\*\*Frontend Application\*\*

\- Provides the user interface.

\- Manages user interactions.

\- Communicates with backend services through the API Gateway.

\- Displays organization-specific information.

\- Handles navigation and client-side validation.



\*\*API Gateway\*\*

\- Provides a single entry point for frontend requests.

\- Routes requests to the appropriate microservice.

\- Applies centralized cross-cutting concerns where appropriate.

\- Propagates authentication information.

\- Provides a foundation for rate limiting and request filtering.



\*\*Identity Service\*\*

\- Manages user identity and authentication.

\- Handles credentials and token issuance.

\- Provides authentication-related operations.



\*\*Organization Service\*\*

\- Manages organizations, memberships, teams, and organizational roles.

\- Enforces organizational membership rules.

\- Provides the organizational context required by other services.



\*\*CRM Service\*\*

\- Manages customers and customer-related information.

\- Maintains customer records and relevant customer activity.

\- Associates customers with projects through business identifiers.



\*\*Project Service\*\*

\- Manages projects and tasks.

\- Handles assignments, deadlines, priorities, and project progress.

\- Publishes relevant business events.



\*\*Notification Service\*\*

\- Consumes relevant business events.

\- Generates and stores user notifications.

\- Provides notification-related APIs.



\*\*Kafka\*\*

\- Enables asynchronous communication between services.

\- Distributes relevant business events.

\- Decouples event producers from event consumers.



\*\*PostgreSQL\*\*

\- Provides persistent storage.

\- Each microservice owns its database and data model.



\---



\## 3. Microservice Boundaries



Each microservice represents a distinct business capability and owns its business logic and persistence.



\### 3.1 Identity Service



\*\*Responsibility:\*\* User identity and authentication.



Main capabilities:



\- User registration.

\- Login and authentication.

\- Password management.

\- Account activation and deactivation.

\- JWT issuance and validation support.

\- User profile management.



Owns:



\- User accounts.

\- Authentication credentials.

\- Authentication-related metadata.



Does not own:



\- Organization memberships.

\- Organizational roles.

\- Projects or tasks.

\- Customer records.



Communication:



\- REST APIs for authentication and identity operations.

\- May publish identity-related events when relevant.



Database: `nexus\_identity`.



\### 3.2 Organization Service



\*\*Responsibility:\*\* Organization lifecycle, membership, teams, and organizational authorization.



Main capabilities:



\- Organization creation and management.

\- Organization membership.

\- Employee and team management.

\- Member invitations.

\- Role assignment.

\- Organization-specific permissions.

\- Active organization membership validation.



Owns:



\- Organizations.

\- Organization memberships.

\- Teams.

\- Team memberships.

\- Role definitions.

\- Role assignments.

\- Permission definitions.



Initial predefined roles:



\- ORGANIZATION\_OWNER.

\- ORGANIZATION\_ADMIN.

\- PROJECT\_MANAGER.

\- TEAM\_MEMBER.

\- VIEWER.



Platform-level administration must remain separate from organization-level authorization.



Database: `nexus\_organization`.



\### 3.3 CRM Service



\*\*Responsibility:\*\* Customer and business relationship management.



Main capabilities:



\- Customer creation and management.

\- Customer contact information.

\- Customer search and filtering.

\- Customer activity history.

\- Customer archiving.

\- Customer-related information retrieval.



Owns:



\- Customers.

\- Customer contacts.

\- Customer activity records.



Customer records must include an organization identifier.



The service must validate organizational ownership and access permissions before allowing customer operations.



Database: `nexus\_crm`.



\### 3.4 Project Service



\*\*Responsibility:\*\* Project and task management.



Main capabilities:



\- Project creation and management.

\- Project member assignments.

\- Project status management.

\- Task creation and management.

\- Task assignments.

\- Priorities and deadlines.

\- Task comments.

\- Project progress tracking.

\- Task and project activity history.



Owns:



\- Projects.

\- Tasks.

\- Project memberships.

\- Task assignments.

\- Task comments.

\- Project and task activity records.



Projects may reference customers using customer identifiers.



Tasks may reference users using identity identifiers.



These references must not create direct database dependencies between services.



Database: `nexus\_project`.



\### 3.5 Notification Service



\*\*Responsibility:\*\* User notification management.



Main capabilities:



\- Consume business events.

\- Generate notifications.

\- Store notification records.

\- Retrieve user notifications.

\- Mark notifications as read.

\- Maintain notification delivery status.



Owns:



\- Notifications.

\- Notification preferences.

\- Notification delivery records.



The service must validate that notifications are associated with the intended user and organization.



Database: `nexus\_notification`.



\---



\## 4. Supporting Infrastructure



\### 4.1 API Gateway



Technology: Spring Cloud Gateway.



Responsibilities:



\- Centralized API entry point.

\- Request routing.

\- Authentication-related request filtering.

\- Correlation ID propagation.

\- Rate limiting capabilities.

\- Consistent gateway-level error handling.



Example routing:

| Route | Destination |

|---|---|

| /api/v1/auth/** | Identity Service |

| /api/v1/users/** | Identity Service |

| /api/v1/organizations/** | Organization Service |

| /api/v1/organizations/{organizationId}/members/** | Organization Service |

| /api/v1/organizations/{organizationId}/teams/** | Organization Service |

| /api/v1/organizations/{organizationId}/customers/** | CRM Service |

| /api/v1/organizations/{organizationId}/projects/** | Project Service |

| /api/v1/organizations/{organizationId}/tasks/** | Project Service |

| /api/v1/organizations/{organizationId}/notifications/** | Notification Service |

Tenant-owned API resources use the organization-scoped route shape /api/v1/organizations/{organizationId}/.... The owning service must verify the authenticated user's membership and permission for that organization; supplying an organizationId is never proof of access.

For the initial release, the BFF may compose read-only dashboard data from approved services. No separate dashboard service is introduced initially; complex business rules and authoritative data remain in the owning services.

The gateway must not become the owner of business rules.



Services must independently enforce authentication, authorization, and tenant isolation. Gateway validation is an additional security layer, not a replacement for backend security.



\### 4.2 Apache Kafka



Kafka will be used for asynchronous communication.



Initial business events:



\- `OrganizationCreated`

\- `MemberInvited`

\- `MemberJoined`

\- `MemberRoleChanged`

\- `CustomerCreated`

\- `ProjectCreated`

\- `ProjectUpdated`

\- `TaskAssigned`

\- `TaskStatusChanged`

\- `TaskCompleted`



Events must contain sufficient contextual information for consumers to process them safely.



Example event structure:



```json

{

&#x20; "eventId": "uuid",

&#x20; "eventType": "TaskAssigned",

&#x20; "eventVersion": 1,

&#x20; "occurredAt": "2026-11-27T18:30:00Z",

&#x20; "organizationId": "uuid",

&#x20; "actorUserId": "uuid",

&#x20; "data": {

&#x20;   "taskId": "uuid",

&#x20;   "projectId": "uuid",

&#x20;   "assigneeUserId": "uuid"

&#x20; }

}

```



The exact event schemas will be documented separately.



\### 4.3 PostgreSQL



Each microservice must own its persistence model.



Initial logical databases:



\- `nexus\_identity`

\- `nexus\_organization`

\- `nexus\_crm`

\- `nexus\_project`

\- `nexus\_notification`



For local development, these databases may run on a shared PostgreSQL server or container.



However:



\- Each service must have its own database credentials.

\- Services must not query another service's tables.

\- Database migrations must be managed independently.

\- Cross-service relationships must use identifiers rather than shared JPA entities.

\- No shared business database schema is permitted.



\### 4.4 Redis



Redis is not required for the initial implementation.



It may be introduced later for:



\- Distributed caching.

\- Rate limiting.

\- Temporary data.

\- Distributed coordination where justified.



The system must not depend on Redis for essential business data persistence.



\---



\## 5. Communication Architecture



NEXUS will combine synchronous REST communication and asynchronous event-driven communication.



\### 5.1 Synchronous Communication



REST will be used when an immediate response is required.



Examples:



\- User login.

\- Organization creation.

\- Retrieving customer information.

\- Creating a project.

\- Retrieving project details.

\- Updating a task.



Service-to-service REST calls must use documented contracts and appropriate timeouts.



\### 5.2 Asynchronous Communication



Kafka will be used when a business operation generates events that other services may need to process independently.



Example:



1\. A project manager assigns a task.

2\. Project Service validates and persists the assignment.

3\. Project Service publishes `TaskAssigned`.

4\. Notification Service consumes the event.

5\. Notification Service creates a notification for the assigned employee.



The original task operation must not depend on the notification service being immediately available.



\### 5.3 Event Reliability



The architecture should implement:



\- Transactional Outbox for reliable event publication.

\- Idempotent consumers.

\- Duplicate event detection.

\- Retry policies.

\- Dead Letter Topics for messages that cannot be processed.

\- Event versioning.



Events must only be published after the corresponding business transaction has been committed.



\---



\## 6. Multi-Tenant Architecture



NEXUS will use a shared infrastructure model with logical tenant isolation.



\### 6.1 Tenant Identification



Every organization will have a unique identifier.



Every organization-owned business resource must be associated with that identifier.



\### 6.2 Tenant Context



The active organization context must be established and validated by the backend.



The system must not assume that an organization identifier supplied by the frontend is trustworthy.



\### 6.3 Tenant Isolation



Every service managing organization-owned data must enforce tenant isolation.



Examples:



\- A customer from Organization A cannot be accessed by Organization B.

\- A project from Organization A cannot be retrieved by Organization B.

\- A task cannot reference a project belonging to another organization.

\- A user cannot access notifications intended for another organization or user.



\### 6.4 Authorization Model



RBAC will be implemented using organization-scoped role assignments.



A user may have different roles in different organizations.



Example:



| User | Organization | Role |

|---|---|---|

| User A | Company Alpha | ORGANIZATION\_OWNER |

| User A | Company Beta | TEAM\_MEMBER |

| User B | Company Alpha | PROJECT\_MANAGER |



Authorization must be enforced by backend services.



The frontend may hide unavailable actions for usability, but this must never be treated as a security control.



\---



\## 7. Authentication and Security Architecture



\### 7.1 Authentication Flow



The Identity Service will authenticate users and issue signed access tokens.



The Angular application will authenticate through the API Gateway and BFF using a secure, session-bound cookie. The BFF will act as the confidential OAuth client, complete the OIDC authorization flow, keep OAuth tokens server-side, and relay access tokens only to approved backend services. Angular must not store or directly manage OAuth access or refresh tokens. State-changing requests must enforce CSRF protection.



Backend services must validate token signatures and relevant claims.



\### 7.2 Authorization Flow



The Organization Service owns organizational memberships and role assignments.



The system must ensure that authorization decisions are based on:



\- Authenticated user identity.

\- Active organization membership.

\- Assigned organizational role.

\- Required permission.

\- Resource ownership and organizational context.



For the initial implementation, an authenticated token may contain the active organization context and associated authorization information.



Membership and permission changes must be handled so that stale authorization information cannot provide continued access after revocation.



The final token and permission-validation strategy will be specified in the Security Architecture document.



\### 7.3 Security Principles



\- Least privilege.

\- Defense in depth.

\- Secure password hashing.

\- HTTPS/TLS.

\- Secret management.

\- Backend authorization.

\- Tenant isolation.

\- Auditability.

\- Dependency vulnerability monitoring.



\---



\## 8. Hexagonal Architecture



Each backend microservice must follow Hexagonal Architecture.



The internal architecture must separate business logic from external infrastructure.



\### 8.1 Main Layers



\*\*Domain\*\*



Contains:



\- Domain models.

\- Business rules.

\- Domain services.

\- Domain exceptions.

\- Value objects.



Must not depend on Spring Boot, Hibernate, Kafka, or external infrastructure.



\*\*Application\*\*



Contains:



\- Use cases.

\- Input ports.

\- Output ports.

\- Application services.

\- Transaction orchestration.



Coordinates business operations through domain models and defined ports.



\*\*Infrastructure\*\*



Contains:



\- REST controllers.

\- Persistence adapters.

\- Kafka producers and consumers.

\- Database entities.

\- External API clients.

\- Spring configuration.

\- Framework-specific implementations.



\### 8.2 Example Project Service Structure



```text

project-service/

└── src/

&#x20;   ├── main/

&#x20;   │   ├── java/com/nexus/project/

&#x20;   │   │   ├── domain/

&#x20;   │   │   │   ├── model/

&#x20;   │   │   │   ├── service/

&#x20;   │   │   │   └── exception/

&#x20;   │   │   │

&#x20;   │   │   ├── application/

&#x20;   │   │   │   ├── port/

&#x20;   │   │   │   │   ├── in/

&#x20;   │   │   │   │   └── out/

&#x20;   │   │   │   └── service/

&#x20;   │   │   │

&#x20;   │   │   ├── infrastructure/

&#x20;   │   │   │   ├── adapter/

&#x20;   │   │   │   │   ├── in/

&#x20;   │   │   │   │   │   └── rest/

&#x20;   │   │   │   │   └── out/

&#x20;   │   │   │   │       ├── persistence/

&#x20;   │   │   │   │       └── messaging/

&#x20;   │   │   │   └── config/

&#x20;   │   │   │

&#x20;   │   │   └── ProjectServiceApplication.java

&#x20;   │   │

&#x20;   │   └── resources/

&#x20;   │       ├── application.yml

&#x20;   │       └── db/migration/

&#x20;   │

&#x20;   └── test/

&#x20;       └── java/com/nexus/project/

```



The structure may be adapted when necessary, but dependency direction must remain consistent.



\---



\## 9. Frontend Architecture



The frontend will be developed using Angular.



\### 9.1 Responsibilities



\- User authentication interface.

\- Organization selection.

\- Organization dashboard.

\- Employee and team management.

\- Customer management.

\- Project and task management.

\- Notification center.

\- User profile and settings.



\### 9.2 Frontend Principles



\- Feature-based organization.

\- Reusable components.

\- Clear separation between presentation and business interaction.

\- Centralized API communication.

\- Consistent error handling.

\- Route guards for user experience.

\- Responsive design.

\- Internationalization support.



Frontend route guards must never replace backend authorization.



\### 9.3 Initial Structure



```text

frontend/

└── nexus-web/

&#x20;   └── src/

&#x20;       └── app/

&#x20;           ├── core/

&#x20;           │   ├── auth/

&#x20;           │   ├── interceptors/

&#x20;           │   ├── guards/

&#x20;           │   └── services/

&#x20;           │

&#x20;           ├── shared/

&#x20;           │   ├── components/

&#x20;           │   ├── directives/

&#x20;           │   └── pipes/

&#x20;           │

&#x20;           ├── features/

&#x20;           │   ├── dashboard/

&#x20;           │   ├── organizations/

&#x20;           │   ├── employees/

&#x20;           │   ├── customers/

&#x20;           │   ├── projects/

&#x20;           │   ├── tasks/

&#x20;           │   └── notifications/

&#x20;           │

&#x20;           └── app.routes.ts

```



\---



\## 10. Deployment Architecture



The initial development environment will use Docker Compose.



\### 10.1 Development Infrastructure



The local environment will include:



\- Frontend application.

\- API Gateway.

\- Identity Service.

\- Organization Service.

\- CRM Service.

\- Project Service.

\- Notification Service.

\- PostgreSQL.

\- Apache Kafka.



\### 10.2 Containerization



Each backend microservice must have an independent container image.



Containers must follow basic security practices:



\- Non-root execution.

\- Minimal base images.

\- Explicit configuration.

\- Health checks.

\- No hardcoded credentials.

\- Controlled network exposure.



\### 10.3 Environment Separation



The platform must support separate configurations for:



\- Development.

\- Testing.

\- Production.



Environment-specific configuration must not be committed with sensitive values.



\---



\## 11. Observability



The platform should provide consistent operational visibility.



Initial capabilities:



\- Structured application logs.

\- Correlation IDs.

\- Health endpoints.

\- Application error tracking.

\- Service-level metrics.



Future improvements:



\- OpenTelemetry.

\- Distributed tracing.

\- Prometheus.

\- Grafana.

\- Centralized log aggregation.



\---



\## 12. Testing Architecture



Testing must cover individual services and interactions between services.



\### 12.1 Unit Testing



\- Domain business rules.

\- Application use cases.

\- Domain services.

\- Validation logic.



Technologies: JUnit 5 and Mockito.



\### 12.2 Integration Testing



\- Persistence adapters.

\- REST controllers.

\- Database interactions.

\- Kafka producers and consumers.



Technologies: Spring Boot Test and Testcontainers.



\### 12.3 Contract Testing



Service communication contracts must be validated to prevent incompatible changes.



\### 12.4 End-to-End Testing



The system must verify complete business workflows across multiple services.



Examples:



\- Organization creation and member invitation.

\- Customer creation and project association.

\- Task assignment and notification generation.



\### 12.5 Security Testing



Automated tests must verify:



\- Authentication requirements.

\- Role-based authorization.

\- Cross-tenant isolation.

\- Resource ownership.

\- Invalid token rejection.



\---



\## 13. Initial System Diagram



```mermaid

flowchart TB

&#x20;   U\[User] --> FE\[Angular Frontend]

&#x20;   FE --> GW\[Spring Cloud Gateway]



&#x20;   GW --> ID\[Identity Service]

&#x20;   GW --> ORG\[Organization Service]

&#x20;   GW --> CRM\[CRM Service]

&#x20;   GW --> PRJ\[Project Service]

&#x20;   GW --> NOTIF\[Notification Service]



&#x20;   ID --> DBID\[(Identity DB)]

&#x20;   ORG --> DBORG\[(Organization DB)]

&#x20;   CRM --> DBCRM\[(CRM DB)]

&#x20;   PRJ --> DBPRJ\[(Project DB)]

&#x20;   NOTIF --> DBNOTIF\[(Notification DB)]



&#x20;   ID -. Events .-> K\[(Apache Kafka)]

&#x20;   ORG -. Events .-> K

&#x20;   CRM -. Events .-> K

&#x20;   PRJ -. Events .-> K



&#x20;   K --> NOTIF

```



This diagram represents logical ownership and communication. It does not imply that every service must communicate with every other service.



\---



\## 14. Architectural Constraints



The following constraints must be respected:



1\. Each microservice owns its business data.

2\. No microservice may directly access another microservice's database.

3\. Business logic must not depend on infrastructure implementations.

4\. Services must communicate through documented contracts.

5\. Organization-level data isolation must be enforced by every relevant service.

6\. Business events must be published reliably.

7\. Frontend authorization controls must never replace backend security.

8\. Services must be independently testable.

9\. Database migrations must be managed independently per service.

10\. Shared libraries must not introduce unnecessary business coupling.



\---



\## 15. Implementation Strategy



The architecture will be implemented incrementally.



\### Phase 1 — Foundation



\- Establish repository structure.

\- Define architecture decisions.

\- Configure development tooling.

\- Establish coding and testing conventions.



\### Phase 2 — Identity and Organization



\- Implement Identity Service.

\- Implement Organization Service.

\- Establish authentication.

\- Implement organization membership and RBAC.

\- Verify tenant isolation.



\### Phase 3 — Core Business Capabilities



\- Implement CRM Service.

\- Implement Project Service.

\- Establish customer and project relationships.

\- Implement task management.



\### Phase 4 — Event-Driven Capabilities



\- Introduce Kafka.

\- Implement reliable event publication.

\- Implement Notification Service.

\- Introduce event consumers and idempotency.



\### Phase 5 — Frontend



\- Implement Angular application.

\- Integrate authentication.

\- Build organizational dashboards.

\- Implement CRM, projects, and tasks interfaces.



\### Phase 6 — Production Readiness



\- Implement CI/CD.

\- Improve observability.

\- Perform security testing.

\- Introduce container scanning.

\- Validate performance and reliability.

\- Document deployment and recovery procedures.



\---



\## 16. Future Architectural Evolution



Potential future improvements:



\- Centralized audit service.

\- Distributed caching.

\- Advanced observability.

\- External identity providers.

\- Workflow automation.

\- Additional integration services.

\- Cloud deployment.

\- Infrastructure as Code.

\- Advanced analytics infrastructure.



These capabilities must be introduced only when justified by business or operational requirements.

