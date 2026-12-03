\# ADR-008 — Adoption of Transactional Outbox and Idempotent Consumers



\## 1. Status



Accepted — Pending implementation and validation.



\*\*Date:\*\* 2026-12-03



\## 2. Context



NEXUS follows a microservices architecture in which business services maintain independent PostgreSQL databases and communicate asynchronously through Apache Kafka.



Certain business operations must produce integration events that other services can process independently.



For example, assigning a task within Project Service must produce a TaskAssigned event that Notification Service can consume.



Persisting business data and publishing an integration event directly to Kafka involves two independent systems.



A failure between these operations may introduce inconsistencies, lost events, or events representing business changes that were never committed.



A reliable event publication and consumption strategy must be selected without relying on distributed ACID transactions across PostgreSQL and Kafka.



\## 3. Decision Drivers



The following factors influence this architectural decision:



\- Reliable integration event publication.

\- Local transactional consistency.

\- Prevention of lost business events.

\- Duplicate event handling.

\- Recovery from infrastructure failures.

\- Service autonomy.

\- Event ordering.

\- Idempotent business processing.

\- Tenant isolation.

\- Observability.

\- Horizontal scalability.

\- Operational complexity.

\- Development and maintenance effort.

\- Compatibility with Hexagonal Architecture.



\## 4. Considered Alternatives



\### 4.1 Direct Database Write and Kafka Publication



Business services would persist their business changes and publish integration events directly to Kafka.



Advantages:



\- Simple implementation.

\- Reduced database storage requirements.

\- Low publication latency when infrastructure is available.



Disadvantages:



\- Database and Kafka operations are not automatically atomic.

\- Events may be published for rolled-back business operations.

\- Committed business operations may fail to produce their corresponding events.

\- Recovery requires additional coordination.

\- Business operations may depend directly on Kafka availability.



This approach is unsuitable for critical integration events.



\### 4.2 Publication After Transaction Commit



Integration events would be published after the business database transaction has successfully committed.



Advantages:



\- Prevents normal publication before successful business transaction completion.

\- Relatively simple integration with Spring transaction events.



Disadvantages:



\- Application failure after commit but before publication may result in lost events.

\- In-memory callbacks do not provide durable recovery by themselves.

\- Kafka publication failures require additional persistence mechanisms.



An after-commit listener alone does not satisfy the required reliability guarantees.



\### 4.3 Distributed Transactions



Database and messaging operations would attempt to participate in a coordinated distributed transaction.



Advantages:



\- Potential atomic coordination where all participating technologies support the required protocol.



Disadvantages:



\- Increased infrastructure and coordination complexity.

\- Additional availability dependencies.

\- Reduced service autonomy.

\- Technology compatibility limitations.

\- Difficult recovery and operational management.



NEXUS will not rely on distributed two-phase commit across PostgreSQL and Kafka.



\### 4.4 Transactional Outbox with Polling Publisher



Business changes and pending integration events would be persisted in the same local database transaction.



An independent publishing process would retrieve committed outbox records and publish them to Kafka.



Advantages:



\- Atomic persistence of business changes and corresponding events.

\- Durable recovery following application failures.

\- Reduced dependency on immediate Kafka availability.

\- Explicit control over retry and publication behavior.

\- Compatibility with existing PostgreSQL infrastructure.



Disadvantages:



\- Additional database tables and indexes.

\- Periodic polling overhead.

\- Potential publication latency.

\- Duplicate publication remains possible.

\- Ordering and publisher concurrency require explicit management.

\- Additional monitoring and cleanup requirements.



\### 4.5 Transactional Outbox with Change Data Capture



Committed outbox changes would be captured through a CDC mechanism such as Debezium.



Advantages:



\- Reduced need for periodic application-level polling.

\- Efficient capture of committed database changes.

\- Integration with Kafka-based event streaming.

\- Potentially lower publication latency.



Disadvantages:



\- Additional connector infrastructure.

\- Logical replication configuration and permissions.

\- Connector monitoring and recovery requirements.

\- Additional operational knowledge.

