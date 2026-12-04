\# NEXUS — Security Architecture



\*\*Document version:\*\* 1.0  

\*\*Project:\*\* NEXUS  

\*\*Status:\*\* Draft  

\*\*Security framework:\*\* Spring Security  

\*\*Authentication standards:\*\* OAuth 2.0 / OpenID Connect  

\*\*Authorization model:\*\* Organization-scoped RBAC  

\*\*Security reference:\*\* OWASP ASVS Level 2



\---



\## 1. Introduction



\### 1.1 Purpose



This document defines the security architecture, security policies, and protection mechanisms of NEXUS.



Its purpose is to protect user identities, organizational information, business operations, infrastructure, and communication channels against unauthorized access, manipulation, and disclosure.



\### 1.2 Security Objectives



NEXUS must preserve:



\- Confidentiality.

\- Integrity.

\- Availability.

\- Authentication.

\- Authorization.

\- Accountability.

\- Privacy.

\- Tenant isolation.



\### 1.3 Security Principles



The platform will follow these principles:



\- Secure by design.

\- Secure by default.

\- Defense in depth.

\- Principle of least privilege.

\- Explicit authorization.

\- Deny by default.

\- Separation of responsibilities.

\- Continuous security validation.

\- Data minimization.

\- No implicit trust between services.



\---



\## 2. Threat Model



\### 2.1 Protected Assets



Critical assets include:



\- User credentials.

\- Authentication tokens and sessions.

\- Cryptographic signing keys.

\- Organization membership information.

\- Customer personal information.

\- Project and task information.

\- Business events.

\- Audit records.

\- Database credentials.

\- Infrastructure secrets.

\- Source code and build artifacts.



\### 2.2 Threat Actors



Potential threat actors include:



\- Unauthenticated external attackers.

\- Malicious authenticated users.

\- Users attempting privilege escalation.

\- Users attempting cross-tenant access.

\- Compromised employee accounts.

\- Compromised microservices.

\- Malicious or compromised software dependencies.



\### 2.3 STRIDE Threat Analysis



| Threat | Example | Primary mitigation |

|---|---|---|

| Spoofing | Impersonating another user | Authentication and token validation |

| Tampering | Modifying business data without authorization | Authorization and integrity controls |

| Repudiation | Denying a sensitive operation | Audit logging |

| Information disclosure | Accessing another organization's customers | Tenant isolation |

| Denial of service | Exhausting API resources | Rate limiting and resource limits |

| Elevation of privilege | Team member gaining owner permissions | RBAC and privilege assignment restrictions |



Threat modeling must be revisited when introducing significant architectural changes.



\---



\## 3. Trust Boundaries



The following trust boundaries must be explicitly protected:



1\. Browser to API Gateway.

2\. API Gateway to backend services.

3\. Microservice to microservice.

4\. Microservice to database.

5\. Microservice to Kafka.

6\. Application to external providers.

7\. CI/CD pipeline to deployment infrastructure.



Requests crossing a trust boundary must be authenticated and authorized where applicable.



Internal network access must not be considered sufficient proof of trust.



\---



\## 4. Identity and Authentication



\### 4.1 Identity Service



The Identity Service is responsible for:



\- User registration.

\- Authentication.

\- Email verification.

\- Password management.

\- Account status management.

\- Authorization server functionality.

\- Token issuance.

\- Refresh session management.

\- Signing key management.

\- Session revocation.



Spring Security and Spring Authorization Server will provide the foundation for authentication.



Custom cryptographic algorithms and custom token protocols must not be implemented.



\### 4.2 Account Registration



User registration must:



\- Validate email addresses.

\- Enforce email uniqueness.

\- Apply password policies.

\- Hash passwords before persistence.

\- Require email verification before normal account activation.

\- Avoid exposing sensitive account information.

\- Apply abuse prevention controls.



Email verification tokens must be random, single-use, time-limited, and stored securely.



\### 4.3 Password Policy



Initial password requirements:



\- Minimum length: 15 characters for password-only authentication.

\- Maximum supported length: at least 64 characters.

\- Password managers and password pasting must be supported.

\- Common and compromised passwords must be rejected.

