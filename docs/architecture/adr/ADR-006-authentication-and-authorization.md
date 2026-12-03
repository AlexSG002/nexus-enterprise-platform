\# ADR-006 — Adoption of Standards-Based Authentication and Organization-Scoped Authorization



\## 1. Status



Accepted — Pending implementation and validation.



\*\*Date:\*\* 2026-12-03



\## 2. Context



NEXUS is a multi-tenant SaaS business management platform that supports multiple independent organizations.



Users may belong to multiple organizations and have different responsibilities and permissions within each organization.



The platform must securely authenticate users, authorize business operations, protect tenant-owned resources, and establish trusted communication between distributed services.



The microservices architecture introduces additional security requirements because authentication and authorization must be enforced across multiple independently deployed components.



A security architecture must be selected that balances security, interoperability, maintainability, user experience, operational complexity, and development effort.



The selected approach must remain compatible with:



\- Microservices architecture.

\- Hexagonal Architecture.

\- Shared-schema multi-tenancy.

\- Database per Service.

\- Synchronous and event-driven communication.



\## 3. Decision Drivers



The following factors influence this architectural decision:



\- Secure user authentication.

\- Organization-scoped authorization.

\- Tenant isolation.

\- Standards-based interoperability.

\- Independent token validation.

\- Session revocation.

\- Prevention of privilege escalation.

\- Least privilege.

\- Secure browser authentication.

\- Service-to-service authentication.

\- Compatibility with Spring Security.

\- Extensibility.

\- Auditability.

\- Implementation complexity.

\- Operational responsibility.



\## 4. Considered Alternatives



\### 4.1 Custom JWT Authentication



The platform would implement its own authentication endpoints, token issuance, validation, and session management mechanisms.



Advantages:



\- Full implementation control.

\- Relatively simple initial authentication flows.

\- Flexible application-specific behavior.

\- Limited additional infrastructure.



Disadvantages:



\- Increased responsibility for protocol security.

\- Potential implementation vulnerabilities.

\- Greater maintenance effort.

\- Limited interoperability.

\- Risk of reproducing existing security protocols incorrectly.



NEXUS will not implement proprietary authentication protocols or custom cryptographic algorithms.



\### 4.2 Traditional Session-Based Authentication



Users would authenticate through centrally managed server-side sessions.



Advantages:



\- Straightforward browser authentication.

\- Centralized session management.

\- Direct session invalidation.

\- No need to expose access tokens to the browser.



Disadvantages:



\- Shared session infrastructure may be required.

\- Additional coordination across independently deployed services.

\- Reduced suitability for direct machine-to-machine authorization without complementary mechanisms.



Server-side sessions remain appropriate for browser interaction and will be used within the BFF architecture.



\### 4.3 Dedicated Identity Provider



A dedicated identity provider, such as Keycloak or a managed identity service, would own authentication and identity-related capabilities.



Advantages:



\- Established authentication features.

\- Reduced custom protocol implementation.

\- Support for identity federation.

\- Potential built-in MFA and session management.

\- Reduced responsibility for maintaining authentication mechanisms.



Disadvantages:



\- Additional infrastructure or external service dependency.

\- Integration and customization requirements.

\- Potential licensing or operational costs.

\- Reduced direct control over some implementation details.



This approach remains a valid alternative for future production requirements.



\### 4.4 Spring-Based OAuth 2.0 and OpenID Connect



Identity Service would implement a standards-based authorization server using Spring Security authorization server capabilities.



Advantages:



\- Integration with the Spring ecosystem.

\- Standards-based authentication and authorization.

\- Explicit control over identity-related business requirements.

\- Support for OAuth clients and resource servers.

\- Support for asymmetric token signing.

\- Customizable token and authorization persistence.

\- Practical experience with enterprise security architecture.



Disadvantages:



\- Additional implementation effort.

\- Responsibility for secure account lifecycle management.

\- Complex refresh token and session management requirements.

\- Responsibility for signing key protection and rotation.

\- Additional security testing and maintenance obligations.



\## 5. Decision