\- Transaction log retention and replication slot management.



This approach remains a valid future evolution of the outbox architecture.



\## 5. Decision



NEXUS will adopt:



\- Transactional Outbox for critical integration event publication.

\- Polling Publisher as the initial event publication mechanism.

\- At-least-once delivery semantics within the supported failure and recovery model.

\- Idempotent Consumers for protected business effects.

\- Transactional Inbox or processed-event records where appropriate.

\- Explicit retry and failure recovery policies.

\- Tenant-aware event processing.

\- Controlled event retention and cleanup.



Business state changes and their corresponding outbox records must be persisted within the same local PostgreSQL transaction.



Kafka publication must occur independently after successful transaction completion.



The initial implementation will not require Debezium, Kafka Connect, or distributed transaction coordinators.



\## 6. Outbox Ownership



Each event-producing microservice must own its outbox persistence.



Initial event-producing services:



| Service | Database | Outbox |

|---|---|---|

| Identity Service | nexus\_identity | Local outbox\_events |

| Organization Service | nexus\_organization | Local outbox\_events |

| CRM Service | nexus\_crm | Local outbox\_events |

| Project Service | nexus\_project | Local outbox\_events |



Notification Service may introduce its own outbox if it becomes responsible for publishing integration events.



Outbox tables must not be centralized in a database shared by multiple business services.



Every outbox record must be stored in the same database as the corresponding business operation.



Outbox records represent infrastructure-level reliability information rather than authoritative business aggregates.



\## 7. Event Persistence



When a business operation produces an integration event, the application must:



1\. Validate authentication and authorization where applicable.

2\. Validate tenant ownership.

3\. Execute the business operation.

4\. Generate the required domain event.

5\. Map the domain event to an integration event.

6\. Persist the business state change.

7\. Persist the corresponding outbox record.

8\. Commit the local database transaction.



If any required persistence operation fails, the transaction must be rolled back.



No integration event may become eligible for publication before the corresponding business transaction has committed.



The integration event identifier must be generated once and remain stable across publication retries.



\## 8. Outbox Data Model



Each producing service will maintain an outbox\_events table.



The initial conceptual model includes:



| Field | Type | Purpose |

|---|---|---|

| event\_id | UUID | Unique integration event identifier |

| event\_type | VARCHAR | Integration event type |

| event\_version | INTEGER | Event contract version |

| organization\_id | UUID | Tenant identifier when applicable |

| aggregate\_type | VARCHAR | Originating aggregate type |

| aggregate\_id | UUID | Originating aggregate identifier |

| aggregate\_version | BIGINT | Business aggregate version, if applicable |

| stream\_sequence | BIGINT | Publication order within an aggregate stream, when required |

| topic | VARCHAR | Approved destination topic |

| message\_key | VARCHAR | Stable Kafka partition key |

| payload | JSONB | Serialized integration event envelope |

| status | VARCHAR | Publication lifecycle status |

| attempts | INTEGER | Recorded publication attempt count |

| occurred\_at | TIMESTAMPTZ | Business event occurrence time |

| created\_at | TIMESTAMPTZ | Outbox persistence timestamp |

| next\_attempt\_at | TIMESTAMPTZ | Earliest eligible retry time |

| published\_at | TIMESTAMPTZ | Successful publication timestamp |

| last\_error | VARCHAR | Sanitized failure information |



The event envelope must remain consistent with ADR-005.



Business event content must remain immutable after persistence.



Publication metadata may be updated by the publishing process.



Event payloads must not contain credentials or unnecessary personal information.



\## 9. Outbox Lifecycle



Initial publication statuses:



\- PENDING.

\- PUBLISHED.

\- FAILED.



\### 9.1 PENDING



The event has been durably persisted but has not yet been recorded as successfully published.



Pending events may be eligible for initial publication or scheduled retry.



\### 9.2 PUBLISHED



Kafka has acknowledged successful publication, and the publisher has recorded that result in PostgreSQL.



This status does not indicate that every consumer has processed the event.



\### 9.3 FAILED