\- Arbitrary character composition rules should not be required.

\- Periodic password changes must not be mandatory without a security reason.



Passwords must never be silently truncated.



\### 4.4 Password Storage



Passwords will be hashed using Argon2id.



Initial minimum parameters:



\- Memory: 19 MiB.

\- Iterations: 2.

\- Parallelism: 1.



Parameters must be benchmarked and adjusted according to available resources and security requirements.



A unique random salt must be used for every password.



Password hashing must be implemented through established security libraries.



Passwords must never be:



\- Stored in plaintext.

\- Logged.

\- Included in API responses.

\- Included in business events.

\- Stored using reversible encryption.



\### 4.5 Login Protection



Authentication endpoints must implement:



\- Rate limiting.

\- Protection against credential stuffing.

\- Protection against brute-force attacks.

\- Generic authentication error messages.

\- Security event logging.

\- Progressive delays or temporary restrictions where appropriate.



Account protection mechanisms must avoid introducing unnecessary denial-of-service vulnerabilities.



\### 4.6 Password Recovery



Password recovery must use secure, random, single-use tokens.



Initial token expiration: 15 minutes.



Recovery tokens must:



\- Be stored as secure hashes.

\- Be invalidated after use.

\- Never appear in application logs.

\- Be associated with the intended account.



Successful password recovery must revoke existing refresh sessions.



\### 4.7 Multi-Factor Authentication



Multi-factor authentication is planned as a P1 capability.



Preferred mechanisms:



\- WebAuthn / passkeys.

\- TOTP-based authentication.



Production deployment must evaluate mandatory MFA for privileged accounts.



\---



\## 5. OAuth 2.0 and OpenID Connect



\### 5.1 Authorization Server



The Identity Service will host the authorization server.



It will expose standards-based authentication and authorization endpoints.



Supported flows:



\- Authorization Code Flow with PKCE.

\- Refresh Token Flow.

\- Client Credentials Flow for service identities.



The following flows must not be used:



\- Implicit Grant.

\- Resource Owner Password Credentials Grant.



\### 5.2 Backend for Frontend



The API Gateway will also provide Backend for Frontend (BFF) capabilities.



The BFF will act as the confidential OAuth client for the Angular application.



Responsibilities:



\- Initiate authentication flows.

\- Manage browser sessions.

\- Store OAuth tokens server-side.

\- Refresh access tokens.

\- Relay access tokens to backend services.

\- Apply CSRF protection.

\- Coordinate logout.



Angular must not directly manage long-lived authentication tokens.



The BFF must not own business authorization rules.



\### 5.3 Browser Session Security



Browser authentication will use a secure session cookie.



Production cookie configuration:



\- HttpOnly: true.

\- Secure: true.

\- SameSite: Lax unless a documented flow requires otherwise.

\- Path: /.

\- No unnecessarily broad Domain attribute.



A host-only cookie should be used.



The application should use the `\_\_Host-` cookie prefix where supported.



Session identifiers must be rotated after successful authentication.



Session state must be stored server-side.



Distributed session storage may be introduced when multiple BFF instances are deployed.



\### 5.4 CSRF Protection



Cookie-authenticated endpoints must implement CSRF protection.



State-changing requests must require a valid CSRF token.



The CSRF token must be bound to the corresponding session.



SameSite cookies provide an additional protection layer but must not replace CSRF validation.



OAuth authentication flows must validate state and use PKCE. OpenID Connect nonce validation must be applied where required.



\---



\## 6. Access Token Architecture



\### 6.1 Token Format



Access tokens will use signed JSON Web Tokens.



Initial signing algorithm: RS256.



Asymmetric signing allows the Identity Service to retain the private signing key while resource services validate tokens using public keys.



\### 6.2 Token Claims



Example user access token payload:



```json

{

&#x20; "iss": "https://identity.nexus.example",

&#x20; "sub": "user-uuid",

&#x20; "aud": \["nexus-api"],

&#x20; "iat": 1795800000,

&#x20; "exp": 1795800300,

&#x20; "jti": "token-uuid",

&#x20; "scope": "nexus.api"

}

```



The example represents a decoded payload, not a complete signed token.



