\# ADR-005 — Adoption of Synchronous and Event-Driven Communication



\## 1. Status



Accepted — Pending implementation and validation.



\*\*Date:\*\* 2026-12-03



\## 2. Context



NEXUS follows a microservices architecture in which each business service owns its domain logic, business rules, and persistence model.



Business workflows may require collaboration between multiple services without violating their ownership boundaries.



Some operations require immediate responses, while others can be processed independently after a business operation has been completed.



A communication strategy must be selected to balance service autonomy, data consistency, performance, reliability, security, and operational complexity.



The selected strategy must remain compatible with:



\- Microservices architecture.

\- Hexagonal Architecture.

\- Shared-schema multi-tenancy.

\- Database per Service.

\- Organization-scoped authorization.



\## 3. Decision Drivers



The following factors influence this architectural decision:



\- Loose coupling between services.

\- Independent service deployment.

\- Communication reliability.

\- Synchronous business validation.

\- Asynchronous event processing.

\- Fault tolerance.

\- Event replay capabilities.

\- Horizontal scalability.

\- Distributed consistency.

\- Message ordering.

\- Security and tenant isolation.

\- Contract evolution.

\- Operational complexity.

\- Observability and maintainability.



\## 4. Considered Alternatives



\### 4.1 REST-Only Communication



All inter-service communication would be implemented using synchronous REST APIs.



Advantages:



\- Simple communication model.

\- Immediate responses.

\- Straightforward request and response contracts.

\- Easier initial development and troubleshooting.

\- Reduced infrastructure requirements.



Disadvantages:



\- Increased temporal coupling.

\- Greater dependency on remote service availability.

\- Potential cascading failures.

\- Additional latency in multi-service workflows.

\- Limited native support for asynchronous event distribution.

\- No built-in event replay mechanism.



\### 4.2 RabbitMQ-Based Messaging



Asynchronous communication would be implemented using RabbitMQ.



Advantages:



\- Flexible message routing.

\- Support for work queues and publish-subscribe patterns.

\- Consumer acknowledgments.

\- Retry and dead-letter capabilities.

\- Support for persistent queues and streams.

\- Suitable for asynchronous task distribution.



Disadvantages:



\- Additional messaging infrastructure.

\- Different consumption and retention semantics depending on the selected queue or stream type.

\- Additional design effort for replayable event-driven workflows.

\- Operational complexity increases with messaging requirements.



RabbitMQ is a valid alternative, particularly for work distribution and routing-oriented communication.



\### 4.3 Kafka-Only Communication



All inter-service communication would be implemented through asynchronous Kafka messages.



Advantages:



\- Reduced direct temporal coupling.

\- Persistent event streams.

\- Independent consumers.

\- Event replay capabilities.

\- Partition-based scalability.



Disadvantages:



\- Increased complexity for operations requiring immediate responses.

\- Additional correlation and timeout mechanisms for request-reply workflows.

\- Eventual consistency may be unsuitable for critical authorization decisions.

\- More complex error handling for interactive operations.



\### 4.4 Hybrid REST and Kafka Communication



Services would use REST for synchronous operations and Kafka for asynchronous business events.



Advantages:



\- Communication mechanisms adapted to individual business requirements.

\- Immediate validation when necessary.

\- Asynchronous processing of independent business consequences.

\- Reduced unnecessary synchronous dependencies.

\- Support for event-driven extensions.

\- Flexible consistency strategies.



Disadvantages:



\- Two communication mechanisms must be maintained.

\- Additional infrastructure and testing requirements.

\- More complex distributed observability.

\- Requires explicit decisions regarding communication patterns.



\## 5. Decision



NEXUS will adopt a hybrid communication architecture.



The platform will use:



\- REST APIs for synchronous communication.

\- Apache Kafka for asynchronous event-driven communication.

\- JSON for initial communication payloads.

\- OpenAPI for REST API contracts.

\- Versioned event schemas for Kafka messages.

\- Spring Kafka for Kafka integration.



