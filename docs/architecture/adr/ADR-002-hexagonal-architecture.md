\# ADR-002 — Adoption of Hexagonal Architecture



\## 1. Status



Accepted — Pending implementation and validation.



\*\*Date:\*\* 2026-12-03



\## 2. Context



NEXUS will consist of multiple independent microservices implemented using Java and Spring Boot.



Each microservice will contain business rules, application use cases, persistence mechanisms, communication interfaces, and infrastructure integrations.



Without a clearly defined internal architecture, business logic may become tightly coupled to frameworks, databases, messaging systems, and external services.



This coupling can increase maintenance complexity, reduce testability, and make future technological changes more difficult.



An internal architectural approach must be selected to establish clear responsibilities and maintain the independence of business logic.



\## 3. Decision Drivers



The following factors influence this architectural decision:



\- Separation of concerns.

\- Independence of business logic from infrastructure.

\- Maintainability.

\- Testability.

\- Explicit dependency direction.

\- Support for Domain-Driven Design.

\- Support for multiple communication mechanisms.

\- Flexibility when replacing infrastructure components.

\- Consistency across microservices.

\- Development complexity and implementation effort.



\## 4. Considered Alternatives



\### 4.1 Traditional Layered Architecture



The application would be organized into conventional technical layers:



\- Controller.

\- Service.

\- Repository.

\- Entity.



Advantages:



\- Simple and widely understood structure.

\- Fast initial development.

\- Familiar approach within the Spring Boot ecosystem.

\- Reduced implementation overhead for simple applications.



Disadvantages:



\- Business logic may become coupled to persistence models and frameworks.

\- Service classes may accumulate excessive responsibilities.

\- Domain models may become anemic.

\- Testing business logic independently may become more difficult if dependencies are not properly managed.



A layered architecture can achieve good separation of concerns when carefully designed. However, the conventional controller-service-repository structure does not explicitly guarantee domain independence.



\### 4.2 Clean Architecture



The application would be organized into concentric layers with dependencies pointing towards the business logic.



Advantages:



\- Strong separation of responsibilities.

\- Framework-independent business rules.

\- Explicit dependency direction.

\- High testability.

\- Support for independent use cases.



Disadvantages:



\- Potentially increased architectural complexity.

\- Additional abstractions and mapping requirements.

\- Risk of excessive layering for relatively simple services.



Clean Architecture is a valid alternative and shares several principles with Hexagonal Architecture.



\### 4.3 Hexagonal Architecture



The application would be organized around a business core that communicates with external systems through ports and adapters.



Advantages:



\- Explicit separation between business logic and infrastructure.

\- Framework-independent domain models.

\- Clear input and output contracts.

\- Support for REST APIs, messaging, and other integration mechanisms.

\- Improved unit testing without infrastructure dependencies.

\- Flexibility when modifying or replacing external implementations.



Disadvantages:



\- Additional interfaces and adapters.

\- Increased initial development effort.

\- Additional mapping between domain and infrastructure models.

\- Learning curve for developers unfamiliar with the approach.

\- Risk of unnecessary abstractions when applied without justification.



\## 5. Decision



NEXUS will adopt Hexagonal Architecture, also known as Ports and Adapters Architecture, for its five business microservices.



Each service will be organized into three main architectural areas:



\- Domain.

\- Application.

\- Infrastructure.



The domain and application layers will represent the business core.



Infrastructure components will interact with the business core through explicitly defined ports.



Dependencies must follow the Dependency Inversion Principle.



Business logic must not depend directly on infrastructure implementations.



\## 6. Architectural Responsibilities



\### 6.1 Domain Layer



The domain layer represents the business model and its rules.



Responsibilities:



\- Domain entities.

\- Aggregate roots.

\- Value objects.

\- Business invariants.

\- Domain services.

\- Domain exceptions.

\- Domain events.

\- Lifecycle and state transitions.



The domain layer must not depend on:



\- Spring Boot.

\- Spring Data JPA.

\- Hibernate.

\- Apache Kafka.

\- REST controllers.

\- Database implementations.

\- External API clients.



Domain objects must encapsulate relevant business behavior rather than expose unrestricted state modification.



\### 6.2 Application Layer



The application layer defines and coordinates the use cases supported by the service.



Responsibilities:



\- Application use cases.

\- Input ports.

\- Output ports.

\- Application services.

\- Business operation orchestration.

\- Coordination between aggregates.

\- Authorization policy coordination.

\- Transaction boundary definition.



The application layer may depend on the domain layer.



It must not depend directly on concrete infrastructure implementations.



Transaction management and framework-specific wiring should be implemented through appropriate infrastructure configuration or adapters where practical.



\### 6.3 Infrastructure Layer



The infrastructure layer connects the business core with external systems and technical implementations.



Responsibilities:



\- REST controllers.

\- Persistence adapters.

\- JPA entities.

\- Spring Data repositories.

\- Kafka producers and consumers.

\- External REST clients.