Access tokens must not contain:



\- Passwords.

\- Password hashes.

\- Refresh tokens.

\- Sensitive customer information.

\- Unnecessary personal information.



Organization roles will not be treated as authoritative solely because they appear in a token.



\### 6.3 Access Token Lifetime



Initial access token lifetime: 5 minutes.



Resource services must validate:



\- Signature.

\- Expected signing algorithm.

\- Issuer.

\- Audience.

\- Expiration.

\- Not-before claim when present.

\- Required scopes.

\- Relevant token type and identity context.



Tokens must be rejected when validation fails.



\### 6.4 Signing Keys



Signing keys must:



\- Be generated using established cryptographic libraries.

\- Be stored securely.

\- Never be committed to source control.

\- Support key rotation.

\- Include key identifiers.

\- Expose public verification keys through JWKS.



Key rotation must allow legitimate unexpired tokens to remain verifiable unless emergency revocation is required.



Compromised signing keys must be revoked through a documented incident response procedure.



\---



\## 7. Refresh Tokens and Session Management



\### 7.1 Refresh Token Format



Refresh tokens will be opaque, cryptographically random values.



Refresh tokens must not contain readable user information.



The authorization server must store secure token hashes rather than plaintext refresh tokens.



The BFF may retain the refresh token securely in server-side session storage.



\### 7.2 Refresh Token Rotation



Refresh tokens must be rotated after successful use.



When a refresh token is exchanged:



1\. The existing token is validated.

2\. The existing token is invalidated.

3\. A new access token is issued.

4\. A new refresh token is issued.

5\. The token family relationship is preserved.



Rotation must be transactionally consistent.



Concurrent refresh operations must be coordinated to prevent legitimate requests from triggering false reuse detection.



\### 7.3 Refresh Token Reuse Detection



Reuse of an invalidated refresh token must be treated as a potential session compromise.



The affected token family must be revoked when reuse is confirmed.



A security audit event must be generated.



\### 7.4 Session Lifetime



Initial session targets:



\- Access token lifetime: 5 minutes.

\- Refresh session inactivity timeout: 24 hours.

\- Absolute session lifetime: 7 days.



Refresh operations must not extend a session beyond its absolute expiration.



These values are initial security policy decisions and may be adjusted.



\### 7.5 Session Revocation



Sessions must be revocable following:



\- User logout.

\- Password reset.

\- Account suspension.

\- Account deactivation.

\- Detected refresh token reuse.

\- Confirmed security incidents.



Revoking a refresh session prevents future token refresh operations.



Immediate rejection of previously issued access tokens requires an additional revocation or account-status validation mechanism.



Protected services must not rely exclusively on access token expiration when immediate revocation is required.



\---



\## 8. Role-Based Access Control



\### 8.1 Authorization Model



NEXUS will use organization-scoped RBAC combined with resource-level authorization.



Authorization decisions must consider:



\- Authenticated identity.

\- Active account status.

\- Active organization status.

\- Active organization membership.

\- Assigned organizational role.

\- Required permission.

\- Resource ownership.

\- Resource-specific relationships.

\- Relevant business rules.



RBAC alone is not sufficient to prevent unauthorized access to individual resources.



\### 8.2 Organization Roles



Initial predefined roles:



\- ORGANIZATION\_OWNER.

\- ORGANIZATION\_ADMIN.

\- PROJECT\_MANAGER.

\- TEAM\_MEMBER.

\- VIEWER.



Each organization membership will have one predefined role in the initial release.



Custom roles are outside the initial release.



Platform administrators must use separate platform-level permissions.



\### 8.3 Permission Matrix



Legend:



\- A: Allowed within the organization, subject to business rules.

\- S: Allowed only within an explicitly authorized resource scope.

\- D: Denied.



| Operation | Owner | Admin | Manager | Member | Viewer |

|---|---|---|---|---|---|

| View organization | A | A | A | A | A |

| Update organization settings | A | D | D | D | D |

| Invite members | A | A | D | D | D |

| Assign eligible roles | A | S | D | D | D |

| Remove eligible members | A | S | D | D | D |

| Transfer ownership | A | D | D | D | D |