Communication mechanisms must be selected according to business requirements rather than technological preference.



REST will be used when an operation requires an immediate response to proceed.



Kafka will be used to distribute relevant business events that can be processed independently.



Kafka must not replace synchronous authorization or critical reference validation without an explicitly documented consistency strategy.



\## 6. Synchronous Communication



\### 6.1 REST Responsibilities



REST APIs will support:



\- Authentication-related operations.

\- Organization membership validation.

\- Permission validation.

\- Customer reference validation.

\- Project and task retrieval.

\- Interactive business operations.

\- Dashboard data retrieval.

\- Other operations requiring immediate responses.



\### 6.2 Initial Communication Examples



| Consumer | Provider | Purpose |

|---|---|---|

| API Gateway | Identity Service | Authentication and identity operations |

| CRM Service | Organization Service | Membership and permission validation |

| Project Service | Organization Service | Authorization and member validation |

| Project Service | CRM Service | Customer reference validation |

| Dashboard composition | Business services | Operational metrics retrieval |



Additional dependencies must be introduced only when justified.



\### 6.3 REST Contracts



REST APIs must:



\- Use explicitly defined request and response models.

\- Provide consistent HTTP status codes.

\- Validate incoming requests.

\- Enforce authentication and authorization.

\- Preserve organization context.

\- Support documented compatibility policies.

\- Avoid exposing internal persistence models.

\- Use OpenAPI documentation.



Internal service APIs must remain distinct from public frontend-facing contracts where appropriate.



\## 7. Synchronous Communication Resilience



\### 7.1 Timeouts



All remote HTTP calls must define appropriate connection and response timeouts.



Timeout values must be established according to operation requirements and validated through testing.



Services must not wait indefinitely for remote responses.



\### 7.2 Retries



Retry mechanisms must:



\- Be limited.

\- Use appropriate backoff and jitter.

\- Target transient failures.

\- Respect the overall request deadline.

\- Avoid retry amplification across service layers.



Non-idempotent operations must not be retried automatically unless protected by a reliable idempotency mechanism.



Client errors and authorization failures must not be retried indiscriminately.



A timeout does not prove that the remote operation failed.



\### 7.3 Circuit Breakers



Circuit breakers may be introduced using Resilience4j or an equivalent supported library.



Circuit breakers should prevent repeated calls to unavailable dependencies and reduce cascading failures.



Their adoption must be justified by the relevant failure scenarios.



\### 7.4 Failure Handling



When a required remote validation cannot be completed, the operation must fail predictably.



Examples:



\- Authorization service unavailable: reject the protected operation.

\- Customer validation unavailable: reject creation of a project requiring that validation.

\- Dashboard dependency unavailable: return explicitly identified partial results when safe.



Fallback mechanisms must not bypass authentication, authorization, tenant isolation, or data ownership boundaries.



\## 8. Event-Driven Architecture



\### 8.1 Event Definition



A business event represents a meaningful occurrence within a business context.



Events describe facts that have already occurred.



Examples:



\- OrganizationCreated.

\- MemberJoined.

\- CustomerCreated.

\- ProjectCreated.

\- TaskAssigned.

\- TaskCompleted.



Event names should use past-tense terminology.



Events must not be used as implicit authorization for unrelated privileged operations.



\### 8.2 Domain Events and Integration Events



Domain events represent meaningful occurrences within a service's domain model.



Integration events represent explicitly defined contracts intended for communication across service boundaries.



Not every domain event must become an integration event.



The application layer must determine which domain events need external publication.



Integration event models must remain independent of internal persistence entities.



\### 8.3 Commands and Events



Commands express an intention to perform an operation.



Events describe an occurrence that has already happened.



Examples:



\- AssignTask: command.

\- TaskAssigned: event.



The distinction must remain explicit.



Consumers must not assume that receiving an event grants permission to execute arbitrary business operations.



\## 9. Apache Kafka Architecture



\### 9.1 Kafka Responsibilities



Kafka will provide:



\- Persistent event distribution.

\- Publish-subscribe communication.