\- Security integrations.

\- Framework configuration.

\- Transaction management.

\- Technical mappings.



Infrastructure components must implement or invoke the ports defined by the business core.



Infrastructure-specific models must not introduce framework dependencies into the domain layer.



\## 7. Ports and Adapters



\### 7.1 Input Ports



Input ports define the operations that external actors may execute through the application.



Examples:



\- RegisterUserUseCase.

\- CreateOrganizationUseCase.

\- CreateCustomerUseCase.

\- CreateProjectUseCase.

\- AssignTaskUseCase.

\- CompleteTaskUseCase.



Input ports represent application capabilities rather than transport-specific operations.



They must remain independent of HTTP requests, HTTP responses, and Kafka message implementations.



\### 7.2 Input Adapters



Input adapters translate external interactions into application use case invocations.



Examples:



\- REST controllers.

\- Kafka consumers.

\- Scheduled jobs.



Multiple input adapters may invoke the same application use case where appropriate.



Input adapters must not contain core business rules.



\### 7.3 Output Ports



Output ports define the external capabilities required by the business core.



Examples:



\- CustomerRepositoryPort.

\- TaskRepositoryPort.

\- OrganizationMembershipPort.

\- CustomerValidationPort.

\- DomainEventPublisherPort.

\- PasswordHasherPort.



The business core defines the contracts it needs without depending on their concrete implementations.



\### 7.4 Output Adapters



Output adapters implement output ports using specific technologies.



Examples:



\- PostgreSQL persistence adapters using Spring Data JPA.

\- Kafka event publication adapters.

\- REST clients for communication with other services.

\- Argon2id password hashing adapters.

\- Email delivery adapters.



Output adapters are responsible for translating between infrastructure-specific representations and business core models.



\## 8. Dependency Rules



The following dependency rules must be enforced:



1\. The domain layer must not depend on the application or infrastructure layers.

2\. The application layer may depend on the domain layer.

3\. Infrastructure components may depend on application and domain contracts.

4\. The application layer must not depend on concrete infrastructure implementations.

5\. Domain models must not contain persistence or transport-specific annotations.

6\. REST request and response models must remain outside the domain layer.

7\. Kafka message models must remain separate from internal domain events where appropriate.

8\. Framework-specific configuration must remain outside the business core.

9\. Dependencies must not form architectural cycles.



The direction of source code dependencies must remain consistent with the Dependency Inversion Principle.



\## 9. Standard Package Structure



The following structure will serve as the initial reference for each business microservice.



```text

service-name/

└── src/

&#x20;   ├── main/

&#x20;   │   ├── java/com/nexus/service/

&#x20;   │   │   ├── domain/

&#x20;   │   │   │   ├── model/

&#x20;   │   │   │   ├── service/

&#x20;   │   │   │   ├── event/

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

&#x20;   │   │   │   │   │   ├── rest/

&#x20;   │   │   │   │   │   └── messaging/

&#x20;   │   │   │   │   └── out/

&#x20;   │   │   │   │       ├── persistence/

&#x20;   │   │   │   │       ├── messaging/

&#x20;   │   │   │   │       └── client/

&#x20;   │   │   │   └── config/

&#x20;   │   │   │

&#x20;   │   │   └── ServiceApplication.java

&#x20;   │   │

&#x20;   │   └── resources/

&#x20;   │       ├── application.yml

&#x20;   │       └── db/migration/

&#x20;   │

&#x20;   └── test/

&#x20;       └── java/com/nexus/service/

```



Packages must only be created when required by actual functionality.



The structure may be adapted according to the responsibilities and complexity of each service.



Infrastructure components such as the API Gateway are not required to follow the same domain-oriented structure when they do not contain business logic.



\## 10. Persistence Model Separation



Domain entities and JPA persistence entities will be separated within business microservices.



For example:



\- Customer: domain aggregate root.

\- CustomerJpaEntity: persistence representation.

\- CustomerJpaRepository: Spring Data repository.

\- CustomerPersistenceAdapter: output adapter.

\- CustomerPersistenceMapper: mapping component.



This separation prevents database mappings, persistence lifecycle behavior, and Hibernate-specific concerns from defining the business model.



Persistence mappings must preserve domain invariants and required business information.



The additional mapping cost is accepted in exchange for architectural independence.



\## 11. Example Application Flow



The following example describes a customer creation operation.



```mermaid

flowchart TD

&#x20;   A\[HTTP Request] --> B\[CustomerController]

&#x20;   B --> C\[CreateCustomerUseCase]

&#x20;   C --> D\[CreateCustomerService]

&#x20;   D --> E\[Customer Domain Model]

&#x20;   D --> F\[CustomerRepositoryPort]

&#x20;   F --> G\[CustomerPersistenceAdapter]

&#x20;   G --> H\[Spring Data JPA Repository]

&#x20;   H --> I\[(PostgreSQL)]

```



The controller translates the HTTP request into application input.