| Manage teams | A | A | D | D | D |

| View teams | A | A | S | S | S |

| Create customers | A | A | D | D | D |

| View customers | A | A | S | S | S |

| Update customers | A | A | D | D | D |

| Archive customers | A | A | D | D | D |

| Create projects | A | A | A | D | D |

| View projects | A | A | S | S | S |

| Update projects | A | A | S | D | D |

| Archive projects | A | A | S | D | D |

| Assign project members | A | A | S | D | D |

| Create tasks | A | A | S | D | D |

| View tasks | A | A | S | S | S |

| Update task details | A | A | S | D | D |

| Update task status | A | A | S | S | D |

| Assign tasks | A | A | S | D | D |

| Complete tasks | A | A | S | S | D |

| Reopen tasks | A | A | S | D | D |

| Add task comments | A | A | S | S | D |

| View organization dashboard | A | A | S | S | S |

| View audit records | A | A | D | D | D |

| Read own notifications | S | S | S | S | S |



\### 8.4 Resource-Level Authorization



Scoped permissions must follow explicit rules.



Project managers may manage projects for which they have been designated as responsible.



Team members may access projects in which they participate and tasks they are authorized to view.



Team members may update the status of tasks assigned to them, subject to lifecycle rules.



Viewers may only access resources explicitly made available to them.



Customer access for non-administrative roles must be limited to information necessary for authorized projects.



Dashboard information must respect the user's authorized data scope.



\### 8.5 Privilege Escalation Prevention



The system must prevent users from:



\- Assigning roles beyond their authorization.

\- Granting themselves additional permissions.

\- Modifying protected owner memberships.

\- Removing the last active organization owner.

\- Using membership invitations to bypass role restrictions.

\- Changing organization context to bypass authorization.



Organization administrators may manage eligible lower-privileged memberships but must not grant owner or administrator privileges.



Ownership transfer must be implemented as a dedicated, audited operation requiring explicit authorization.



\---



\## 9. Multi-Tenant Security



\### 9.1 Tenant Identification



Every organization-owned resource must contain an organization identifier.



The initial API design should use explicit organization-scoped routes.



Example:



```text

GET /api/v1/organizations/{organizationId}/projects/{projectId}

```



The organization identifier is a requested context, not proof of authorization.



\### 9.2 Tenant Context Validation



For every protected organization-scoped operation:



1\. Validate the authenticated identity.

2\. Validate the requested organization.

3\. Verify that the organization is active.

4\. Verify active user membership.

5\. Resolve the current role and permissions.

6\. Verify resource ownership.

7\. Evaluate resource-specific authorization.

8\. Execute the business operation.



\### 9.3 Authorization Source of Truth



The Organization Service is the authoritative source for:



\- Organization status.

\- Membership status.

\- Organizational role assignments.

\- Role-to-permission mappings.



The initial implementation will use synchronous authorization validation against the Organization Service for protected organization-scoped operations.



Account status must also be validated against authoritative security information when immediate account revocation is required.



Authorization caches must not introduce unacceptable revocation delays.



If required authorization information cannot be verified, the operation must fail closed.



\### 9.4 Persistence-Level Isolation



Persistence adapters must scope organization-owned queries by organization identifier.



Example repository operation:



```java

Optional<Project> findByIdAndOrganizationId(

&#x20;   UUID projectId,

&#x20;   UUID organizationId

);

```



Unscoped repository methods must not be used for ordinary tenant-owned resource access.



Tenant isolation must apply to:



\- Read operations.

\- Write operations.

\- Search operations.

\- Pagination.

\- Aggregations.

\- Background processing.

\- Exports.

\- Event consumption.



Database constraints must enforce local tenant-aware relationships where appropriate.



PostgreSQL Row-Level Security may be introduced as an additional defense layer after its interaction with connection pooling and application authorization has been validated.



\### 9.5 Cross-Tenant Access



Unauthorized cross-tenant resource access must be rejected.



The system should return a consistent not-found response where revealing resource existence would expose sensitive information.



Security logs must record relevant denied access attempts without exposing unnecessary business information.



\---



\## 10. API Gateway Security



The API Gateway must provide:



\- HTTPS termination or secure HTTPS forwarding.

\- Request routing.

\- Browser session management.

\- CSRF protection.

\- Token relay.

\- Request size limits.

\- Rate limiting.

\- Correlation ID propagation.

\- Controlled CORS configuration.

\- Security-related request filtering.



The gateway must remove or overwrite untrusted identity-related headers.



Internal identity headers supplied by external clients must not be trusted.



Business services must independently validate access tokens and enforce authorization.



The gateway must not be the only security boundary.



\---



\## 11. Microservice Security



\### 11.1 Resource Server Configuration



Every protected backend microservice must act as an OAuth 2.0 Resource Server.



Spring Security must enforce token validation before protected operations are executed.



Public endpoints must be explicitly defined.



All other endpoints must be denied by default.



\### 11.2 Service-to-Service Authentication



Machine-to-machine operations will use OAuth 2.0 Client Credentials.



Each service must have an independent service identity.



Service access tokens must contain:



\- An identifiable service principal.

\- Appropriate audience.

\- Restricted scopes.

\- Defined expiration.



Service identities must receive only the permissions required for their responsibilities.



User-context operations must preserve the authenticated user context where required.



A service credential must not automatically grant unrestricted access to tenant data.



\### 11.3 Internal Communication



Internal communication must use TLS in production.



Services must implement:



\- Connection timeouts.

\- Request timeouts.

\- Controlled retry policies.

\- Explicit authentication.

\- Explicit authorization.



Mutual TLS may be introduced as an additional protection mechanism.



\### 11.4 Network Exposure



Only intended public entry points may be exposed externally.



The following components must remain private unless explicitly required:



\- Business microservices.

\- PostgreSQL.

\- Kafka.

\- Internal management endpoints.

\- Monitoring infrastructure.



The authorization server's public OAuth and OpenID Connect endpoints must be exposed through an explicitly controlled entry point.



\---



\## 12. Kafka Security



\### 12.1 Authentication and Encryption



Production Kafka communication must use:



\- TLS encryption.

\- Authenticated client connections.

\- SASL/SCRAM or another approved authentication mechanism.

\- Independent service credentials.



\### 12.2 Topic Authorization



Kafka ACLs must restrict topic access.



Example permissions:



| Service | Produce | Consume |

|---|---|---|

| Identity | identity.events | None initially |

| Organization | organization.events | Required identity events |

| CRM | crm.events | Required organization events |

| Project | project.events | Required organization and CRM events |

| Notification | None initially | Approved business events |



Permissions must be restricted to required topics and consumer groups.



Administrative Kafka privileges must not be assigned to ordinary application services.



\### 12.3 Event Security



Business events must include appropriate contextual information:



\- Event identifier.

\- Event type.

\- Event version.

\- Occurrence timestamp.

\- Organization identifier when applicable.

\- Actor identifier when applicable.

\- Business resource identifiers.



Events must not contain:



\- Passwords.

\- Authentication tokens.

\- Signing keys.

\- Database credentials.

\- Unnecessary personal information.



Invitation delivery credentials, if required by a dedicated delivery workflow, must not be included in general business event topics.



\### 12.4 Event Validation



Consumers must validate:



\- Event schema.

\- Supported event version.

\- Required identifiers.

\- Expected producer or topic trust boundary.

\- Tenant context.

\- Business references.

\- Duplicate processing.



Kafka events must not be treated as trusted solely because they originate from the messaging infrastructure.



\### 12.5 Event Reliability



Critical event processing must use:



\- Transactional Outbox.

\- Idempotent consumers.

\- Controlled retries.

\- Dead Letter Topics.

\- Restricted access to failed message payloads.



Outbox and Dead Letter Topic retention must follow security and privacy policies.



\---



\## 13. Database Security



Each microservice must use independent database credentials.



Database permissions must follow the principle of least privilege.



Production database configuration must include:



\- Private network access.

\- Encrypted connections.

\- Restricted database accounts.

\- Secure credential management.

\- Backup encryption.

\- Controlled administrative access.



Runtime application accounts must not have unnecessary schema administration privileges.



Flyway migrations should use a separate migration identity in production.