\- Independent consumer groups.

\- Partition-based parallelism.

\- Configurable event retention.

\- Controlled event replay.

\- Asynchronous integration between bounded contexts.



Kafka is not the authoritative source of business data in the initial architecture.



Business services and their databases remain the authoritative sources.



NEXUS will not adopt Event Sourcing as part of this decision.



\### 9.2 Initial Topics



Topics will initially be organized around business contexts.



| Topic | Owning Producer |

|---|---|

| identity.events | Identity Service |

| organization.events | Organization Service |

| crm.events | CRM Service |

| project.events | Project Service |



Notification Service will consume approved business events.



Additional topics must be introduced when required by concrete communication, retention, security, or operational requirements.



A notification.events topic may be introduced if other services need notification lifecycle events.



\### 9.3 Topic Ownership



Each topic must have an explicitly defined owning business context.



Topic creation and configuration must be managed through reproducible infrastructure configuration.



Application services must not create arbitrary production topics automatically.



Topic ownership does not grant unrestricted publication or consumption permissions.



Kafka ACLs must enforce the required access boundaries.



\## 10. Initial Integration Events



The following events represent the initial integration event catalog.



\### 10.1 Identity Events



\- UserRegistered.

\- UserActivated.

\- UserSuspended.

\- UserDeactivated.



\### 10.2 Organization Events



\- OrganizationCreated.

\- OrganizationUpdated.

\- OrganizationSuspended.

\- MemberInvited.

\- MemberJoined.

\- MemberRoleChanged.

\- MemberSuspended.

\- MemberRemoved.

\- TeamCreated.



\### 10.3 CRM Events



\- CustomerCreated.

\- CustomerUpdated.

\- CustomerArchived.



\### 10.4 Project Events



\- ProjectCreated.

\- ProjectUpdated.

\- ProjectStatusChanged.

\- ProjectMemberAdded.

\- ProjectMemberRemoved.

\- TaskCreated.

\- TaskAssigned.

\- TaskUnassigned.

\- TaskStatusChanged.

\- TaskCompleted.

\- TaskReopened.

\- TaskCommentAdded.



Events will be implemented incrementally according to actual consumer requirements.



The catalog does not require every listed event to be published in the first implementation.



\## 11. Event Contract



\### 11.1 Event Envelope



Integration events will use a consistent metadata envelope.



Illustrative example:



```json

{

&#x20; "eventId": "96df4f91-a817-4fdc-8a12-c7080917d937",

&#x20; "eventType": "TaskAssigned",

&#x20; "eventVersion": 1,

&#x20; "source": "project-service",

&#x20; "occurredAt": "2026-12-03T11:00:00Z",

&#x20; "organizationId": "organization-uuid",

&#x20; "aggregateType": "Task",

&#x20; "aggregateId": "task-uuid",

&#x20; "aggregateVersion": 5,

&#x20; "actorUserId": "actor-uuid",

&#x20; "correlationId": "correlation-uuid",

&#x20; "causationId": "command-uuid",

&#x20; "data": {

&#x20;   "taskId": "task-uuid",

&#x20;   "projectId": "project-uuid",

&#x20;   "assigneeMemberId": "member-uuid",

&#x20;   "assigneeUserId": "recipient-uuid"

&#x20; }

}

```



The example is illustrative and does not represent a finalized event schema.



\### 11.2 Metadata Responsibilities



\- eventId: Unique event identifier used for traceability and duplicate detection.

\- eventType: Semantic classification of the business event.

\- eventVersion: Version of the integration event contract.

\- source: Declared originating service.

\- occurredAt: Business event occurrence timestamp.

\- organizationId: Tenant identifier when applicable.

\- aggregateType: Type of originating aggregate.

\- aggregateId: Identifier of the originating aggregate.

\- aggregateVersion: Aggregate version when available.

\- actorUserId: User responsible for the original operation, when applicable.

\- correlationId: Identifier connecting related operations.

\- causationId: Identifier of the command or event that caused this occurrence.

\- data: Event-specific business information.