NEXUS will adopt standards-based authentication and authorization using:



\- Spring Security.

\- Spring Security Authorization Server capabilities.

\- OAuth 2.0.

\- OpenID Connect.

\- Authorization Code Flow with PKCE.

\- Signed JWT access tokens.

\- Opaque refresh tokens with rotation.

\- Asymmetric token signing.

\- Organization-scoped RBAC.

\- Resource-level authorization.

\- OAuth 2.0 Client Credentials for machine identities.

\- Server-side browser sessions through a Backend for Frontend.



The authorization server implementation must rely on supported Spring components rather than custom protocol implementations.



Exact dependency versions will be selected in TECHNOLOGY\_STACK.md.



\## 6. Security Component Responsibilities



\### 6.1 Identity Service



Identity Service will own:



\- Global user accounts.

\- Authentication credentials.

\- Email verification.

\- Password recovery.

\- Account status.

\- OAuth client registration.

\- Authorization server functionality.

\- Token issuance.

\- Refresh token lifecycle.

\- Authentication sessions.

\- Signing key management.

\- Authentication-related audit events.



Identity Service must not own organization-specific role assignments or business resource permissions.



\### 6.2 Organization Service



Organization Service will own:



\- Organizations.

\- Organization memberships.

\- Membership status.

\- Organization status.

\- Organizational role assignments.

\- Predefined role-to-permission mappings.

\- Organization-level authorization decisions.



Organization Service will be the authoritative source of organizational authorization information.



\### 6.3 API Gateway and BFF



The API Gateway will act as the browser-facing OAuth client and Backend for Frontend.



Responsibilities:



\- Initiate authentication flows.

\- Manage browser sessions.

\- Store OAuth tokens server-side.

\- Coordinate token refresh.

\- Relay appropriate access tokens.

\- Apply CSRF protection.

\- Coordinate logout.



Detailed BFF architecture will be established in ADR-007.



\### 6.4 Business Microservices



Each protected business service must act as an OAuth Resource Server where applicable.



Responsibilities:



\- Validate access tokens.

\- Validate token audience and scope.

\- Resolve authenticated principals.

\- Validate organization membership.

\- Enforce required permissions.

\- Enforce resource-level authorization.

\- Preserve tenant isolation.

\- Audit relevant security operations.



The API Gateway must not be the only security enforcement point.



\## 7. User Authentication Architecture



\### 7.1 Authentication Flow



The primary user authentication mechanism will be OpenID Connect using Authorization Code Flow with PKCE.



The BFF will act as a confidential OAuth client.



The user agent will be redirected to Identity Service for authentication.



Identity Service will authenticate the user and issue a short-lived authorization code.



The BFF will exchange the authorization code for the corresponding tokens through a protected server-to-server connection.



The browser will receive a server-side session cookie rather than direct access to OAuth tokens.



\### 7.2 Authorization Code Protection



The authentication flow must support:



\- Cryptographically secure transaction-specific state.

\- PKCE using the S256 challenge method.

\- Exact validation of registered redirect URIs.

\- Client authentication.

\- Single-use authorization codes.

\- Short authorization code expiration.

\- OpenID Connect nonce generation and validation.



Authorization codes must not be reusable.



Production redirect URIs must use HTTPS and must not permit arbitrary redirection destinations.



\### 7.3 Prohibited Authentication Flows



The platform must not use:



\- OAuth Implicit Grant.

\- Resource Owner Password Credentials Grant.

\- Unrestricted client-provided redirect URIs.

\- Custom browser-to-service credential exchange mechanisms.

\- Long-lived browser-accessible authentication tokens.



\## 8. OpenID Connect



OpenID Connect will provide the identity layer used by the browser-facing OAuth client.



The BFF must validate the ID token according to the applicable OpenID Connect requirements.



ID tokens represent authentication information intended for the relying client.



ID tokens must not be accepted as access tokens by protected business APIs.



Access tokens represent authorization to access protected resources.



The purpose and intended recipients of each token type must remain distinct.



\## 9. Account Lifecycle



User accounts will support the following initial states:



\- PENDING\_VERIFICATION.

\- ACTIVE.

\- SUSPENDED.

\- DEACTIVATED.



Account rules:



\- Email addresses must be unique.

\- Account activation requires successful verification.

\- Suspended accounts must not initiate new authenticated sessions.

\- Deactivated accounts must not access protected operations.

\- Account status transitions must be authorized and audited.

\- Authentication sessions must be revoked when required by account lifecycle changes.



Account status and organization membership status must remain separate concepts.



Suspending a membership in one organization must not automatically suspend the user's global NEXUS account.



\## 10. Credential Security



\### 10.1 Password Hashing



User passwords will be protected using Argon2id.



Initial minimum parameters:



\- Memory: 19 MiB.

\- Iterations: 2.

\- Parallelism: 1.



Parameters must be benchmarked and adjusted to the deployment environment.



Each password must use an independently generated cryptographic salt.



Password verification must use established security libraries.



The domain and application layers must not directly depend on a specific password hashing implementation.



\### 10.2 Password Policy



Initial password policy:



\- Minimum length of 15 characters for password-only authentication.

\- Support for passwords of at least 64 characters.

\- Rejection of commonly used and compromised passwords.

\- Support for password managers.

\- No mandatory arbitrary character composition rules.

\- No routine password expiration without a security reason.



Password length and hashing resource consumption must be appropriately bounded to prevent resource exhaustion.



Passwords must never be silently truncated.



\### 10.3 Authentication Abuse Prevention



Authentication endpoints must support:



\- Rate limiting.

\- Brute-force protection.

\- Credential stuffing mitigation.

\- Generic authentication errors.

\- Security event auditing.

\- Appropriate temporary restrictions.



The implementation must avoid unnecessarily enabling account enumeration or account lockout denial-of-service attacks.



\### 10.4 Email Verification and Recovery



Email verification and password recovery tokens must be:



\- Cryptographically random.

\- Single-use.

\- Time-limited.

\- Associated with the intended user and purpose.

\- Protected during storage.

\- Excluded from logs and general-purpose business events.



Password recovery must revoke existing authentication sessions according to the session security policy.



\## 11. Access Token Architecture



\### 11.1 Token Format



Access tokens will use signed JSON Web Tokens.



The initial signing algorithm will be RS256.



Identity Service will hold the private signing key.



Resource servers will validate signatures using trusted public keys.



Token validation must explicitly restrict accepted signing algorithms.



\### 11.2 Token Claims



Illustrative user access token payload:



```json

{

&#x20; "iss": "https://identity.nexus.example",

&#x20; "sub": "user-uuid",

&#x20; "aud": \["nexus-api"],

&#x20; "iat": 1796295600,

&#x20; "exp": 1796295900,

&#x20; "jti": "token-uuid",

&#x20; "client\_id": "nexus-bff",

&#x20; "scope": "nexus.api",

&#x20; "principal\_type": "user",

&#x20; "sid": "session-uuid"

}

```



The example is illustrative and does not establish a finalized token profile.



The meaning of application-specific claims must be documented.



Claims must not contain credentials, unnecessary personal information, or sensitive business data.



Organizational roles and permissions must not be treated as authoritative solely because they appear in an access token.



\### 11.3 Token Lifetime



Initial access token lifetime:



\- User access tokens: 5 minutes.

\- Service access tokens: short-lived, with exact lifetime defined by the service security policy.



Short-lived access tokens reduce the exposure period of compromised credentials.



They do not independently provide immediate token revocation.



\### 11.4 Token Validation



Resource servers must validate:



\- Cryptographic signature.

\- Allowed signing algorithm.

\- Trusted issuer.

\- Intended audience.

\- Expiration.

\- Not-before claim when present.

\- Required scopes.

\- Expected token type.

\- Authenticated principal type.

\- Application-specific security claims where required.



ID tokens and incompatible token types must be rejected.



The initial architecture may use a shared audience for a limited set of NEXUS business APIs.



Service-specific audiences should be preferred where practical.



Audience design must be validated together with token relay and service-to-service communication.