Queries must use parameterized statements or equivalent safe persistence mechanisms.



Dynamic queries must not concatenate untrusted input into SQL.



\---



\## 14. Web Application Security



\### 14.1 Injection Prevention



The application must:



\- Validate external input.

\- Use parameterized database queries.

\- Avoid unsafe command execution.

\- Restrict dynamic query construction.

\- Validate file paths and external resource identifiers where applicable.



\### 14.2 Cross-Site Scripting



The Angular application must:



\- Use Angular's standard escaping and sanitization mechanisms.

\- Avoid unsafe HTML rendering.

\- Avoid unnecessary bypass of Angular security APIs.

\- Apply an appropriate Content Security Policy.

\- Treat user-generated content as untrusted.



\### 14.3 CORS



Cross-Origin Resource Sharing must use explicit allowed origins.



Wildcard origins must not be combined with credentialed requests.



The preferred production deployment will serve Angular and the BFF under the same origin.



\### 14.4 Security Headers



Production responses should include appropriate security headers:



\- Strict-Transport-Security.

\- Content-Security-Policy.

\- X-Content-Type-Options.

\- Referrer-Policy.

\- Permissions-Policy.

\- Frame restrictions through CSP frame-ancestors.



Authentication and sensitive responses must use appropriate cache-control directives.



\### 14.5 Server-Side Request Forgery



Server-side requests influenced by user input must be restricted.



External integrations must validate destination addresses and protocols.



Access to internal infrastructure and cloud metadata endpoints must be prevented where applicable.



\### 14.6 Mass Assignment



Request DTOs must explicitly define permitted input fields.



External requests must not be directly bound to persistence entities.



Fields such as organization ownership, roles, audit metadata, and internal security state must not be freely writable.



\### 14.7 Resource Consumption



APIs must enforce appropriate limits for:



\- Request body size.

\- Pagination size.

\- String lengths.

\- Collection sizes.

\- Concurrent expensive operations.

\- Authentication attempts.

\- Search and export operations.



\---



\## 15. Error Handling



The platform must provide consistent and secure error responses.



Expected HTTP status codes:



| Status | Meaning |

|---|---|

| 400 | Invalid request |

| 401 | Missing or invalid authentication |

| 403 | Authenticated but unauthorized |

| 404 | Resource unavailable or not found |

| 409 | Business or concurrency conflict |

| 429 | Request rate limit exceeded |

| 500 | Unexpected internal error |

| 503 | Required service unavailable |



Error responses must not expose:



\- Stack traces.

\- Internal SQL statements.

\- Credentials.

\- Internal filesystem paths.

\- Sensitive infrastructure information.



Detailed diagnostic information must remain in protected application logs.



\---



\## 16. Secrets Management



Secrets include:



\- Database passwords.

\- Kafka credentials.

\- OAuth client secrets.

\- Signing private keys.

\- External API keys.

\- Infrastructure credentials.



Secrets must never be committed to source control.



Local development may use environment variables and ignored environment files.



Production environments must use a dedicated secrets management mechanism.



Secrets must support:



\- Controlled access.

\- Rotation.

\- Revocation.

\- Environment separation.

\- Auditability.



Example environment files must contain placeholders only.



Production credentials must never be reused in development environments.



\---



\## 17. Security Logging and Auditing



\### 17.1 Security Events



The platform must audit relevant events, including:



\- Successful authentication.

\- Failed authentication.

\- Password changes.

\- Password recovery.

\- Session revocation.

\- Refresh token reuse.

\- Account suspension.

\- Organization membership changes.

\- Role changes.

\- Ownership transfers.

\- Privileged operations.

\- Relevant authorization failures.

\- Suspected cross-tenant access.



\### 17.2 Audit Record Content



Audit records should include:



\- Event identifier.

\- Timestamp.

\- Actor identifier.

\- Organization identifier when applicable.

\- Operation.

\- Affected resource.

\- Outcome.

\- Correlation identifier.



Audit records must be protected against unauthorized modification and deletion.



\### 17.3 Sensitive Logging Restrictions



Logs must never contain:



\- Passwords.

\- Raw authentication tokens.