Global events may omit organizationId.



Event metadata does not replace authenticated transport identities or Kafka ACLs.



Aggregate versions must not be assumed to provide contiguous event sequences unless the publishing contract explicitly guarantees this behavior.



\## 12. Event Serialization and Evolution



JSON will be used as the initial event serialization format.



Event contracts must be stored in version control.



Suggested location:



&#x20;   docs/api/events/



Events must have explicit schemas and validation rules.



Compatibility principles:



\- Prefer backward-compatible changes.

\- Introduce optional fields when possible.

\- Do not silently change existing field semantics.

\- Do not remove required fields without a migration strategy.

\- Consumers must handle unknown optional fields safely.

\- Breaking changes require an explicit event versioning strategy.



JSON Schema may be used for initial event validation.



A schema registry may be introduced if contract complexity justifies centralized schema management.



Java native serialization must not be used as the integration event format.



Internal domain and persistence objects must not be serialized directly into integration events.



\## 13. Kafka Partitioning Strategy



\### 13.1 Partition Keys



Events associated with tenant-owned aggregates should use a stable key derived from the organization identifier and aggregate identifier.



Illustrative format:



&#x20;   organizationId:aggregateId



Global identity events may use the relevant user identifier.



The selected key must remain stable for related events.



\### 13.2 Ordering Guarantees



Kafka provides ordering within individual partitions.



The architecture must not assume global ordering across partitions or topics.



Events related to the same aggregate should be routed consistently to the same partition under the configured partitioning strategy.



Producer behavior, concurrent publishers, retry mechanisms, and partition count changes must be considered when preserving business ordering.



\### 13.3 Partition Count



Initial partition counts must remain modest and be documented.



Partition count decisions must consider:



\- Expected throughput.

\- Consumer parallelism.

\- Ordering requirements.

\- Infrastructure resources.

\- Future scalability.



Increasing partition counts may change key-to-partition mappings.



Such changes require explicit evaluation when ordering is important.



Partition counts must not be increased indiscriminately.



\## 14. Consumer Groups



Each independent consuming business capability must use its own consumer group.



Illustrative examples:



\- notification-project-consumer.

\- notification-organization-consumer.

\- project-customer-projection-consumer.

\- analytics-project-consumer — future.



Multiple instances of the same consuming capability may share a consumer group to distribute partition processing.



Independent capabilities that require the same events must use separate consumer groups.



Consumers must support rebalancing and recovery without assuming exclusive permanent ownership of a partition.



\## 15. Delivery Semantics



\### 15.1 At-Most-Once



Messages may be lost, while duplicate delivery is avoided under the relevant processing model.



This strategy is not appropriate for critical NEXUS business events.



\### 15.2 At-Least-Once



Messages may be delivered or processed multiple times.



NEXUS will design critical asynchronous workflows around at-least-once delivery and idempotent business processing.



This guarantee depends on correct publication, retention, acknowledgment, retry, and recovery configuration.



\### 15.3 Exactly-Once



Kafka supports exactly-once processing semantics for supported transactional Kafka workflows.



However, these capabilities do not automatically guarantee exactly-once effects in external PostgreSQL databases, email providers, or HTTP APIs.



NEXUS must not claim end-to-end exactly-once delivery without a verified implementation supporting that guarantee.



The initial objective is reliable event processing with effectively-once business effects where achievable through idempotency.



\## 16. Producer Reliability



Kafka producers must use appropriate reliability configuration.



Initial configuration principles:



\- Enable producer idempotence.

\- Require acknowledgments from in-sync replicas using acks=all.

\- Use bounded delivery timeouts.

\- Handle publication failures explicitly.

\- Preserve stable event identifiers.

\- Avoid uncontrolled application-level retry loops.



Producer idempotence reduces duplicates generated by supported Kafka producer retry scenarios.



It does not eliminate duplicates caused by repeated application-level publication or outbox recovery.



Production replication settings and minimum in-sync replica requirements must be defined according to the required durability guarantees.