The event requires explicit intervention because automatic publication attempts have been exhausted or a permanent publication error has been identified.



Failed events must remain recoverable.



They must not be silently deleted.



\### 9.4 State Transitions



```mermaid

stateDiagram-v2

&#x20;   \[\*] --> PENDING

&#x20;   PENDING --> PENDING: Retry

&#x20;   PENDING --> PUBLISHED: Broker acknowledgement

&#x20;   PENDING --> FAILED: Permanent error or retry exhaustion

&#x20;   FAILED --> PENDING: Authorized recovery

```



A PROCESSING state with leases may be introduced if concurrent publishers are required in the future.



\## 10. Polling Publisher



Each producing microservice will maintain an infrastructure-level outbox publisher.



The publisher must:



1\. Retrieve eligible committed outbox records.

2\. Validate the configured publication destination.

3\. Publish each event using its original event identifier and message key.

4\. Wait for the required Kafka acknowledgment.

5\. Mark the event as published only after successful acknowledgment.

6\. Record failures and schedule retries when appropriate.

7\. Preserve applicable event ordering requirements.



The publisher must use bounded batch sizes and delivery timeouts.



Polling intervals and batch sizes must be configurable.



The initial publisher may be implemented using Spring scheduling and Spring Kafka.



\## 11. Transaction Boundaries



The architecture must maintain separate transaction boundaries.



\### 11.1 Business Transaction



The business transaction includes:



\- Business state changes.

\- Outbox event persistence.

\- Required local consistency checks.



\### 11.2 Publication Operation



The publication operation communicates with Kafka after the originating business transaction has committed.



\### 11.3 Publication State Transaction



A separate local database transaction records the publication result.



The architecture must not assume atomicity between Kafka acknowledgment and the PostgreSQL publication-state update.



Database transactions should not remain open unnecessarily while waiting for Kafka network operations.



\## 12. Publisher Failure Scenarios



| Failure | Expected behavior |

|---|---|

| Business transaction fails | Business changes and outbox records are rolled back |

| Application fails after commit | Pending event remains recoverable |

| Kafka unavailable | Event remains pending or enters recoverable failure state |

| Kafka accepts event but acknowledgment is lost | Publication may be retried |

| Publisher fails after Kafka acknowledgment | Event may be published again |

| Publication-state update fails | Event remains eligible for recovery |

| Permanent serialization error | Event is retained for investigation |

| Database unavailable during polling | Publisher retries when database access becomes available |



Duplicate publication must be considered an expected distributed failure scenario.



The architecture must not claim end-to-end exactly-once delivery.



\## 13. Publication Concurrency



The initial implementation will use one active publishing worker per producing service.



Overlapping scheduled executions must be prevented.



Other service instances must not activate additional publishers unless an appropriate coordination mechanism has been implemented.



This initial restriction reduces concurrency and ordering complexity but introduces a publication availability limitation.



Future concurrent publication may use:



\- PostgreSQL row-level locking.

\- FOR UPDATE SKIP LOCKED.

\- Atomic batch claiming.

\- Time-limited processing leases.

\- Claim ownership tokens.

\- Recovery of expired claims.



A concurrent implementation must explicitly address:



\- Duplicate claims.

\- Worker termination.

\- Lease expiration.

\- Stale worker updates.

\- Event ordering.

\- Database lock duration.

\- Duplicate publication.



SKIP LOCKED alone does not provide complete publication coordination or business ordering guarantees.



\## 14. Event Ordering



Events must preserve the ordering required by their consuming business capabilities.



Tenant-owned events should use the stable partition key established in ADR-005:



&#x20;   organizationId:aggregateId



Global identity events may use their corresponding global aggregate identifier.



Where strict aggregate ordering is required:



\- Publication sequence information must be assigned consistently within the business transaction.

\- Concurrent aggregate changes must be coordinated through appropriate locking or versioning.

\- Earlier unpublished events must not be bypassed by later events belonging to the same ordered stream.

\- Retries and failed events must preserve the defined ordering policy.



Aggregate versions must not be assumed to provide a contiguous integration event sequence.