\- Session identifiers.

\- Authorization headers.

\- Signing private keys.

\- Unnecessary personal information.



Security logs must follow documented retention and access policies.



\---



\## 18. Software Supply Chain Security



\### 18.1 Dependency Management



The project must:



\- Use supported dependency versions.

\- Prefer established libraries.

\- Use Spring Boot dependency management.

\- Use a compatible Spring Cloud release train.

\- Commit frontend dependency lockfiles.

\- Use reproducible dependency installation procedures.

\- Review new dependencies before introduction.

\- Avoid unnecessary dependencies.

\- Avoid untrusted artifact repositories.



Exact framework and dependency versions will be documented in a separate technology baseline.



\### 18.2 Automated Dependency Analysis



Initial tools:



\- Dependabot.

\- OWASP Dependency-Check.

\- npm audit.

\- Trivy.



Known vulnerabilities must be evaluated according to:



\- Severity.

\- Exploitability.

\- Application exposure.

\- Availability of fixes.

\- Compensating controls.



Critical and high-severity vulnerabilities must block releases unless a documented, time-limited exception is approved.



\### 18.3 Static Application Security Testing



CodeQL will be used to analyze supported Java and JavaScript/TypeScript source code.



Security findings must be reviewed and resolved according to their risk.



\### 18.4 Secret Detection



The repository and CI pipeline must include secret detection.



GitHub secret scanning and push protection should be enabled where available.



Exposed secrets must be revoked and rotated.



Removing a secret from the latest Git commit must not be considered sufficient remediation.



\### 18.5 Container Security



Container images must:



\- Use trusted base images.

\- Use minimal runtime environments.

\- Run as non-root users.

\- Avoid unnecessary packages.

\- Avoid embedded credentials.

\- Be scanned before release.

\- Use pinned image versions or digests.

\- Be rebuilt when relevant security updates are available.



\### 18.6 Software Bill of Materials



Release artifacts should include an SBOM using an established format such as CycloneDX or SPDX.



\### 18.7 CI/CD Security



CI/CD pipelines must:



\- Use least-privilege workflow permissions.

\- Pin third-party GitHub Actions to reviewed commit SHAs.

\- Protect deployment credentials.

\- Avoid executing untrusted contributions with privileged secrets.

\- Validate build and test results.

\- Protect the main branch.

\- Preserve release traceability.



Cloud deployment should use short-lived federated credentials rather than permanent cloud access keys where supported.



\---



\## 19. Privacy and GDPR



NEXUS must apply privacy-by-design principles.



The platform must support:



\- Data minimization.

\- Purpose limitation.

\- Controlled access to personal information.

\- Documented retention policies.

\- Data export procedures.

\- Data correction procedures.

\- Data deletion procedures.

\- Secure backups.

\- Security incident management.



Tenant data deletion must consider:



\- Primary databases.

\- Audit records.

\- Backups.

\- Kafka retention.

\- Derived projections.

\- Application logs.



Retention and deletion requirements must account for applicable legal obligations.



Technical security controls alone do not establish GDPR compliance.



Production use requires appropriate legal, organizational, and contractual measures.



\---



\## 20. Security Testing



\### 20.1 Authentication Tests



Automated tests must verify:



\- Valid authentication.

\- Invalid credential rejection.

\- Expired token rejection.

\- Invalid signature rejection.

\- Invalid issuer rejection.

\- Invalid audience rejection.

\- Refresh token rotation.

\- Refresh token reuse detection.

\- Session revocation.

\- Account suspension enforcement.



\### 20.2 Authorization Tests



Automated tests must verify:



\- Role-based permissions.

\- Resource-level permissions.

\- Unauthorized operation rejection.

\- Privilege escalation prevention.

\- Protection of owner memberships.

\- Membership revocation enforcement.

\- Separation of service and user identities.



\### 20.3 Multi-Tenant Tests



Tests must create at least two independent organizations.



The following scenarios must be verified:



\- Reading another tenant's customer.

\- Updating another tenant's project.

\- Deleting another tenant's resource.

\- Assigning another tenant's member.

\- Associating a project with another tenant's customer.

\- Retrieving another tenant's notifications.