A single local Kafka broker does not provide production-level high availability.



\## 17. Consumer Reliability



Consumers must:



\- Validate incoming event contracts.

\- Validate supported event versions.

\- Establish the relevant tenant context.

\- Process events using appropriate local transactions.

\- Detect duplicate business events.

\- Persist required business effects before committing corresponding offsets.

\- Handle transient and permanent failures explicitly.

\- Avoid uncontrolled retry loops.



Automatic offset commits must not be relied upon for critical processing.



Offset acknowledgment strategies must account for successful database transactions and partition processing order.



Consumers must not commit offsets in a way that skips unprocessed records.



\## 18. Transactional Outbox



Business events requiring reliable delivery must use the Transactional Outbox pattern.



The originating service must persist:



1\. The business state change.

2\. The corresponding outbox event.



Both changes must be stored within the same local database transaction.



An outbox publisher will publish committed events to Kafka.



Business operations must not depend on immediate Kafka availability when reliable outbox persistence has succeeded.



Outbox publication failures must remain recoverable.



The implementation details, concurrency strategy, publication ordering, and cleanup policy will be defined in ADR-008.



\## 19. Idempotent Consumers



Consumers must tolerate duplicate integration events.



For notification processing, the system must prevent duplicate notifications for the same event, recipient, and notification type.



The consumer may use:



\- Processed event records.

\- Unique database constraints.

\- Idempotent state transitions.

\- Atomic conditional updates.



Duplicate detection records and business effects must be persisted consistently.



A preliminary existence query alone must not be considered sufficient protection against concurrent duplicate processing.



Event replay policies must account for the retention period of duplicate detection records.



\## 20. Retry and Dead Letter Strategy



\### 20.1 Transient Failures



Examples:



\- Temporary database unavailability.

\- Temporary network failures.

\- Recoverable dependency failures.



Transient failures should use bounded retries with appropriate delays.



\### 20.2 Permanent Failures



Examples:



\- Invalid event schema.

\- Unsupported event version.

\- Irrecoverable business reference.

\- Invalid mandatory data.



Permanent failures must not generate indefinite retries.



\### 20.3 Dead Letter Topics



Events that cannot be processed successfully may be routed to dedicated Dead Letter Topics.



Dead Letter Topics must be associated with the relevant consumer capability.



Failed records should retain sufficient metadata for investigation:



\- Original event identifier.

\- Original topic.

\- Original partition and offset.

\- Consuming capability.

\- Failure classification.

\- Attempt count.

\- Failure timestamp.



Sensitive payloads and diagnostic details must be protected.



The original record must not be acknowledged as safely handled until the required dead-letter publication or alternative recovery mechanism has succeeded.



\### 20.4 Ordering Considerations



Non-blocking retry topics and dead-letter routing may cause later events to be processed before an earlier failed event.



Consumers requiring strict aggregate ordering must use an appropriate strategy, such as:



\- Partition-blocking retries.

\- Aggregate version validation.

\- Explicit reconciliation.

\- Controlled replay.



A generic retry policy must not be assumed suitable for every consumer.



\## 21. Event Retention and Replay



Kafka topic retention policies must be explicitly configured.



Retention must consider:



\- Operational recovery requirements.

\- Expected event volume.

\- Storage costs.

\- Privacy requirements.

\- Maximum tolerated consumer downtime.



Event replay may be used to:



\- Recover failed projections.

\- Rebuild derived read models.

\- Reprocess selected events after corrections.

\- Restore consumer processing state.



Replay must be controlled and auditable.



Historical events must not automatically trigger duplicate notifications or external side effects.



Event retention does not replace database backups or permanent audit storage.



\## 22. Multi-Tenant Event Security



Tenant-owned events must include the organization identifier.



Consumers must validate:



\- Tenant context.

\- Event contract.

\- Expected topic and authenticated producer permissions.

\- Relevant business identifiers.

\- Resource ownership when applicable.

\- Recipient eligibility when applicable.



Kafka topics will initially be shared across tenants.



The initial architecture will not create independent topics for every organization.