A separate stream sequence may be used where multiple events can be produced for one aggregate version.



The initial publisher should allow independent aggregate streams to progress when another stream is temporarily blocked.



Kafka partition ordering does not correct events that were published in the wrong business order.



Global event ordering across all aggregates and services is not required.



\## 15. Publication Retry Policy



Transient publication failures must be retried using bounded backoff.



The retry policy should include:



\- Configurable initial delay.

\- Exponential backoff.

\- Maximum delay.

\- Jitter.

\- Maximum automatic attempt count.

\- Failure classification.



Initial illustrative configuration:



| Parameter | Proposed value |

|---|---|

| Polling interval | 1 second |

| Maximum batch size | 50 events |

| Initial retry delay | 1 second |

| Maximum retry delay | 5 minutes |

| Maximum automatic attempts | 20 |



These values are initial development parameters and must be validated through testing.



System-wide Kafka outages should avoid exhausting individual event retry budgets unnecessarily.



The publisher may pause or reduce publication attempts during a confirmed infrastructure outage.



Failed events must remain visible and recoverable through controlled operational procedures.



\## 16. Kafka Producer Reliability



Kafka publication must comply with ADR-005.



Required principles include:



\- Producer idempotence.

\- Appropriate acknowledgment configuration.

\- Stable event identifiers.

\- Stable partition keys.

\- Bounded delivery timeouts.

\- Explicit publication failure handling.



Kafka producer idempotence reduces duplicates generated by supported producer retry scenarios.



It does not eliminate duplicates caused by application restart, outbox recovery, or repeated application-level publication.



An event must not be marked as published merely because it has been submitted to an asynchronous producer API.



The publisher must observe the required successful broker acknowledgment.



\## 17. Idempotent Consumers



Every critical integration event consumer must tolerate duplicate processing.



An idempotent consumer must ensure that repeated processing of the same event does not produce duplicated protected business effects.



Examples:



\- Repeated TaskAssigned events must not create duplicate notifications.

\- Repeated CustomerUpdated events must not incorrectly overwrite newer projection data.

\- Repeated MemberRemoved events must not corrupt historical assignments.



Idempotency must be enforced using appropriate durable mechanisms rather than only in-memory caches.



\## 18. Transactional Inbox Pattern



Consumers may maintain a local processed\_events table.



Initial conceptual model:



| Field | Type | Purpose |

|---|---|---|

| consumer\_name | VARCHAR | Stable consuming capability identifier |

| event\_id | UUID | Original integration event identifier |

| organization\_id | UUID | Tenant identifier when applicable |

| event\_type | VARCHAR | Processed event type |

| processed\_at | TIMESTAMPTZ | Processing timestamp |



The combination of consumer\_name and event\_id must be unique.



Consumer identity must remain stable across deployments when the same business capability is being executed.



The processed-event record and associated local business effects must be committed within the same local database transaction.



A preliminary existence query alone is insufficient to prevent concurrent duplicate processing.



Atomic insertion with a uniqueness constraint may be used to claim an event for transactional processing.



If business processing fails, the processed-event insertion must also be rolled back.



\## 19. Consumer Processing Flow



A consumer receiving an integration event must:



1\. Validate the event contract.

2\. Validate event type and supported version.

3\. Establish the tenant and source context.

4\. Begin the required local database transaction.

5\. Attempt to register the event for idempotent processing.

6\. Skip business processing if the event has already been processed successfully.

7\. Execute the applicable business operation.

8\. Persist the resulting business state.

9\. Commit the local transaction.

10\. Confirm the corresponding Kafka offset.



Offsets must not be confirmed before successful durable processing.



When processing fails, the local transaction must roll back and the event must remain eligible for retry or controlled failure handling.



\## 20. Notification Service Idempotency



Notification Service must prevent duplicated notifications for the same integration event, recipient, and notification type.



An additional business-level uniqueness constraint should be maintained:



&#x20;   UNIQUE (source\_event\_id, recipient\_user\_id, type)



Required uniqueness fields must be non-null for this notification category.