\### 11.5 Token Confidentiality



Signed JWTs are not necessarily encrypted.



Access tokens must therefore avoid containing information that should not be disclosed to their holders.



Access tokens must be protected against disclosure through:



\- TLS.

\- Secure server-side storage.

\- Restricted logging.

\- Controlled token relay.

\- Short expiration periods.



\## 12. Signing Key Management



Identity Service will use asymmetric cryptographic signing keys.



Signing keys must:



\- Be generated using established cryptographic libraries.

\- Meet applicable cryptographic security requirements.

\- Have unique key identifiers.

\- Be stored outside source control.

\- Support planned rotation.

\- Support emergency revocation.

\- Remain inaccessible to unauthorized services.



Public verification keys will be distributed through a trusted JWKS endpoint.



Resource servers may cache public keys according to an explicitly defined policy.



During normal key rotation, previously issued unexpired tokens should remain verifiable unless a security incident requires immediate invalidation.



Production signing keys must persist securely across service restarts.



Regenerating signing keys on every production application startup is prohibited.



\## 13. Refresh Token Architecture



\### 13.1 Refresh Token Format



Refresh tokens will use opaque, cryptographically random values.



Refresh tokens must only be accepted by the authorization server.



They must be bound to the corresponding authorized client and session.



The authorization server should retain secure token digests and required authorization metadata rather than unnecessary plaintext token values.



The BFF must retain the usable refresh token securely when needed to renew the user's session.



\### 13.2 Refresh Token Rotation



A successful refresh operation must:



1\. Validate the existing refresh token.

2\. Validate the client and session.

3\. Validate relevant account status.

4\. Invalidate the previous refresh token.

5\. Issue a new access token.

6\. Issue a new refresh token.

7\. Preserve the relevant token family relationship.



Refresh token rotation must be transactionally consistent.



Concurrent refresh operations must be coordinated.



\### 13.3 Refresh Token Reuse Detection



Previously consumed refresh tokens must remain identifiable for the required detection period.



Confirmed reuse must trigger:



\- Revocation of the affected refresh token family.

\- Session invalidation according to policy.

\- A security audit event.

\- A requirement for fresh authentication.



Framework support for refresh token rotation must not be assumed to provide complete token family reuse detection automatically.



The authorization persistence model and required extensions must be validated before implementation.



\### 13.4 Session Lifetime



Initial session policy:



\- Access token lifetime: 5 minutes.

\- Refresh session inactivity timeout: 24 hours.

\- Absolute session lifetime: 7 days.



Refresh operations must not extend sessions beyond their absolute expiration.



Authorization server sessions, BFF sessions, and refresh grants must have explicitly coordinated lifecycles.



\## 14. Authorization Persistence



Authorization-related information must be persisted reliably.



Production deployments must not rely exclusively on in-memory authorization storage.



Persistence requirements include:



\- Registered OAuth clients.

\- Authorization grants.

\- Authorization code state.

\- Refresh token lifecycle.

\- Revocation information.

\- Session identifiers.

\- Token family information where required.



Spring's OAuth2AuthorizationService or an equivalent supported extension point will be evaluated for persistent authorization storage.



The selected persistence implementation must satisfy the required token confidentiality, rotation, revocation, and reuse detection policies.



Default framework persistence behavior must be reviewed before assuming that tokens are hashed or encrypted.



OAuth protocol persistence must remain within the Identity Service infrastructure boundary.



\## 15. Session Revocation



Authentication sessions must be revocable following:



\- User logout.

\- Account suspension.

\- Account deactivation.

\- Password recovery.

\- Confirmed refresh token reuse.

\- Security incidents.



Revoking a refresh token prevents future renewal but does not automatically invalidate previously issued JWT access tokens.



The platform must therefore define how existing access tokens are rejected when immediate revocation is required.



The initial implementation should use authoritative account and session validation for protected user operations.



The Identity Service may expose a restricted internal validation capability.



The final implementation must define:



\- Session revocation semantics.

\- Account status validation.

\- Access token acceptance after logout.