Kafka ACLs will protect service-level access to topics, not provide row-level or per-message tenant authorization.



Tenant isolation must therefore also be enforced by producer and consumer application logic.



Kafka events must never contain unnecessary personal information, passwords, raw tokens, or infrastructure credentials.



\## 23. Communication Security



Synchronous service communication must follow SECURITY.md.



Required mechanisms include:



\- Authenticated service identities.

\- Restricted OAuth 2.0 scopes.

\- User identity propagation where necessary.

\- TLS in production.

\- Independent resource authorization.



Kafka communication in production must use authenticated and encrypted connections.



Topic and consumer group permissions must follow least privilege.



Public clients must not connect directly to Kafka.



Service credentials must not imply unrestricted access to tenant data.



\## 24. Observability



Distributed communication must be observable.



Initial observability requirements:



\- Correlation identifiers.

\- Structured communication logs.

\- Request latency metrics.

\- Remote dependency error metrics.

\- Kafka producer failure metrics.

\- Consumer lag metrics.

\- Consumer processing duration.

\- Retry counts.

\- Dead Letter Topic metrics.

\- Outbox backlog metrics.



Distributed tracing should propagate appropriate trace context across HTTP requests and Kafka messages.



Logs and metrics must not expose sensitive event data or unnecessary personal information.



Correlation identifiers and tracing identifiers must remain conceptually distinct.



\## 25. Hexagonal Architecture Integration



Communication infrastructure must remain outside the business core.



Output ports may represent:



\- OrganizationMembershipPort.

\- CustomerValidationPort.

\- IntegrationEventOutboxPort.



Input adapters may include:



\- REST controllers.

\- Kafka consumers.

\- Scheduled infrastructure jobs.



Output adapters may include:



\- HTTP service clients.

\- Outbox persistence adapters.

\- Kafka publishing adapters.



Domain entities must not depend on KafkaTemplate, HTTP clients, or message broker configuration.



Kafka listeners must translate integration events into application-level operations.



Business logic must remain testable without running Kafka or remote HTTP services.



\## 26. Local Development Environment



Kafka will initially run through Docker Compose using a KRaft-based deployment.



The local environment may use a single combined broker and controller node.



Local configuration must support:



\- Reproducible topic provisioning.

\- Persistent storage where required.

\- Local development connectivity.

\- Integration testing.

\- Controlled environment reset.

\- Explicit configuration of advertised listeners.



Production configuration must independently address replication, authentication, TLS, broker availability, retention, and monitoring.



Exact Kafka and Spring Kafka versions will be selected in TECHNOLOGY\_STACK.md.



\## 27. Testing Strategy



\### 27.1 Unit Tests



Unit tests must verify:



\- Event generation.

\- Domain-to-integration event mapping.

\- Application orchestration.

\- Error classification.

\- Idempotent business behavior.



\### 27.2 REST Integration Tests



Tests must verify:



\- Valid communication contracts.

\- Authentication and authorization.

\- Timeout handling.

\- Remote service unavailability.

\- Invalid business references.

\- Cross-tenant access rejection.

\- Retry safety.



\### 27.3 Kafka Integration Tests



Kafka integration tests should use Testcontainers.



Tests must verify:



\- Successful event publication and consumption.

\- Correct topic routing.

\- Event serialization and deserialization.

\- Duplicate event handling.

\- Offset handling after successful processing.

\- Consumer recovery after failure.

\- Retry behavior.

\- Dead Letter Topic routing.

\- Ordering within relevant partitions.

\- Tenant context isolation.



\### 27.4 End-to-End Tests



The platform must verify representative distributed workflows.



Primary example:



1\. An authorized project manager assigns a task.

2\. Project Service commits the assignment and outbox record.

3\. The outbox publisher sends TaskAssigned.

4\. Notification Service consumes the event.

5\. The notification is persisted.

6\. The intended recipient retrieves the notification.



Tests must include Kafka unavailability and consumer failure scenarios.



\## 28. Rationale