This constraint complements processed-event tracking.



A single event may legitimately generate notifications for multiple recipients.



Notification generation must enforce recipient eligibility and tenant boundaries.



A processed-event record must not cause unrelated consumer capabilities to skip required processing.



\## 21. Consumer Failure Scenarios



| Failure | Expected behavior |

|---|---|

| Failure before database commit | Business changes and processed-event record roll back |

| Failure after database commit but before offset confirmation | Event may be delivered again and must be handled idempotently |

| Duplicate event received | Existing processing record prevents duplicated effects |

| Invalid event schema | Event follows permanent failure policy |

| Temporary database failure | Event remains recoverable through retry |

| Unsupported event version | Event is retained for investigation |

| Dead Letter Topic publication fails | Original record must not be acknowledged as safely handled |



Consumer offset management must preserve the processing requirements established in ADR-005.



\## 22. External Side Effects



Transactional inbox processing protects local database effects.



It does not automatically make external HTTP requests, emails, SMS messages, or payment operations exactly-once.



External side effects may require:



\- Provider-supported idempotency keys.

\- Independent delivery records.

\- Additional outbox mechanisms.

\- Explicit delivery state.

\- Reconciliation procedures.

\- Controlled retry strategies.



The initial in-app notification workflow will persist notifications in Notification Service's local database.



External notification channels must define their own delivery guarantees before implementation.



\## 23. Retry and Dead Letter Topics



Publication failures and consumer processing failures must remain distinct.



\### 23.1 Publisher Failures



Events that have not been successfully published to Kafka must remain in the originating service's outbox.



The outbox remains responsible for publication recovery.



\### 23.2 Consumer Failures



Events that have been published but cannot be processed by a consuming capability may follow the retry and Dead Letter Topic strategy established in ADR-005.



Dead-letter publication must preserve relevant diagnostic metadata.



Dead Letter Topics must be monitored and protected against unauthorized access.



\### 23.3 Controlled Replay



Recovery operations must preserve the original event identifier.



Replaying a failed event must not unnecessarily repeat business effects that have already succeeded.



Invalid event corrections must follow explicit contract and identity policies rather than silently modifying historical event facts.



\## 24. Tenant Isolation and Security



Outbox and inbox records associated with tenant-owned events must include the organization context.



Publishers and consumers must preserve tenant ownership throughout asynchronous execution.



Background publishers may process records from multiple tenants only through explicitly authorized infrastructure capabilities.



Outbox publication must not require the original user's session to remain active.



A committed historical event represents an occurrence, not a new authorization grant.



Consumers must independently enforce applicable business eligibility and security requirements.



Events must not contain:



\- Passwords.

\- Authentication tokens.

\- Session credentials.

\- Private signing keys.

\- Database credentials.

\- Unnecessary personal information.



Kafka destinations must come from trusted application configuration or validated event mappings.



\## 25. Retention and Cleanup



Outbox records must not accumulate indefinitely.



Published records may be removed through controlled cleanup procedures after a documented retention period.



Initial development retention proposal: seven days for published outbox records.



Pending and failed records must not be removed by ordinary published-event cleanup.



Processed-event retention must account for:



\- Kafka topic retention.

\- Maximum expected consumer downtime.

\- Dead Letter Topic recovery.

\- Historical event replay.

\- Database backup and recovery.

\- Applicable privacy requirements.



Deleting duplicate-detection records may allow old events to produce repeated business effects.



Idempotency records must therefore be retained for the supported replay horizon or protected by another durable business-level mechanism.



Final production retention policies must be established before deployment.



\## 26. Database Indexing



Outbox tables must support efficient retrieval of eligible records.



Indexes should account for:



\- Publication status.

\- Next eligible attempt timestamp.

\- Aggregate stream identity.

\- Publication sequence.

\- Creation timestamp.



Partial indexes may be used to optimize pending-event retrieval.



Published records should not unnecessarily increase the cost of ordinary polling.



Indexes and batch sizes must be validated against representative event volumes and execution plans.