\- Revocation propagation.

\- Availability trade-offs.

\- Cache consistency.

\- Concurrent in-flight request behavior.



If required security information cannot be verified, protected operations must fail closed.



\## 16. Organization-Scoped RBAC



\### 16.1 Authorization Model



NEXUS will use Role-Based Access Control within each organization.



The initial role definitions are:



\- ORGANIZATION\_OWNER.

\- ORGANIZATION\_ADMIN.

\- PROJECT\_MANAGER.

\- TEAM\_MEMBER.

\- VIEWER.



Each organization membership will initially have one predefined role.



A user may belong to multiple organizations and hold different roles in each organization.



Role definitions and permission mappings will be version-controlled.



Custom roles are outside the initial release.



\### 16.2 Permissions



Permissions represent explicit capabilities.



Examples:



\- ORGANIZATION\_READ.

\- MEMBER\_INVITE.

\- ROLE\_ASSIGN.

\- CUSTOMER\_CREATE.

\- CUSTOMER\_READ.

\- PROJECT\_CREATE.

\- PROJECT\_UPDATE.

\- TASK\_ASSIGN.

\- TASK\_COMPLETE.

\- AUDIT\_READ.



Business operations should depend on required permissions rather than repeatedly hardcoding role names.



Role-specific restrictions may still be necessary for protected operations such as ownership transfer.



The detailed permission matrix is defined in SECURITY.md.



\### 16.3 Authorization Source of Truth



Organization Service will be the authoritative source for:



\- Organization status.

\- Membership status.

\- Role assignments.

\- Role-to-permission mappings.



The initial implementation will use synchronous validation for required organizational authorization information.



Kafka events and local projections must not be used as the sole authoritative mechanism for immediate permission revocation.



\### 16.4 Least Privilege



Users must only receive permissions required by their responsibilities.



The system must apply a deny-by-default authorization policy.



Unknown permissions, invalid roles, and unavailable authorization decisions must not result in access being granted.



\## 17. Resource-Level Authorization



RBAC must be complemented with authorization rules that evaluate individual business resources.



Examples:



\- A project manager may manage only eligible projects within their assigned scope.

\- A team member may update only tasks they are authorized to modify.

\- A viewer may read only explicitly authorized information.

\- A notification may only be accessed by its intended recipient with valid tenant access.



Business services must enforce resource-specific authorization using their own authoritative domain information.



Organization Service must not become responsible for the internal business rules of every microservice.



The system must protect against Broken Object Level Authorization.



\## 18. Multi-Tenant Authorization



Every protected organization-scoped operation must validate:



1\. Authenticated principal.

2\. Token validity.

3\. Applicable account and session status.

4\. Requested organization context.

5\. Organization status.

6\. Active membership.

7\. Required permission.

8\. Resource ownership.

9\. Resource-specific authorization.

10\. Applicable business invariants.



The organization identifier supplied by a client is not proof of authorization.



Persistence operations must enforce the validated tenant context.



Authorization must be enforced independently of frontend visibility.



Tenant isolation requirements are defined in ADR-003 and SECURITY.md.



\## 19. Privilege Escalation Prevention



Users must not be allowed to:



\- Grant themselves unauthorized privileges.

\- Assign roles beyond their authority.

\- Modify protected owner memberships.

\- Remove or demote the last active organization owner.

\- Bypass restrictions through invitations.

\- Access administrative capabilities through modified requests.

\- Modify internal authorization fields through mass assignment.



Organization administrators may manage eligible lower-privileged memberships according to the permission matrix.



Ownership transfer must be a dedicated, authorized, and audited business operation.



Platform-level administration must remain separate from organization-level authorization.



Platform administrator status must not automatically grant unrestricted access to tenant business data.



\## 20. Service-to-Service Authentication



\### 20.1 Service Identities



Each communicating microservice must have an independently registered machine identity.



Service identities must have restricted scopes and audiences.



A shared unrestricted service credential must not be used across the platform.



\### 20.2 Client Credentials Flow



OAuth 2.0 Client Credentials will be used for machine-to-machine operations that do not require direct user delegation.