Hybrid REST and Kafka communication has been selected because NEXUS contains both synchronous validation requirements and asynchronous business consequences.



REST provides a straightforward mechanism for operations requiring immediate responses.



Kafka provides persistent event distribution, independent consumer groups, controlled replay, and partition-based scalability.



The selected architecture allows services to react to business events without introducing unnecessary direct dependencies.



Kafka has been selected over alternative messaging systems because retained event streams and independent event consumers align with the intended evolution of NEXUS.



The decision also supports practical learning of distributed systems and event-driven architecture.



The architecture does not assume that Kafka is universally superior to RabbitMQ or simpler messaging technologies.



\## 29. Positive Consequences



\- Reduced unnecessary temporal coupling.

\- Independent event consumption.

\- Support for asynchronous workflows.

\- Controlled event replay.

\- Explicit communication contracts.

\- Potential independent consumer scalability.

\- Improved extensibility.

\- Support for eventual consistency.

\- Reduced direct dependency between event producers and consumers.



\## 30. Negative Consequences



\- Additional infrastructure complexity.

\- Distributed consistency challenges.

\- Duplicate event processing risks.

\- Partial failure scenarios.

\- Event ordering complexity.

\- Contract evolution requirements.

\- Additional security boundaries.

\- Increased monitoring and testing effort.

\- Potential accumulation of delayed or failed events.



\## 31. Risk Mitigation



The following measures will reduce identified risks:



\- Use REST only where immediate responses are required.

\- Publish integration events only when justified.

\- Implement Transactional Outbox for critical events.

\- Design idempotent consumers.

\- Define explicit versioned contracts.

\- Use stable partition keys.

\- Configure bounded retries.

\- Protect failed event recovery workflows.

\- Enforce tenant isolation.

\- Apply authenticated communication.

\- Monitor consumer lag and outbox backlog.

\- Test partial failure and recovery scenarios.

\- Avoid unnecessary messaging abstractions.



\## 32. Validation Criteria



This decision will be validated when:



\- Services communicate through documented contracts.

\- Synchronous validation failures are handled predictably.

\- Business events can be published and consumed successfully.

\- Duplicate events do not produce duplicate protected business effects.

\- Tenant isolation is preserved during event processing.

\- Consumers recover from temporary failures.

\- Critical business changes remain recoverable during Kafka outages.

\- Unsupported or permanently failing events are handled explicitly.

\- Relevant ordering requirements are verified.

\- Distributed workflows are traceable.

\- Integration tests execute successfully in CI.



\## 33. Related Documents



\- SYSTEM\_ARCHITECTURE.md

\- DOMAIN\_MODEL.md

\- NON\_FUNCTIONAL\_REQUIREMENTS.md

\- SECURITY.md

\- ADR-001 — Microservices Architecture

\- ADR-002 — Hexagonal Architecture

\- ADR-003 — Shared Multi-Tenancy Architecture

\- ADR-004 — Database per Service

\- ADR-006 — Authentication and Authorization

\- ADR-007 — Backend for Frontend

\- ADR-008 — Transactional Outbox



\## 34. Review Conditions



This decision must be reconsidered if:



\- Kafka introduces disproportionate operational complexity.

\- Event-driven communication cannot meet required consistency guarantees.

\- Inter-service dependencies produce unacceptable latency.

\- Event volume or retention requirements exceed infrastructure capacity.

\- Ordering requirements cannot be satisfied by the selected partitioning strategy.

\- Communication contracts introduce excessive coupling.

\- Alternative messaging technologies better address demonstrated business requirements.



Significant changes must be documented through a new Architecture Decision Record.



\## 35. Technical References



\- Apache Kafka Documentation: https://kafka.apache.org/documentation/

\- Apache Kafka Design: https://kafka.apache.org/design/

\- Spring for Apache Kafka: https://docs.spring.io/spring-kafka/reference/

\- RabbitMQ Streams: https://www.rabbitmq.com/docs/streams

\- RabbitMQ Queues: https://www.rabbitmq.com/docs/queues