\## 27. Hexagonal Architecture Integration



Outbox and inbox mechanisms must respect ADR-002.



\### 27.1 Domain Layer



Responsibilities:



\- Business state changes.

\- Domain invariants.

\- Domain event generation.



Domain entities must not depend on Kafka or outbox persistence classes.



\### 27.2 Application Layer



Responsibilities:



\- Use case execution.

\- Integration event mapping.

\- Outbox persistence coordination.

\- Logical transaction boundaries.

\- Consumer application operations.



Example output port:



&#x20;   IntegrationEventOutboxPort



\### 27.3 Infrastructure Layer



Responsibilities:



\- Outbox persistence adapter.

\- Outbox JPA entities or SQL mappings.

\- Scheduled publisher.

\- Kafka producer.

\- Kafka consumer.

\- Processed-event persistence.

\- Transaction management.

\- Retry configuration.

\- Cleanup jobs.

\- Operational monitoring.



Technical polling and publication concerns must remain independent of domain entities.



\## 28. Observability



The platform must monitor:



\- Pending outbox event count.

\- Age of the oldest pending event.

\- Publication attempt count.

\- Publication success and failure rate.

\- Failed outbox event count.

\- Publication latency.

\- Consumer processing latency.

\- Duplicate event detection count.

\- Consumer lag.

\- Dead Letter Topic activity.

\- Cleanup execution results.



Alerts should identify persistent publication failures and growing outbox backlogs.



Monitoring must distinguish between events that have been persisted, published, and consumed.



Structured logs should include event identifiers and correlation identifiers without exposing sensitive payloads.



\## 29. Backup and Recovery



Recovery procedures must account for both business state and messaging state.



Restoring a service database may reintroduce previously published outbox records or remove processed-event records.



Recovery must consider:



\- Business data consistency.

\- Outbox publication state.

\- Kafka retention.

\- Consumer offsets.

\- Duplicate-detection records.

\- Derived projections.

\- External side effects.



Database restoration and Kafka offset changes must follow documented reconciliation procedures.



Resetting consumer offsets must not be treated as an ordinary unrestricted administrative operation.



\## 30. Testing Strategy



\### 30.1 Unit Tests



Tests must verify:



\- Domain event generation.

\- Integration event mapping.

\- Publication failure classification.

\- Retry calculation.

\- Idempotent application behavior.



\### 30.2 PostgreSQL Integration Tests



Tests must verify:



\- Atomic business and outbox persistence.

\- Rollback of both records following failure.

\- Correct pending-event retrieval.

\- Retry scheduling.

\- Publication-state updates.

\- Duplicate-detection constraints.

\- Atomic inbox and business effect persistence.

\- Tenant context preservation.



\### 30.3 Kafka Integration Tests



Tests must verify:



\- Successful outbox publication.

\- Correct event serialization.

\- Correct topic and partition key.

\- Broker unavailability.

\- Recovery following broker restart.

\- Duplicate publication.

\- Duplicate consumer delivery.

\- Offset handling.

\- Dead Letter Topic routing.



PostgreSQL and Kafka integration tests should use Testcontainers.



\### 30.4 Failure Injection Tests



Tests must simulate:



\- Application termination after business commit.

\- Publisher termination after Kafka acknowledgment.

\- Database failure during publication-state update.

\- Consumer termination after database commit.

\- Concurrent duplicate consumer processing.

\- Temporary infrastructure unavailability.

\- Out-of-order events.

\- Invalid event schemas.



Failure injection tests must verify observable recovery behavior rather than only mocked method invocations.



\## 31. Rationale



Transactional Outbox has been selected because NEXUS requires reliable communication between independently deployed services without introducing distributed database transactions.



Persisting business changes and integration events atomically within PostgreSQL prevents the application-level inconsistency associated with independent database and message broker writes.



Polling Publisher provides a practical initial implementation without introducing additional CDC infrastructure.



Idempotent Consumers address duplicate delivery and publication scenarios that remain possible in distributed systems.



The architecture prioritizes recoverability, explicit consistency boundaries, and verifiable business effects over unsupported exactly-once guarantees.