The authorization server must authenticate the requesting service.



Service access tokens must identify the corresponding machine principal.



Service tokens must not be interpreted as authenticated user identities.



\### 20.3 User Context Propagation



Operations performed on behalf of a user must preserve a trustworthy representation of the authenticated user context.



The initial architecture may relay a user access token when its audience and scopes authorize the receiving service.



A service must not relay tokens to unintended recipients.



When both machine identity and user delegation must be represented, an explicitly documented delegation mechanism is required.



OAuth token exchange may be evaluated when justified.



A service token combined with an arbitrary user identifier is not sufficient proof of user delegation.



\### 20.4 Internal Authorization



Internal endpoints must validate:



\- Authenticated caller identity.

\- Token audience.

\- Required scopes.

\- Permitted principal type.

\- Relevant user delegation.

\- Organization context where applicable.



Internal network access must not imply authorization.



\## 21. OAuth Scopes and Business Permissions



OAuth scopes and business permissions represent different authorization concerns.



OAuth scopes restrict the capabilities granted to an OAuth client or access token.



Business permissions define what a user may perform within a particular organization.



Illustrative service scopes:



\- identity.session.validate.

\- organization.authorization.validate.

\- crm.customer.reference.read.

\- organization.member.reference.read.



Scope names and service contracts must be finalized during API design.



A valid OAuth scope must not automatically grant access to all organization-owned resources.



User authorization decisions must additionally evaluate memberships and business permissions.



\## 22. Browser Authentication



The browser-facing application will use server-side BFF sessions.



Angular must not directly store access or refresh tokens in localStorage or sessionStorage.



The BFF must use secure session cookies and appropriate CSRF protection.



Production browser authentication should use a same-origin deployment.



Session cookies must use:



\- HttpOnly.

\- Secure.

\- Appropriate SameSite configuration.

\- Restricted host and path scope.



Browser session security, token relay, logout coordination, session storage, and CSRF implementation will be specified in ADR-007.



\## 23. Hexagonal Architecture Integration



Security-related infrastructure must respect the dependency boundaries established in ADR-002.



The domain layer must not depend on:



\- Spring Security.

\- SecurityContextHolder.

\- JwtDecoder.

\- OAuth protocol classes.

\- HTTP request objects.

\- Password hashing implementations.



Application-level security ports may include:



\- PasswordHasherPort.

\- AccountStatusPort.

\- SessionValidationPort.

\- OrganizationAuthorizationPort.

\- VerificationTokenPort.



Infrastructure adapters will implement the corresponding technical integrations.



Controllers and security filters must translate authenticated framework principals into trusted application-level security contexts.



Application use cases must not accept client-supplied actor identifiers as proof of identity.



Protocol-specific authentication processing should remain within infrastructure components.



Business authorization rules must remain explicit within the relevant application and domain boundaries.



\## 24. Error Handling



Security failures must produce consistent responses.



Initial response policy:



\- 401: Missing, invalid, expired, or revoked authentication.

\- 403: Authenticated principal lacks the required authorization.

\- 404: Resource is not available within the authorized tenant context.

\- 429: Request rate limit exceeded.

\- 503: Required security validation dependency is unavailable.



Authentication and authorization errors must not expose sensitive details.



The system must avoid revealing:



\- Password verification details.

\- Token values.

\- Private signing keys.

\- Internal authorization implementation details.

\- Unauthorized resource existence.

\- Other tenants' information.



OAuth protocol endpoints must follow their applicable standardized error response requirements.



\## 25. Security Auditing



The platform must audit relevant events, including:



\- Successful and failed authentication.

\- Account activation.

\- Account suspension.

\- Password recovery.

\- Password changes.

\- Session revocation.

\- Refresh token reuse.

\- Role changes.

\- Membership changes.

\- Privileged operations.

\- Relevant authorization denials.

\- Suspected cross-tenant access.



Audit records must include appropriate actor, resource, organization, outcome, timestamp, and correlation information.



Raw passwords, tokens, session credentials, and unnecessary personal data must not be recorded.