The application service coordinates the use case and invokes the appropriate domain behavior.



The persistence adapter implements the repository port and translates the domain model into its persistence representation.



The domain model remains independent of the database and REST infrastructure.



This diagram represents runtime execution flow. Source code dependencies must continue to follow the architectural dependency rules.



\## 12. Transaction Management



Application use cases will define the logical boundaries of business transactions.



Infrastructure mechanisms will provide the concrete transaction management implementation.



Operations that modify business data and produce outbox records must persist both changes within the same local transaction.



Domain entities must not manage database transactions directly.



Distributed transactions across microservices will not be assumed.



\## 13. Testing Strategy



\### 13.1 Domain Tests



Domain tests must verify:



\- Business invariants.

\- State transitions.

\- Value object validation.

\- Aggregate behavior.

\- Domain exceptions.



These tests must not require Spring Boot, databases, or messaging infrastructure.



\### 13.2 Application Tests



Application tests must verify:



\- Use case execution.

\- Business operation orchestration.

\- Output port interactions.

\- Error handling.

\- Authorization-related coordination.



Output ports may be replaced with mocks, fakes, or in-memory implementations.



\### 13.3 Infrastructure Tests



Infrastructure tests must verify:



\- Persistence mappings.

\- Database queries.

\- REST request and response handling.

\- Kafka integrations.

\- External service communication.

\- Security framework configuration.



Integration tests should use representative infrastructure through Testcontainers where appropriate.



\### 13.4 Architecture Tests



ArchUnit should be introduced to verify architectural constraints automatically.



Architecture tests should detect:



\- Domain dependencies on Spring or Hibernate.

\- Application dependencies on infrastructure.

\- Unauthorized package dependencies.

\- Cyclic dependencies.

\- Violations of layer boundaries.



\## 14. Rationale



Hexagonal Architecture has been selected because NEXUS contains meaningful business rules and multiple external integration mechanisms.



The architecture allows business capabilities to evolve independently of their technical implementations.



For example, the task assignment use case should not require knowledge of:



\- HTTP controllers.

\- PostgreSQL connection details.

\- Hibernate entity mappings.

\- Kafka producer implementations.



Instead, the business core interacts with explicit contracts that define the required capabilities.



This approach supports Domain-Driven Design, improves testability, and establishes consistent architectural principles across the microservices.



The decision is not based on the assumption that Hexagonal Architecture is necessary for every application.



Simpler architectures may be more appropriate for applications with limited business complexity.



\## 15. Positive Consequences



\- Reduced coupling between business logic and infrastructure.

\- Improved domain model expressiveness.

\- Clearer application use case boundaries.

\- Improved unit testing.

\- Greater flexibility when modifying infrastructure.

\- Consistent internal architecture across business services.

\- Support for different input and output mechanisms.

\- Improved visibility of architectural dependencies.



\## 16. Negative Consequences



\- Increased number of interfaces and classes.

\- Additional mapping between models.

\- Higher initial implementation effort.

\- Additional architectural conventions.

\- Learning and maintenance overhead.

\- Potential duplication between domain and persistence models.

\- Risk of overengineering simple use cases.



\## 17. Risk Mitigation



The following practices will reduce unnecessary complexity:



\- Introduce abstractions only when they represent meaningful architectural boundaries.

\- Avoid creating empty packages or unused interfaces.

\- Do not create an interface for every class.

\- Keep aggregates reasonably small.

\- Avoid unnecessary DTO transformations.

\- Use straightforward application services.

\- Apply consistent naming conventions.

\- Validate dependencies through architecture tests.

\- Keep framework configuration within infrastructure.

\- Review architectural decisions when complexity outweighs their benefits.



\## 18. Validation Criteria



The architectural decision will be validated when:



\- Domain logic can be tested without initializing Spring Boot.

\- Domain models do not depend on infrastructure frameworks.

\- Application use cases depend on ports rather than concrete adapters.

\- Persistence implementations can be replaced in application tests.

\- REST controllers do not contain core business rules.

\- Business rules remain independent of transport mechanisms.

\- Architecture tests detect prohibited dependencies.

\- All business microservices follow consistent architectural principles.



\## 19. Related Documents



\- SYSTEM\_ARCHITECTURE.md

\- DOMAIN\_MODEL.md

\- NON\_FUNCTIONAL\_REQUIREMENTS.md

\- SECURITY.md

\- ADR-001 — Adoption of Microservices Architecture

\- ADR-004 — Database per Service

\- ADR-005 — Event-Driven Communication

\- ADR-008 — Transactional Outbox



\## 20. Review Conditions



This decision should be reconsidered or adapted if:



\- Architectural abstractions introduce disproportionate development complexity.

\- Excessive model duplication reduces maintainability.

\- Package organization prevents clear understanding of business capabilities.

\- Architectural constraints provide no measurable testing or maintainability benefits.

\- Service responsibilities require a simpler internal architecture.



Any significant deviation from this decision must be documented and justified.