\## 32. Positive Consequences



\- Atomic persistence of business changes and event intent.

\- Improved recovery from application failures.

\- Reduced dependency on immediate Kafka availability.

\- Explicit event publication lifecycle.

\- Improved visibility into failed publications.

\- Protection against duplicated local business effects.

\- Compatibility with independent service databases.

\- Support for future CDC-based publication.



\## 33. Negative Consequences



\- Additional database storage.

\- Periodic polling overhead.

\- Potential publication delays.

\- Additional persistence and cleanup mechanisms.

\- Increased implementation complexity.

\- Duplicate publication remains possible.

\- Ordering and concurrency require explicit coordination.

\- Additional recovery and monitoring requirements.



\## 34. Risk Mitigation



The following practices will reduce identified risks:



\- Persist outbox records atomically with business changes.

\- Preserve stable event identifiers.

\- Use bounded publication batches.

\- Prevent overlapping initial publishers.

\- Apply controlled retry policies.

\- Maintain durable duplicate-detection records.

\- Confirm offsets only after successful processing.

\- Monitor outbox backlog and failed events.

\- Enforce event ordering where required.

\- Preserve tenant context.

\- Test infrastructure failures.

\- Introduce CDC only when justified by demonstrated requirements.



\## 35. Validation Criteria



This decision will be validated when:



\- Business changes and corresponding outbox records commit atomically.

\- Rolled-back business operations do not produce publishable events.

\- Events remain recoverable during temporary Kafka outages.

\- Publisher failures do not silently discard pending events.

\- Duplicate events do not produce duplicated protected business effects.

\- Consumer offsets are confirmed only after safe processing.

\- Relevant event ordering requirements are preserved.

\- Failed events remain visible and recoverable.

\- Tenant isolation is maintained throughout event processing.

\- Integration and failure recovery tests execute successfully in CI.



\## 36. Open Implementation Decisions



The following details require further technical validation:



\- Exact outbox SQL schema.

\- Final event sequence allocation strategy.

\- Polling interval and batch size.

\- Retry limits and outage detection.

\- Publication-state transaction implementation.

\- Multi-instance publisher coordination.

\- Consumer transaction and acknowledgment integration.

\- Final retention periods.

\- Dead-letter recovery procedures.

\- Backup reconciliation strategy.

\- External notification provider idempotency.

\- Conditions for introducing Debezium.



\## 37. Related Documents



\- SYSTEM\_ARCHITECTURE.md

\- DOMAIN\_MODEL.md

\- SECURITY.md

\- NON\_FUNCTIONAL\_REQUIREMENTS.md

\- ADR-001 — Microservices Architecture

\- ADR-002 — Hexagonal Architecture

\- ADR-003 — Shared Multi-Tenancy Architecture

\- ADR-004 — Database per Service

\- ADR-005 — Event-Driven Communication



\## 38. Review Conditions



This decision should be reconsidered if:



\- Polling introduces unacceptable database overhead.

\- Publication latency exceeds business requirements.

\- Outbox volume exceeds validated processing capacity.

\- Publisher concurrency becomes difficult to manage safely.

\- Event recovery requirements justify CDC infrastructure.

\- Event ordering requirements cannot be satisfied.

\- Operational complexity becomes disproportionate to the reliability benefits.



A future migration towards Debezium-based CDC must preserve event contracts, event identifiers, tenant isolation, and consumer idempotency.



\## 39. Technical References



\- AWS Prescriptive Guidance — Transactional Outbox Pattern: https://docs.aws.amazon.com/prescriptive-guidance/latest/cloud-design-patterns/transactional-outbox.html

\- Apache Kafka Design: https://kafka.apache.org/design/

\- PostgreSQL SELECT and Locking Clauses: https://www.postgresql.org/docs/current/sql-select.html

\- Debezium Outbox Event Router: https://debezium.io/documentation/reference/stable/transformations/outbox-event-router.html

\- Spring for Apache Kafka: https://docs.spring.io/spring-kafka/reference/