\## 26. Multi-Factor Authentication



Multi-factor authentication is planned for a subsequent implementation phase.



Preferred mechanisms:



\- WebAuthn and passkeys.

\- TOTP-based authentication.



MFA implementation must address:



\- Enrollment.

\- Recovery.

\- Credential revocation.

\- Authentication assurance.

\- Privileged account protection.

\- Secure account recovery.



MFA should be evaluated as a production requirement for privileged accounts.



The initial architecture must not prevent future MFA integration.



\## 27. Testing Strategy



\### 27.1 Authentication Tests



Tests must verify:



\- Valid and invalid credentials.

\- Email verification.

\- Account lifecycle restrictions.

\- Password hashing behavior.

\- Authorization code expiration.

\- Authorization code reuse rejection.

\- PKCE verification.

\- Invalid redirect URI rejection.

\- OIDC token validation.



\### 27.2 Token Validation Tests



Tests must verify rejection of:



\- Expired access tokens.

\- Invalid signatures.

\- Unsupported signing algorithms.

\- Invalid issuers.

\- Invalid audiences.

\- ID tokens presented to protected APIs.

\- Insufficient scopes.

\- Incompatible principal types.



\### 27.3 Session Tests



Tests must verify:



\- Successful token refresh.

\- Refresh token rotation.

\- Old refresh token rejection.

\- Refresh token reuse detection.

\- Concurrent refresh behavior.

\- Session expiration.

\- Session revocation.

\- Account suspension enforcement.

\- Password recovery session invalidation.



\### 27.4 Authorization Tests



Tests must verify:



\- Role-to-permission mappings.

\- Organization-scoped authorization.

\- Resource-level authorization.

\- Privilege escalation prevention.

\- Protection of the last active organization owner.

\- Membership revocation.

\- Cross-tenant access rejection.

\- Fail-closed behavior.



\### 27.5 Service Authentication Tests



Tests must verify:



\- Valid machine identities.

\- Invalid service credentials.

\- Audience restrictions.

\- Scope restrictions.

\- Rejection of service tokens on user-only operations.

\- Rejection of user tokens on restricted machine-only operations.

\- Secure user identity propagation.



\### 27.6 Framework Integration Tests



Integration tests must validate the selected Spring Security implementation rather than only testing mocked authorization decisions.



PostgreSQL and other required infrastructure should be tested using Testcontainers where appropriate.



\## 28. Rationale



NEXUS requires a security architecture capable of supporting multiple independent organizations, distributed business services, and different user responsibilities.



Standards-based authentication has been selected to reduce the risks associated with proprietary authentication protocols and improve interoperability.



Asymmetric JWT signing allows resource servers to validate tokens without sharing private signing material.



Organization-scoped RBAC allows users to maintain different responsibilities across organizations.



Resource-level authorization complements RBAC by enforcing access to individual business resources.



The BFF reduces direct browser exposure to OAuth tokens while retaining server-side session management.



The selected architecture accepts additional implementation and operational responsibilities in exchange for explicit security boundaries and practical experience with enterprise authentication and authorization.



A dedicated identity provider remains a valid alternative if the security maintenance burden becomes disproportionate.



\## 29. Positive Consequences



\- Standards-based authentication.

\- Clear separation between global identity and organizational authorization.

\- Independent access token validation.

\- Organization-specific role assignments.

\- Explicit resource authorization.

\- Reduced direct browser token exposure.

\- Restricted machine identities.

\- Support for future identity federation.

\- Improved security auditability.

\- Compatibility with multi-tenant microservices.



\## 30. Negative Consequences



\- Increased security implementation complexity.

\- Additional responsibility for identity infrastructure.

\- Signing key management requirements.

\- Complex token and session lifecycle management.

\- Additional synchronous authorization dependencies.

\- Increased security testing requirements.

\- Potential availability impact from fail-closed authorization.

\- Potential custom authorization persistence requirements.

\- Operational responsibility for security updates.



\## 31. Risk Mitigation



The following measures will reduce identified risks:



\- Use established OAuth and OpenID Connect implementations.

\- Avoid custom cryptographic protocols.

\- Use supported Spring Security dependencies.

\- Protect signing keys and client credentials.

\- Use short-lived access tokens.

\- Implement secure refresh token rotation.

\- Validate authorization against authoritative sources.

\- Enforce tenant and resource boundaries.

\- Separate machine and user identities.

\- Introduce security integration tests early.

\- Audit sensitive operations.

\- Establish explicit session revocation policies.

\- Prefer simpler security mechanisms when equivalent guarantees can be achieved.

\- Reconsider dedicated identity providers if custom security requirements exceed project capabilities.



\## 32. Validation Criteria



This architectural decision will be validated when:



\- Users authenticate through a standards-based OIDC flow.

\- Authorization Code Flow uses PKCE correctly.

\- Resource servers independently validate access tokens.

\- ID tokens cannot be used as API access tokens.

\- Credentials are securely hashed.

\- Refresh tokens follow the defined lifecycle.

\- Session revocation behavior is verified.

\- Organizational permissions are enforced.

\- Resource-level authorization is enforced.

\- Cross-tenant access is prevented.

\- Service identities have restricted permissions.

\- User identity propagation cannot be forged.

\- Signing key rotation is tested.

\- Required security failures result in denied access.

\- Automated security tests execute successfully in CI.



The decision does not establish production readiness until the relevant security controls have been implemented and verified.



\## 33. Open Implementation Decisions



The following implementation details require further validation:



\- Exact Spring Boot and Spring Security versions.

\- Authorization server persistence strategy.

\- Hashed refresh token compatibility with framework internals.

\- Token family persistence.

\- Concurrent refresh coordination.

\- Immediate access token revocation.

\- Authoritative account and session validation.

\- Internal authorization API contracts.

\- Service-specific audience strategy.

\- User delegation and token exchange requirements.

\- Signing key storage.

\- Signing key rotation intervals.

\- Authentication rate limits.

\- Email delivery provider.

\- Privileged account MFA requirements.



Security-critical implementation decisions must be resolved before the corresponding functionality is considered complete.



\## 34. Related Documents



\- SYSTEM\_ARCHITECTURE.md

\- DOMAIN\_MODEL.md

\- SECURITY.md

\- NON\_FUNCTIONAL\_REQUIREMENTS.md

\- ADR-001 — Microservices Architecture

\- ADR-002 — Hexagonal Architecture

\- ADR-003 — Shared Multi-Tenancy Architecture

\- ADR-004 — Database per Service

\- ADR-005 — Event-Driven Communication

\- ADR-007 — Backend for Frontend



\## 35. Review Conditions



This decision must be reconsidered if:



\- Security requirements cannot be implemented reliably.

\- Framework limitations prevent secure session management.

\- Identity infrastructure becomes excessively complex to maintain.

\- Authorization latency exceeds acceptable limits.

\- Synchronous security dependencies produce unacceptable availability problems.

\- New contractual or regulatory requirements demand different identity controls.

\- A dedicated identity provider offers a more appropriate security and operational model.



\## 36. Technical References



\- OAuth 2.0 Authorization Framework — RFC 6749.

\- OAuth 2.0 Security Best Current Practice — RFC 9700.

\- Proof Key for Code Exchange — RFC 7636.

\- JSON Web Token — RFC 7519.

\- JSON Web Token Best Current Practices — RFC 8725.

\- JSON Web Token Profile for OAuth 2.0 Access Tokens — RFC 9068.

\- JSON Web Key — RFC 7517.

\- OAuth 2.0 Token Revocation — RFC 7009.

\- OAuth 2.0 Token Introspection — RFC 7662.

\- OAuth 2.0 Token Exchange — RFC 8693.

\- OpenID Connect Core 1.0.

\- Spring Security Documentation.

\- OWASP Application Security Verification Standard.

\- OWASP Password Storage Cheat Sheet.

\- OWASP Authentication Cheat Sheet.

\- OWASP API Security Top 10.

\- NIST SP 800-63B.