\- Accessing another tenant's audit records.

\- Obtaining another tenant's information through search or pagination.

\- Accessing resources after membership removal.



Tests must cover both API authorization and persistence behavior.



\### 20.4 Infrastructure Security Tests



Tests and automated checks should verify:



\- Restricted network exposure.

\- Container configuration.

\- Dependency vulnerabilities.

\- Secret detection.

\- Kafka topic permissions.

\- Database access restrictions.



\### 20.5 Dynamic Security Testing



OWASP ZAP may be integrated into a controlled testing environment.



Security testing must only target authorized environments.



\---



\## 21. Incident Response



The platform must maintain a documented security incident response procedure.



Initial incident response phases:



1\. Identification.

2\. Assessment.

3\. Containment.

4\. Eradication.

5\. Recovery.

6\. Post-incident review.



Potential containment actions include:



\- Revoking affected sessions.

\- Suspending compromised accounts.

\- Rotating exposed credentials.

\- Revoking compromised signing keys.

\- Restricting affected services.

\- Preserving relevant audit evidence.



Security incidents involving personal information must be evaluated against applicable notification obligations.



\---



\## 22. Security Implementation Roadmap



\### Phase 1 — Security Foundation



\- Spring Security configuration.

\- Authorization server configuration.

\- Password hashing.

\- User registration and verification.

\- Access token issuance and validation.

\- Secure browser sessions.

\- Refresh token management.



\### Phase 2 — Organization Security



\- Organization membership validation.

\- Predefined RBAC roles.

\- Permission enforcement.

\- Tenant context validation.

\- Resource-level authorization.

\- Cross-tenant security tests.



\### Phase 3 — Distributed Security



\- Service identities.

\- Service-to-service authentication.

\- Kafka authentication and authorization.

\- Event validation.

\- Distributed audit correlation.



\### Phase 4 — DevSecOps



\- CodeQL.

\- Dependabot.

\- Dependency scanning.

\- Secret detection.

\- Container scanning.

\- Protected CI/CD workflows.



\### Phase 5 — Production Hardening



\- TLS configuration.

\- Production secrets management.

\- Backup protection.

\- Security monitoring.

\- Incident response procedures.

\- Dynamic security testing.

\- MFA for privileged users.



\---



\## 23. Security Acceptance Criteria



NEXUS must not be considered ready for production until:



\- Authentication mechanisms are implemented and tested.

\- Authorization is enforced by backend services.

\- Tenant isolation is verified through automated tests.

\- Session and permission revocation behavior is validated.

\- Sensitive credentials are securely managed.

\- Production communication is encrypted.

\- Dependency and container security checks are operational.

\- Critical security findings have been resolved.

\- Backup and recovery procedures have been validated.

\- Relevant security events are auditable.

\- Privacy and data protection requirements have been evaluated.



\---



\## 24. Open Security Decisions



The following decisions require additional technical validation:



\- Exact supported framework and dependency versions.

\- Authorization server persistence implementation.

\- Refresh token hashing and rotation integration.

\- Immediate account and session revocation mechanism.

\- BFF session storage implementation.

\- Service-specific token audience strategy.

\- User identity propagation between services.

\- Authorization validation performance.

\- Production signing key storage.

\- Production secrets management provider.

\- Rate limiting thresholds.

\- Email verification and invitation delivery provider.

\- Audit retention periods.

\- PostgreSQL Row-Level Security adoption.

\- MFA implementation.

\- Production infrastructure security configuration.



Significant security decisions must be documented through Architecture Decision Records.



\---



\## 25. Security References



The implementation should follow applicable guidance from:



\- OWASP Application Security Verification Standard.

\- OWASP API Security Top 10.

\- OWASP Top 10.

\- OWASP Cheat Sheet Series.

\- OAuth 2.0 Security Best Current Practice — RFC 9700.

\- JSON Web Token Best Current Practices — RFC 8725.

\- OpenID Connect Core.

\- NIST SP 800-63B.

\- Spring Security documentation.

\- Spring Authorization Server documentation.

\- General Data Protection Regulation (EU 2016/679).



The use of these references does not constitute certification or verified compliance.

