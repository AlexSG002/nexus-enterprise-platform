\# ADR-007 — Adoption of API Gateway and Backend for Frontend



\## 1. Status



Accepted — Pending implementation and validation.



\*\*Date:\*\* 2026-12-03



\## 2. Context



NEXUS follows a microservices architecture consisting of independently deployed business services and an Angular frontend.



The frontend must interact with multiple business capabilities while maintaining secure authentication, consistent communication contracts, tenant isolation, and a manageable client-side architecture.



Direct browser communication with individual microservices would increase public network exposure, introduce infrastructure awareness into the frontend, and complicate authentication and token management.



A browser-facing architecture must be selected to provide a controlled entry point, secure session management, request routing, and appropriate cross-cutting security mechanisms.



The selected approach must remain compatible with the authentication and authorization architecture established in ADR-006.



\## 3. Decision Drivers



The following factors influence this architectural decision:



\- Reduced public infrastructure exposure.

\- Secure browser authentication.

\- Protection of OAuth tokens.

\- Centralized request routing.

\- Frontend independence from service topology.

\- Consistent API communication.

\- Defense in depth.

\- CSRF and XSS mitigation.

\- Session lifecycle management.

\- Distributed observability.

\- Independent service authorization.

\- Scalability.

\- Availability.

\- Operational complexity.

\- Development effort.



\## 4. Considered Alternatives



\### 4.1 Direct Frontend-to-Microservice Communication



Angular would communicate directly with individual business microservices.



Advantages:



\- No additional gateway infrastructure.

\- Direct request execution.

\- Reduced intermediary processing.



Disadvantages:



\- Increased public attack surface.

\- Frontend coupling to service topology.

\- More complex CORS configuration.

\- Distributed browser-facing security configuration.

\- Increased token management responsibilities in the frontend.

\- More difficult centralized traffic management.



\### 4.2 Conventional API Gateway



A centralized API Gateway would route browser requests to backend services while the frontend manages its OAuth tokens.



Advantages:



\- Centralized routing.

\- Reduced public service exposure.

\- Consistent request filtering.

\- Simplified frontend API addressing.



Disadvantages:



\- OAuth tokens may remain accessible to browser JavaScript.

\- The frontend retains token lifecycle responsibilities.

\- Browser token storage requires additional security considerations.

\- The gateway does not independently solve secure session management.



\### 4.3 Separate API Gateway and BFF



A dedicated Backend for Frontend would manage Angular-specific interactions, while a separate API Gateway would provide general routing and traffic management.



Advantages:



\- Clear component responsibilities.

\- Independent deployment and scaling.

\- Support for multiple frontend-specific backends.

\- Greater architectural flexibility.



Disadvantages:



\- Additional deployable components.

\- Additional network communication.

\- Increased infrastructure complexity.

\- Increased operational and development effort.



\### 4.4 Combined API Gateway and BFF



A single browser-facing component would provide API routing and frontend-specific authentication and session management.



Advantages:



\- Centralized browser-facing communication.

\- Reduced exposure of OAuth tokens.

\- Simplified frontend authentication.

\- Fewer initial infrastructure components.

\- Integration with Spring Security and Spring Cloud Gateway.



Disadvantages:



\- Increased gateway responsibilities.

\- Additional session management requirements.

\- Potential availability bottleneck.

\- More complex security configuration.

\- Potential risk of accumulating unrelated business logic.



\## 5. Decision



NEXUS will adopt a combined API Gateway and Backend for Frontend architecture.



Spring Cloud Gateway will provide the initial implementation.



The proposed implementation will use Spring Cloud Gateway Server WebFlux together with Spring Security's reactive OAuth 2.0 Client capabilities.



The gateway will act as:



\- A reverse proxy.

\- A centralized API entry point.

\- A confidential OAuth client.

\- A browser-facing Backend for Frontend.

\- A session management component.

\- A cross-cutting request filtering component.



The gateway must not become the authoritative owner of business data or business authorization rules.



Exact framework versions will be established in TECHNOLOGY\_STACK.md.



\## 6. Component Responsibilities



\### 6.1 API Gateway Responsibilities



The gateway will provide:



\- Request routing.

\- Request and response filtering.

\- Controlled public API exposure.

\- Request size limits.

\- Rate limiting.

\- Correlation identifier propagation.

\- Controlled forwarded-header handling.

\- Timeout configuration.

\- Consistent gateway-level error handling.

\- Traffic and dependency monitoring.



\### 6.2 BFF Responsibilities



The BFF will provide:



\- Initiation of user authentication.

\- OAuth authorization code exchange.

\- OpenID Connect identity validation.

\- Browser session management.

\- Server-side OAuth token storage.

\- Access token renewal.

\- Token relay.

\- CSRF protection.

\- Logout coordination.

\- Frontend session information.

\- Limited frontend-specific response composition where justified.



\### 6.3 Excluded Responsibilities



The gateway must not own:



\- User credentials.

\- Organization membership records.

\- Role-to-permission mappings.

\- Customer business rules.

\- Project or task lifecycle rules.

\- Authoritative business persistence.

\- Business event processing.

\- Distributed business transactions.



These responsibilities remain within the corresponding business microservices.



\## 7. Deployment Architecture



The preferred production topology will expose Angular and the BFF under the same origin.



Illustrative public endpoints:



&#x20;   https://app.nexus.example/

&#x20;   https://app.nexus.example/api/v1/

&#x20;   https://app.nexus.example/bff/



Identity Service will expose the required browser-facing OAuth and OpenID Connect endpoints through a controlled public ingress.



Illustrative issuer:



&#x20;   https://identity.nexus.example



These domains are placeholders and do not represent registered production infrastructure.



Business microservices must remain accessible only through authorized internal communication paths.



The gateway is the primary entry point for frontend business API requests.



It is not the exclusive entry point for all platform communication.



Internal REST communication and Kafka traffic must not be unnecessarily routed through the browser-facing gateway.



\## 8. Routing Architecture



\### 8.1 Explicit Route Definitions



Routes must be explicitly configured and version-controlled.



Illustrative route ownership:



| Path | Destination |

|---|---|

| /api/v1/users/me | Identity Service |

| /api/v1/organizations | Organization Service |

| /api/v1/organizations/{orgId}/members/\*\* | Organization Service |

| /api/v1/organizations/{orgId}/teams/\*\* | Organization Service |

| /api/v1/organizations/{orgId}/customers/\*\* | CRM Service |

| /api/v1/organizations/{orgId}/projects/\*\* | Project Service |

| /api/v1/organizations/{orgId}/tasks/\*\* | Project Service |

| /api/v1/organizations/{orgId}/notifications/\*\* | Notification Service |

| /bff/session | Local BFF |

| /bff/csrf | Local BFF |

| /bff/logout | Local BFF |



The route table is conceptual and must be completed during API contract design.



\### 8.2 Route Restrictions



The gateway must:



\- Expose only approved public routes.

\- Prevent unintended access to internal service endpoints.

\- Reject ambiguous or unsupported routes.

\- Preserve the required organization context.

\- Validate route ordering when patterns overlap.

\- Restrict unsupported HTTP methods where appropriate.



Broad organization route patterns must not accidentally intercept routes owned by CRM, Project, or Notification Service.



Routing must not depend on arbitrary destinations supplied by clients.



Automatic exposure of every discovered service is prohibited.



\### 8.3 Service Discovery



The initial development environment will use explicit service addresses and Docker Compose DNS.



A dedicated service discovery platform is not required initially.



Service discovery may be introduced if deployment requirements justify it.



\## 9. Reactive Gateway Architecture



Spring Cloud Gateway Server WebFlux is proposed for the gateway implementation.



The gateway primarily performs network-oriented operations and request forwarding.



A reactive implementation can support efficient handling of concurrent I/O operations.



The gateway must avoid blocking operations on reactive event-loop threads.



Blocking persistence clients, synchronous HTTP clients, and blocking external SDKs must not be introduced into reactive execution paths without appropriate isolation.



Reactive programming is not required for all business microservices.



Business services may continue using Spring MVC, Spring Data JPA, and Hibernate.



Reactive and traditional servlet-based applications may coexist within the NEXUS architecture.



\## 10. OAuth Client Architecture



The BFF will be registered as a confidential OAuth client.



Illustrative client identifier:



&#x20;   nexus-bff



The client must use:



\- Authorization Code Flow.

\- PKCE with S256.

\- OpenID Connect.

\- Registered redirect URIs.

\- Secure client authentication.

\- Restricted OAuth scopes.



The OAuth client secret or private client credential must remain within trusted server-side infrastructure.



Angular must never receive confidential OAuth client credentials.



PKCE behavior must be explicitly verified for the selected confidential client configuration.



\## 11. Browser Authentication Flow



The primary authentication flow will operate as follows:



1\. The user accesses Angular.

2\. Angular determines whether a valid BFF session exists.

3\. The browser initiates authentication through the BFF.

4\. The BFF generates the required OAuth transaction state, nonce, and PKCE values.

5\. The browser is redirected to Identity Service.

6\. Identity Service authenticates the user.

7\. Identity Service redirects the browser to the registered BFF callback.

8\. The BFF validates the authorization response.

9\. The BFF exchanges the authorization code for tokens.

10\. The BFF validates the ID token.

11\. The BFF establishes or rotates the authenticated browser session.

12\. The browser receives a secure session cookie.

13\. Angular retrieves approved session information from the BFF.



Access tokens and refresh tokens must not be returned to Angular through ordinary frontend session endpoints.



The authorization server must remain responsible for validating user credentials.



The BFF must not implement an alternative password grant.



\## 12. Browser Session Management



\### 12.1 Session Model



Browser sessions will be maintained server-side.



The browser will receive an opaque session identifier through a secure cookie.



Server-side session information may include:



\- BFF session identifier.

\- Authenticated user identifier.

\- Associated OAuth authorization reference.

\- Session creation timestamp.

\- Last activity timestamp.

\- Absolute expiration timestamp.

\- Relevant provider session information.

\- References to stored authorized-client credentials.



The exact persistence representation must be defined during implementation.



Session identifiers must be treated as sensitive bearer credentials.



\### 12.2 Session Lifetime



The BFF session lifecycle must remain compatible with ADR-006.



Initial policy:



\- Access token lifetime: 5 minutes.

\- Session inactivity timeout: 24 hours.

\- Absolute session lifetime: 7 days.



Session activity must not extend the session beyond its absolute lifetime.



An expired or revoked Identity Service authorization must not continue granting access through an apparently valid BFF session.



\### 12.3 Session Fixation Protection



The session identifier must be rotated following successful authentication and other relevant security transitions.



An unauthenticated session identifier must not be preserved as an authenticated session without appropriate fixation protection.



\### 12.4 Concurrent Sessions



Users may have independent sessions on multiple devices.



Each BFF session must be associated with the appropriate authorization grant.



Sessions and refresh credentials must not be unintentionally shared between browser sessions belonging to the same user.



Concurrent session policies will be defined during Identity Service implementation.



\## 13. Session Cookie Security



The preferred production session cookie configuration is:



&#x20;   Set-Cookie: \_\_Host-nexus\_session=<opaque-session-id>;

&#x20;               Path=/;

&#x20;               Secure;

&#x20;               HttpOnly;

&#x20;               SameSite=Lax



Cookie requirements:



\- Secure must be enabled in production.

\- HttpOnly must be enabled for authentication session cookies.

\- SameSite must be explicitly configured.

\- The Domain attribute must be omitted for host-only cookies.

\- The cookie must contain an opaque identifier rather than OAuth tokens.

\- Cookie scope must be restricted appropriately.

\- Session expiration must be enforced by server-side state.



The \_\_Host- prefix should be used when its required conditions are satisfied.



SameSite configuration must be tested against the selected OAuth redirect and response modes.



Development environments may use explicitly documented local configurations without weakening production defaults.



\## 14. Server-Side Session and Token Storage



\### 14.1 Initial Development Storage



A single gateway instance may use in-memory storage during initial development.



This approach must be explicitly limited to suitable development environments.



Restarting the gateway may invalidate local sessions.



\### 14.2 Distributed Session Storage



When multiple gateway instances are deployed, session and authorized-client state must be accessible consistently across instances.



Spring Session with Redis is a proposed solution for distributed WebFlux session storage.



Redis adoption must be justified by deployment and availability requirements.



The session repository and OAuth authorized-client repository must both be evaluated.



Enabling distributed WebSession storage does not automatically guarantee that OAuth tokens, refresh coordination, and OIDC session associations are also distributed.



\### 14.3 Authorized Client Storage



OAuth access and refresh tokens must be stored server-side using appropriate authorized-client persistence mechanisms.



Token storage must:



\- Prevent unauthorized retrieval.

\- Preserve the required session and authorization boundaries.

\- Support token rotation.

\- Support revocation and cleanup.

\- Avoid exposing token values in logs.

\- Protect stored credentials against unauthorized infrastructure access.



Production token storage must use appropriate encryption and access controls.



The exact storage mechanism remains an implementation decision.



\## 15. Token Relay



The gateway will relay appropriate user access tokens to authorized downstream resource servers.



Spring Cloud Gateway's TokenRelay capability will be evaluated for this purpose.



Browser requests must not be trusted to provide authoritative internal bearer credentials.



The BFF must obtain the appropriate access token from the authenticated server-side authorization context.



Before forwarding a protected business request, the gateway must ensure that:



\- The browser session is valid.

\- The associated authorization is usable.

\- The token is intended for the receiving resource server.

\- Required OAuth scopes are available.

\- The token is not expired, or has been successfully refreshed.



The outgoing request may contain:



&#x20;   Authorization: Bearer <access-token>



Access tokens must only be forwarded to approved destinations.



ID tokens and refresh tokens must not be forwarded as business API credentials.



Downstream resource servers must independently validate the access token.



Token relay must not replace business authorization or tenant isolation.



\## 16. Access Token Renewal



When an access token is expired or approaching expiration, the BFF may use the associated refresh token to obtain a new access token.



The renewal process must comply with ADR-006.



The BFF must:



\- Coordinate concurrent refresh attempts for the same authorization.

\- Persist rotated refresh credentials consistently.

\- Avoid reusing consumed refresh tokens.

\- Respect session expiration.

\- Handle revoked or invalid refresh tokens.

\- Require fresh authentication when renewal is no longer possible.



A transient authorization server failure must not be incorrectly classified as confirmed credential compromise.



A failed renewal must never cause the gateway to forward an invalid or expired access token.



The exact concurrency mechanism must be compatible with the selected session storage architecture.



\## 17. CSRF Protection



\### 17.1 Security Requirement



Because the browser authenticates through cookies, state-changing requests require CSRF protection.



The gateway must not disable CSRF protection globally for cookie-authenticated operations.



HTTP methods intended to be safe, such as GET, must not modify business state.



\### 17.2 Session-Bound CSRF Tokens



The initial design will use a session-bound CSRF token.



The BFF may expose a dedicated endpoint:



&#x20;   GET /bff/csrf



The endpoint will provide the token representation required by the configured Spring Security CSRF validation mechanism.



Angular will retain the token in memory and include it in the configured request header for unsafe same-origin requests.



Illustrative header:



&#x20;   X-CSRF-TOKEN: <csrf-token>



The CSRF token must be validated against the authenticated session.



CSRF tokens must be refreshed when invalidated by authentication or logout transitions.



CSRF responses must not be cached publicly.



\### 17.3 Alternative Angular XSRF Integration



Spring Security's CookieServerCsrfTokenRepository may be evaluated as an alternative integration strategy.



Angular supports the conventional XSRF-TOKEN cookie and X-XSRF-TOKEN header mechanism.



If this approach is selected, the CSRF cookie may require JavaScript access.



This exception must not be applied to the authentication session cookie.



The selected approach must satisfy session-binding and security requirements.



\### 17.4 Additional Protections



Additional protections may include:



\- SameSite cookies.

\- Origin validation.

\- Referer validation where appropriate.

\- Fetch Metadata checks.

\- Restrictive CORS policies.



These measures must complement rather than replace the required CSRF validation.



\## 18. Cross-Site Scripting Protection



The BFF reduces direct browser exposure to OAuth tokens but does not eliminate XSS risks.



Malicious JavaScript executing within the application origin may still perform authenticated requests through the BFF.



The frontend and gateway must apply appropriate controls:



\- Angular's standard escaping and sanitization.

\- Restricted unsafe HTML rendering.

\- Content Security Policy.

\- Controlled third-party scripts.

\- Secure dependency management.

\- Appropriate response content types.

\- Avoidance of unnecessary browser-accessible sensitive data.



Authentication cookies must remain HttpOnly.



Frontend security must not rely solely on token storage decisions.



\## 19. Cross-Origin Resource Sharing



The preferred production architecture will use a same-origin Angular and BFF deployment.



This reduces unnecessary cross-origin communication requirements.



If cross-origin access is required, the gateway must:



\- Define explicit allowed origins.

\- Restrict permitted methods.

\- Restrict permitted headers.

\- Handle preflight requests appropriately.

\- Enable credentials only when required.

\- Avoid wildcard origins with credentialed requests.



CORS is a browser-enforced access mechanism.



It must not be treated as authentication, authorization, or complete CSRF protection.



\## 20. Request Header Security



The gateway must remove or overwrite untrusted security-sensitive headers received from external clients.



Examples include:



\- Internal user identity headers.

\- Internal role headers.

\- Internal service identity headers.

\- Untrusted organization context headers.

\- Untrusted forwarding metadata.

\- Browser-supplied Authorization headers on session-authenticated routes.



Trusted identity information must originate from validated authentication mechanisms.



The gateway must not forward browser session cookies to business microservices unnecessarily.



Downstream responses must not be allowed to overwrite protected BFF session cookies.



Forwarded and X-Forwarded-\* headers must only be trusted from explicitly configured infrastructure proxies.



The gateway must prevent header spoofing from influencing security decisions or OAuth redirect construction.



\## 21. Tenant Context



Organization-scoped routes must preserve the requested organization identifier.



The requested organization must not be considered authorized solely because the gateway has forwarded the request.



Business services must independently verify:



\- Authenticated identity.

\- Active organization membership.

\- Organization status.

\- Required permissions.

\- Resource ownership.

\- Resource-specific authorization.



An active organization selected in Angular or stored in a BFF session is a user-interface context, not an authorization credential.



Multiple browser tabs may operate within different authorized organizations.



Tenant isolation must remain consistent with ADR-003 and ADR-006.



\## 22. Rate Limiting



The gateway will provide appropriate traffic controls.



Potential rate-limiting dimensions include:



\- Source IP address.

\- Authenticated user.

\- Session.

\- Route.

\- Organization identifier where reliably validated.



Sensitive authentication operations may require stricter limits.



Rate limiting must not rely on untrusted client-controlled identifiers.



Distributed rate limiting may be introduced when multiple gateway instances require consistent limits.



Spring Cloud Gateway's rate-limiting mechanisms and Redis-backed implementations may be evaluated.



Rate-limited requests should receive HTTP 429 responses.



Where appropriate, responses should provide retry guidance.



Exact limits must be established through testing and operational requirements.



Identity Service and other business services must retain their own protections for sensitive operations.



\## 23. Resilience and Failure Handling



The gateway must define:



\- Connection timeouts.

\- Response timeouts.

\- Request deadlines.

\- Request size limits.

\- Controlled retries.

\- Appropriate circuit breaker behavior where justified.



Automatic retries must not duplicate non-idempotent business operations.



Gateway retries must not be unnecessarily combined with downstream retries.



Authentication and authorization failures must not trigger security-bypassing fallback behavior.



If a required security dependency is unavailable, protected operations must fail closed.



The gateway must not convert downstream failures into misleading successful responses.



\## 24. API Error Handling



Initial gateway response policy:



| Status | Meaning |

|---|---|

| 401 | Browser session or authentication is invalid |

| 403 | Request is forbidden or CSRF validation fails |

| 404 | No approved route or authorized resource is available |

| 413 | Request exceeds the permitted size |

| 429 | Rate limit exceeded |

| 502 | Invalid or failed upstream response |

| 503 | Required service unavailable |

| 504 | Upstream request timed out |



Business-specific error responses should remain consistent with the relevant API contracts.



Unauthenticated API requests should receive an appropriate API error response rather than an unexpected HTML login page.



Interactive authentication navigation may use the required browser redirects.



Sensitive internal exception details must not be exposed.



\## 25. Logout and Session Revocation



Logout must be implemented as a protected state-changing operation.



Illustrative endpoint:



&#x20;   POST /bff/logout



Logout must:



1\. Validate applicable CSRF protection.

2\. Identify the current authenticated session.

3\. Invalidate the local BFF session.

4\. Remove or disable associated authorized-client credentials.

5\. Clear the browser session cookie.

6\. Coordinate authorization grant revocation with Identity Service.

7\. Coordinate OpenID Connect provider logout where applicable.

8\. Record relevant security events.



Local BFF logout must succeed in preventing continued use of the local session even if a remote revocation operation fails.



Remote revocation failures must be recorded and handled through an explicit recovery policy.



Previously issued JWTs must be evaluated according to ADR-006 revocation semantics.



Ending the BFF session, revoking OAuth tokens, and ending the provider's SSO session are related but distinct operations.



\## 26. Frontend Session Endpoints



The BFF may provide limited frontend-specific endpoints.



\### 26.1 Session Information



Illustrative endpoint:



&#x20;   GET /bff/session



Illustrative authenticated response:



```json

{

&#x20; "authenticated": true,

&#x20; "user": {

&#x20;   "id": "user-uuid",

&#x20;   "displayName": "Example User"

&#x20; }

}

```



The response must not expose:



\- Access tokens.

\- Refresh tokens.

\- ID tokens.

\- Raw session identifiers.

\- OAuth client secrets.

\- Internal security persistence details.



Unauthenticated requests may receive a minimal authenticated=false response.



\### 26.2 CSRF Token Endpoint



The BFF may expose the CSRF token required by the selected frontend integration mechanism.



The endpoint must not expose authentication credentials.



\### 26.3 Angular Responsibilities



Angular will:



\- Retrieve session information.

\- Initiate authentication navigation.

\- Send same-origin API requests.

\- Attach the required CSRF header.

\- Handle expired sessions.

\- Present appropriate authorization error states.

\- Maintain frontend navigation state.



Angular route guards and hidden interface controls improve user experience but must not be treated as backend authorization controls.



\## 27. API Composition



The BFF may perform lightweight frontend-specific API composition.



For example, the organization dashboard may require information from CRM, Project, and Organization Service.



Composition must:



\- Preserve user and tenant authorization.

\- Call only approved downstream services.

\- Apply appropriate deadlines.

\- Handle partial failures explicitly.

\- Avoid unnecessary sequential communication.

\- Avoid exposing unauthorized aggregate information.



The composition layer must not become the authoritative owner of business data.



Complex business orchestration must remain within the appropriate business context.



A separate dashboard composition component may be introduced if complexity justifies it.



\## 28. Security Headers and Transport Security



Production traffic must use HTTPS.



Appropriate security headers must be applied at the relevant public entry points.



These include:



\- Strict-Transport-Security.

\- Content-Security-Policy.

\- X-Content-Type-Options.

\- Referrer-Policy.

\- Permissions-Policy.

\- Content Security Policy frame-ancestors restrictions.



Security policies must remain compatible with Angular and the selected authentication flow.



Sensitive responses must use appropriate cache-control directives.



TLS configuration must not disable certificate validation.



The location of TLS termination must be explicitly documented.



Internal communication must comply with SECURITY.md.



\## 29. Observability



The gateway must provide operational visibility into browser-facing communication.



Relevant metrics include:



\- Request rate.

\- Request latency.

\- HTTP response status distribution.

\- Upstream failure rate.

\- Route-specific latency.

\- Rate-limited request count.

\- Active session count.

\- Token refresh failures.

\- Authentication flow failures.

\- Gateway resource utilization.



Structured logs must include appropriate correlation information.



Distributed trace context should be propagated to downstream services.



Sensitive tokens, cookies, credentials, and unnecessary personal information must never be logged.



High-cardinality user or tenant identifiers should not be used indiscriminately as metrics labels.



\## 30. Scalability and Availability



The gateway represents a logical entry point, not necessarily a single running instance.



The production architecture may use multiple gateway instances behind a load balancer.



Horizontal scaling requires appropriate coordination of:



\- Browser sessions.

\- OAuth authorized-client storage.

\- Refresh token rotation.

\- OIDC session associations.

\- Rate limiting.

\- Session revocation.



Shared session infrastructure introduces additional dependencies and availability requirements.



Health checks, readiness checks, graceful shutdown, and appropriate monitoring must be configured.



Management endpoints must remain restricted.



The initial development environment does not claim production-level high availability.



\## 31. Architectural Structure



The gateway will be located at:



&#x20;   services/api-gateway/



Illustrative package organization:



&#x20;   com.nexus.gateway

&#x20;   ├── config

&#x20;   ├── routing

&#x20;   ├── security

&#x20;   ├── session

&#x20;   ├── filter

&#x20;   ├── web

&#x20;   ├── composition

&#x20;   └── observability



The gateway is an infrastructure-oriented component.



It is not required to reproduce the complete domain-oriented package structure of the business microservices.



Packages and abstractions must only be introduced when required.



The gateway must not accumulate unrelated domain logic.



\## 32. Testing Strategy



\### 32.1 Routing Tests



Tests must verify:



\- Correct destination selection.

\- Organization-scoped route handling.

\- Route precedence.

\- Unsupported route rejection.

\- Prevention of internal endpoint exposure.

\- HTTP method restrictions where applicable.



\### 32.2 Authentication Tests



Tests must verify:



\- Successful OIDC authentication.

\- Authorization code exchange.

\- PKCE enforcement.

\- Invalid callback rejection.

\- State and nonce validation.

\- Session identifier rotation.

\- Secure token storage.

\- Expired session handling.



\### 32.3 Browser Security Tests



Tests must verify:



\- Session cookie attributes.

\- CSRF token issuance.

\- Valid CSRF token acceptance.

\- Missing or invalid CSRF token rejection.

\- CSRF token renewal after authentication.

\- Controlled CORS behavior.

\- Security header configuration.

\- Absence of browser-accessible OAuth credentials.



\### 32.4 Token Relay Tests



Tests must verify:



\- Correct access token forwarding.

\- Rejection of invalid session contexts.

\- Expired access token handling.

\- Refresh token rotation.

\- Concurrent refresh coordination.

\- Audience restrictions.

\- Prevention of token relay to unauthorized destinations.

\- Removal of untrusted Authorization headers.

\- Separation between independent user sessions.



\### 32.5 Resilience Tests



Tests must verify:



\- Downstream service unavailability.

\- Request timeouts.

\- Authorization server unavailability.

\- Session storage failure.

\- Rate limiting.

\- Safe handling of partial dashboard responses.

\- Prevention of duplicated business operations caused by retries.



\### 32.6 End-to-End Security Tests



Representative tests must verify:



1\. A user authenticates through the BFF.

2\. Angular receives a valid browser session.

3\. A protected request is sent with the appropriate session and CSRF information.

4\. The gateway forwards a valid access token.

5\. The downstream service independently validates authentication and authorization.

6\. The requested operation respects the tenant boundary.



Tests must also verify logout, session revocation, unauthorized tenant access, and direct access restrictions.



\## 33. Rationale



The combined API Gateway and Backend for Frontend architecture has been selected because NEXUS initially provides a single Angular frontend.



A conventional gateway would centralize routing but would not independently address browser token management.



The selected BFF architecture allows OAuth credentials to remain within trusted server-side infrastructure.



It simplifies frontend authentication responsibilities while preserving independent security enforcement within business microservices.



Combining gateway and BFF capabilities reduces the number of initial deployable components.



The architecture accepts additional server-side session management requirements in exchange for reduced direct browser token exposure and a more controlled frontend integration model.



The decision does not imply that combining Gateway and BFF responsibilities is appropriate for every system.



\## 34. Positive Consequences



\- Centralized browser-facing API routing.

\- Reduced public microservice exposure.

\- Reduced direct browser token exposure.

\- Simplified Angular authentication.

\- Consistent request filtering.

\- Centralized session management.

\- Improved traffic observability.

\- Support for same-origin deployment.

\- Explicit separation between frontend sessions and business authorization.

\- Reduced initial infrastructure compared with separate Gateway and BFF components.



\## 35. Negative Consequences



\- Increased gateway complexity.

\- Additional server-side session state.

\- CSRF protection requirements.

\- Potential gateway availability bottleneck.

\- Additional token storage responsibilities.

\- Concurrent refresh coordination requirements.

\- Potential dependence on distributed session infrastructure.

\- Additional security integration testing.

\- Risk of excessive gateway responsibilities.



\## 36. Risk Mitigation



The following measures will reduce identified risks:



\- Keep business rules within their owning services.

\- Use explicit routes and trusted destinations.

\- Enforce independent downstream authorization.

\- Restrict cookie scope and token exposure.

\- Maintain session-bound CSRF protection.

\- Use established OAuth client implementations.

\- Validate distributed session behavior before horizontal scaling.

\- Coordinate refresh operations safely.

\- Apply bounded timeouts and retries.

\- Protect forwarded headers.

\- Restrict management endpoints.

\- Monitor gateway availability and latency.

\- Avoid introducing unnecessary infrastructure.



\## 37. Validation Criteria



This decision will be validated when:



\- Angular communicates with business services through approved gateway routes.

\- User authentication follows the defined OIDC flow.

\- OAuth tokens remain server-side.

\- Authentication cookies follow the required security policy.

\- CSRF protection rejects unauthorized state-changing requests.

\- Token relay forwards credentials only to approved resource servers.

\- Downstream services independently enforce authorization.

\- Session expiration and logout behave according to policy.

\- Unauthorized cross-tenant access is rejected.

\- Internal endpoints are not unintentionally exposed.

\- Gateway failures are handled predictably.

\- Security and routing tests execute successfully in CI.



The gateway architecture must not be considered production-ready until the relevant controls have been implemented and verified.



\## 38. Open Implementation Decisions



The following implementation details require further validation:



\- Exact Spring Boot and Spring Cloud Gateway versions.

\- Final selection of reactive gateway configuration.

\- OAuth authorized-client persistence.

\- Session-bound CSRF integration with Angular.

\- Distributed refresh coordination.

\- Production session storage.

\- Redis adoption.

\- Rate-limiting thresholds.

\- Public ingress and domain configuration.

\- Service-specific token audience strategy.

\- Logout and remote revocation recovery.

\- Dashboard composition ownership.

\- Gateway timeout configuration.

\- Distributed deployment topology.



\## 39. Related Documents



\- SYSTEM\_ARCHITECTURE.md

\- SECURITY.md

\- NON\_FUNCTIONAL\_REQUIREMENTS.md

\- ADR-001 — Microservices Architecture

\- ADR-002 — Hexagonal Architecture

\- ADR-003 — Shared Multi-Tenancy Architecture

\- ADR-004 — Database per Service

\- ADR-005 — Event-Driven Communication

\- ADR-006 — Authentication and Authorization



\## 40. Review Conditions



This decision must be reconsidered if:



\- Multiple frontend applications require substantially different backend interfaces.

\- Gateway and BFF responsibilities become excessively coupled.

\- Reactive infrastructure introduces disproportionate development complexity.

\- Session management cannot satisfy the required security guarantees.

\- Gateway performance becomes an unacceptable bottleneck.

\- Independent BFF deployment provides demonstrated operational benefits.

\- New deployment requirements justify a different gateway technology.



Significant architectural changes must be documented through a new Architecture Decision Record.



\## 41. Technical References



\- Spring Cloud Gateway: https://docs.spring.io/spring-cloud-gateway/reference/

\- Spring Security: https://docs.spring.io/spring-security/reference/

\- Spring Session: https://docs.spring.io/spring-session/reference/

\- Angular Security: https://angular.dev/best-practices/security

\- OAuth 2.0 Security Best Current Practice — RFC 9700.

\- Proof Key for Code Exchange — RFC 7636.

\- OAuth 2.0 Token Revocation — RFC 7009.

\- OpenID Connect Core 1.0.

\- OpenID Connect RP-Initiated Logout 1.0.

\- OWASP Cross-Site Request Forgery Prevention Cheat Sheet.

\- OWASP Session Management Cheat Sheet.

\- OWASP Cross Site Scripting Prevention Cheat Sheet.# ADR-007 — Adoption of API Gateway and Backend for Frontend



\## 1. Status



Accepted — Pending implementation and validation.



\*\*Date:\*\* 2026-12-03



\## 2. Context



NEXUS follows a microservices architecture consisting of independently deployed business services and an Angular frontend.



The frontend must interact with multiple business capabilities while maintaining secure authentication, consistent communication contracts, tenant isolation, and a manageable client-side architecture.



Direct browser communication with individual microservices would increase public network exposure, introduce infrastructure awareness into the frontend, and complicate authentication and token management.



A browser-facing architecture must be selected to provide a controlled entry point, secure session management, request routing, and appropriate cross-cutting security mechanisms.



The selected approach must remain compatible with the authentication and authorization architecture established in ADR-006.



\## 3. Decision Drivers



The following factors influence this architectural decision:



\- Reduced public infrastructure exposure.

\- Secure browser authentication.

\- Protection of OAuth tokens.

\- Centralized request routing.

\- Frontend independence from service topology.

\- Consistent API communication.

\- Defense in depth.

\- CSRF and XSS mitigation.

\- Session lifecycle management.

\- Distributed observability.

\- Independent service authorization.

\- Scalability.

\- Availability.

\- Operational complexity.

\- Development effort.



\## 4. Considered Alternatives



\### 4.1 Direct Frontend-to-Microservice Communication



Angular would communicate directly with individual business microservices.



Advantages:



\- No additional gateway infrastructure.

\- Direct request execution.

\- Reduced intermediary processing.



Disadvantages:



\- Increased public attack surface.

\- Frontend coupling to service topology.

\- More complex CORS configuration.

\- Distributed browser-facing security configuration.

\- Increased token management responsibilities in the frontend.

\- More difficult centralized traffic management.



\### 4.2 Conventional API Gateway



A centralized API Gateway would route browser requests to backend services while the frontend manages its OAuth tokens.



Advantages:



\- Centralized routing.

\- Reduced public service exposure.

\- Consistent request filtering.

\- Simplified frontend API addressing.



Disadvantages:



\- OAuth tokens may remain accessible to browser JavaScript.

\- The frontend retains token lifecycle responsibilities.

\- Browser token storage requires additional security considerations.

\- The gateway does not independently solve secure session management.



\### 4.3 Separate API Gateway and BFF



A dedicated Backend for Frontend would manage Angular-specific interactions, while a separate API Gateway would provide general routing and traffic management.



Advantages:



\- Clear component responsibilities.

\- Independent deployment and scaling.

\- Support for multiple frontend-specific backends.

\- Greater architectural flexibility.



Disadvantages:



\- Additional deployable components.

\- Additional network communication.

\- Increased infrastructure complexity.

\- Increased operational and development effort.



\### 4.4 Combined API Gateway and BFF



A single browser-facing component would provide API routing and frontend-specific authentication and session management.



Advantages:



\- Centralized browser-facing communication.

\- Reduced exposure of OAuth tokens.

\- Simplified frontend authentication.

\- Fewer initial infrastructure components.

\- Integration with Spring Security and Spring Cloud Gateway.



Disadvantages:



\- Increased gateway responsibilities.

\- Additional session management requirements.

\- Potential availability bottleneck.

\- More complex security configuration.

\- Potential risk of accumulating unrelated business logic.



\## 5. Decision



NEXUS will adopt a combined API Gateway and Backend for Frontend architecture.



Spring Cloud Gateway will provide the initial implementation.



The proposed implementation will use Spring Cloud Gateway Server WebFlux together with Spring Security's reactive OAuth 2.0 Client capabilities.



The gateway will act as:



\- A reverse proxy.

\- A centralized API entry point.

\- A confidential OAuth client.

\- A browser-facing Backend for Frontend.

\- A session management component.

\- A cross-cutting request filtering component.



The gateway must not become the authoritative owner of business data or business authorization rules.



Exact framework versions will be established in TECHNOLOGY\_STACK.md.



\## 6. Component Responsibilities



\### 6.1 API Gateway Responsibilities



The gateway will provide:



\- Request routing.

\- Request and response filtering.

\- Controlled public API exposure.

\- Request size limits.

\- Rate limiting.

\- Correlation identifier propagation.

\- Controlled forwarded-header handling.

\- Timeout configuration.

\- Consistent gateway-level error handling.

\- Traffic and dependency monitoring.



\### 6.2 BFF Responsibilities



The BFF will provide:



\- Initiation of user authentication.

\- OAuth authorization code exchange.

\- OpenID Connect identity validation.

\- Browser session management.

\- Server-side OAuth token storage.

\- Access token renewal.

\- Token relay.

\- CSRF protection.

\- Logout coordination.

\- Frontend session information.

\- Limited frontend-specific response composition where justified.



\### 6.3 Excluded Responsibilities



The gateway must not own:



\- User credentials.

\- Organization membership records.

\- Role-to-permission mappings.

\- Customer business rules.

\- Project or task lifecycle rules.

\- Authoritative business persistence.

\- Business event processing.

\- Distributed business transactions.



These responsibilities remain within the corresponding business microservices.



\## 7. Deployment Architecture



The preferred production topology will expose Angular and the BFF under the same origin.



Illustrative public endpoints:



&#x20;   https://app.nexus.example/

&#x20;   https://app.nexus.example/api/v1/

&#x20;   https://app.nexus.example/bff/



Identity Service will expose the required browser-facing OAuth and OpenID Connect endpoints through a controlled public ingress.



Illustrative issuer:



&#x20;   https://identity.nexus.example



These domains are placeholders and do not represent registered production infrastructure.



Business microservices must remain accessible only through authorized internal communication paths.



The gateway is the primary entry point for frontend business API requests.



It is not the exclusive entry point for all platform communication.



Internal REST communication and Kafka traffic must not be unnecessarily routed through the browser-facing gateway.



\## 8. Routing Architecture



\### 8.1 Explicit Route Definitions



Routes must be explicitly configured and version-controlled.



Illustrative route ownership:



| Path | Destination |

|---|---|

| /api/v1/users/me | Identity Service |

| /api/v1/organizations | Organization Service |

| /api/v1/organizations/{orgId}/members/\*\* | Organization Service |

| /api/v1/organizations/{orgId}/teams/\*\* | Organization Service |

| /api/v1/organizations/{orgId}/customers/\*\* | CRM Service |

| /api/v1/organizations/{orgId}/projects/\*\* | Project Service |

| /api/v1/organizations/{orgId}/tasks/\*\* | Project Service |

| /api/v1/organizations/{orgId}/notifications/\*\* | Notification Service |

| /bff/session | Local BFF |

| /bff/csrf | Local BFF |

| /bff/logout | Local BFF |



The route table is conceptual and must be completed during API contract design.



\### 8.2 Route Restrictions



The gateway must:



\- Expose only approved public routes.

\- Prevent unintended access to internal service endpoints.

\- Reject ambiguous or unsupported routes.

\- Preserve the required organization context.

\- Validate route ordering when patterns overlap.

\- Restrict unsupported HTTP methods where appropriate.



Broad organization route patterns must not accidentally intercept routes owned by CRM, Project, or Notification Service.



Routing must not depend on arbitrary destinations supplied by clients.



Automatic exposure of every discovered service is prohibited.



\### 8.3 Service Discovery



The initial development environment will use explicit service addresses and Docker Compose DNS.



A dedicated service discovery platform is not required initially.



Service discovery may be introduced if deployment requirements justify it.



\## 9. Reactive Gateway Architecture



Spring Cloud Gateway Server WebFlux is proposed for the gateway implementation.



The gateway primarily performs network-oriented operations and request forwarding.



A reactive implementation can support efficient handling of concurrent I/O operations.



The gateway must avoid blocking operations on reactive event-loop threads.



Blocking persistence clients, synchronous HTTP clients, and blocking external SDKs must not be introduced into reactive execution paths without appropriate isolation.



Reactive programming is not required for all business microservices.



Business services may continue using Spring MVC, Spring Data JPA, and Hibernate.



Reactive and traditional servlet-based applications may coexist within the NEXUS architecture.



\## 10. OAuth Client Architecture



The BFF will be registered as a confidential OAuth client.



Illustrative client identifier:



&#x20;   nexus-bff



The client must use:



\- Authorization Code Flow.

\- PKCE with S256.

\- OpenID Connect.

\- Registered redirect URIs.

\- Secure client authentication.

\- Restricted OAuth scopes.



The OAuth client secret or private client credential must remain within trusted server-side infrastructure.



Angular must never receive confidential OAuth client credentials.



PKCE behavior must be explicitly verified for the selected confidential client configuration.



\## 11. Browser Authentication Flow



The primary authentication flow will operate as follows:



1\. The user accesses Angular.

2\. Angular determines whether a valid BFF session exists.

3\. The browser initiates authentication through the BFF.

4\. The BFF generates the required OAuth transaction state, nonce, and PKCE values.

5\. The browser is redirected to Identity Service.

6\. Identity Service authenticates the user.

7\. Identity Service redirects the browser to the registered BFF callback.

8\. The BFF validates the authorization response.

9\. The BFF exchanges the authorization code for tokens.

10\. The BFF validates the ID token.

11\. The BFF establishes or rotates the authenticated browser session.

12\. The browser receives a secure session cookie.

13\. Angular retrieves approved session information from the BFF.



Access tokens and refresh tokens must not be returned to Angular through ordinary frontend session endpoints.



The authorization server must remain responsible for validating user credentials.



The BFF must not implement an alternative password grant.



\## 12. Browser Session Management



\### 12.1 Session Model



Browser sessions will be maintained server-side.



The browser will receive an opaque session identifier through a secure cookie.



Server-side session information may include:



\- BFF session identifier.

\- Authenticated user identifier.

\- Associated OAuth authorization reference.

\- Session creation timestamp.

\- Last activity timestamp.

\- Absolute expiration timestamp.

\- Relevant provider session information.

\- References to stored authorized-client credentials.



The exact persistence representation must be defined during implementation.



Session identifiers must be treated as sensitive bearer credentials.



\### 12.2 Session Lifetime



The BFF session lifecycle must remain compatible with ADR-006.



Initial policy:



\- Access token lifetime: 5 minutes.

\- Session inactivity timeout: 24 hours.

\- Absolute session lifetime: 7 days.



Session activity must not extend the session beyond its absolute lifetime.



An expired or revoked Identity Service authorization must not continue granting access through an apparently valid BFF session.



\### 12.3 Session Fixation Protection



The session identifier must be rotated following successful authentication and other relevant security transitions.



An unauthenticated session identifier must not be preserved as an authenticated session without appropriate fixation protection.



\### 12.4 Concurrent Sessions



Users may have independent sessions on multiple devices.



Each BFF session must be associated with the appropriate authorization grant.



Sessions and refresh credentials must not be unintentionally shared between browser sessions belonging to the same user.



Concurrent session policies will be defined during Identity Service implementation.



\## 13. Session Cookie Security



The preferred production session cookie configuration is:



&#x20;   Set-Cookie: \_\_Host-nexus\_session=<opaque-session-id>;

&#x20;               Path=/;

&#x20;               Secure;

&#x20;               HttpOnly;

&#x20;               SameSite=Lax



Cookie requirements:



\- Secure must be enabled in production.

\- HttpOnly must be enabled for authentication session cookies.

\- SameSite must be explicitly configured.

\- The Domain attribute must be omitted for host-only cookies.

\- The cookie must contain an opaque identifier rather than OAuth tokens.

\- Cookie scope must be restricted appropriately.

\- Session expiration must be enforced by server-side state.



The \_\_Host- prefix should be used when its required conditions are satisfied.



SameSite configuration must be tested against the selected OAuth redirect and response modes.



Development environments may use explicitly documented local configurations without weakening production defaults.



\## 14. Server-Side Session and Token Storage



\### 14.1 Initial Development Storage



A single gateway instance may use in-memory storage during initial development.



This approach must be explicitly limited to suitable development environments.



Restarting the gateway may invalidate local sessions.



\### 14.2 Distributed Session Storage



When multiple gateway instances are deployed, session and authorized-client state must be accessible consistently across instances.



Spring Session with Redis is a proposed solution for distributed WebFlux session storage.



Redis adoption must be justified by deployment and availability requirements.



The session repository and OAuth authorized-client repository must both be evaluated.



Enabling distributed WebSession storage does not automatically guarantee that OAuth tokens, refresh coordination, and OIDC session associations are also distributed.



\### 14.3 Authorized Client Storage



OAuth access and refresh tokens must be stored server-side using appropriate authorized-client persistence mechanisms.



Token storage must:



\- Prevent unauthorized retrieval.

\- Preserve the required session and authorization boundaries.

\- Support token rotation.

\- Support revocation and cleanup.

\- Avoid exposing token values in logs.

\- Protect stored credentials against unauthorized infrastructure access.



Production token storage must use appropriate encryption and access controls.



The exact storage mechanism remains an implementation decision.



\## 15. Token Relay



The gateway will relay appropriate user access tokens to authorized downstream resource servers.



Spring Cloud Gateway's TokenRelay capability will be evaluated for this purpose.



Browser requests must not be trusted to provide authoritative internal bearer credentials.



The BFF must obtain the appropriate access token from the authenticated server-side authorization context.



Before forwarding a protected business request, the gateway must ensure that:



\- The browser session is valid.

\- The associated authorization is usable.

\- The token is intended for the receiving resource server.

\- Required OAuth scopes are available.

\- The token is not expired, or has been successfully refreshed.



The outgoing request may contain:



&#x20;   Authorization: Bearer <access-token>



Access tokens must only be forwarded to approved destinations.



ID tokens and refresh tokens must not be forwarded as business API credentials.



Downstream resource servers must independently validate the access token.



Token relay must not replace business authorization or tenant isolation.



\## 16. Access Token Renewal



When an access token is expired or approaching expiration, the BFF may use the associated refresh token to obtain a new access token.



The renewal process must comply with ADR-006.



The BFF must:



\- Coordinate concurrent refresh attempts for the same authorization.

\- Persist rotated refresh credentials consistently.

\- Avoid reusing consumed refresh tokens.

\- Respect session expiration.

\- Handle revoked or invalid refresh tokens.

\- Require fresh authentication when renewal is no longer possible.



A transient authorization server failure must not be incorrectly classified as confirmed credential compromise.



A failed renewal must never cause the gateway to forward an invalid or expired access token.



The exact concurrency mechanism must be compatible with the selected session storage architecture.



\## 17. CSRF Protection



\### 17.1 Security Requirement



Because the browser authenticates through cookies, state-changing requests require CSRF protection.



The gateway must not disable CSRF protection globally for cookie-authenticated operations.



HTTP methods intended to be safe, such as GET, must not modify business state.



\### 17.2 Session-Bound CSRF Tokens



The initial design will use a session-bound CSRF token.



The BFF may expose a dedicated endpoint:



&#x20;   GET /bff/csrf



The endpoint will provide the token representation required by the configured Spring Security CSRF validation mechanism.



Angular will retain the token in memory and include it in the configured request header for unsafe same-origin requests.



Illustrative header:



&#x20;   X-CSRF-TOKEN: <csrf-token>



The CSRF token must be validated against the authenticated session.



CSRF tokens must be refreshed when invalidated by authentication or logout transitions.



CSRF responses must not be cached publicly.



\### 17.3 Alternative Angular XSRF Integration



Spring Security's CookieServerCsrfTokenRepository may be evaluated as an alternative integration strategy.



Angular supports the conventional XSRF-TOKEN cookie and X-XSRF-TOKEN header mechanism.



If this approach is selected, the CSRF cookie may require JavaScript access.



This exception must not be applied to the authentication session cookie.



The selected approach must satisfy session-binding and security requirements.



\### 17.4 Additional Protections



Additional protections may include:



\- SameSite cookies.

\- Origin validation.

\- Referer validation where appropriate.

\- Fetch Metadata checks.

\- Restrictive CORS policies.



These measures must complement rather than replace the required CSRF validation.



\## 18. Cross-Site Scripting Protection



The BFF reduces direct browser exposure to OAuth tokens but does not eliminate XSS risks.



Malicious JavaScript executing within the application origin may still perform authenticated requests through the BFF.



The frontend and gateway must apply appropriate controls:



\- Angular's standard escaping and sanitization.

\- Restricted unsafe HTML rendering.

\- Content Security Policy.

\- Controlled third-party scripts.

\- Secure dependency management.

\- Appropriate response content types.

\- Avoidance of unnecessary browser-accessible sensitive data.



Authentication cookies must remain HttpOnly.



Frontend security must not rely solely on token storage decisions.



\## 19. Cross-Origin Resource Sharing



The preferred production architecture will use a same-origin Angular and BFF deployment.



This reduces unnecessary cross-origin communication requirements.



If cross-origin access is required, the gateway must:



\- Define explicit allowed origins.

\- Restrict permitted methods.

\- Restrict permitted headers.

\- Handle preflight requests appropriately.

\- Enable credentials only when required.

\- Avoid wildcard origins with credentialed requests.



CORS is a browser-enforced access mechanism.



It must not be treated as authentication, authorization, or complete CSRF protection.



\## 20. Request Header Security



The gateway must remove or overwrite untrusted security-sensitive headers received from external clients.



Examples include:



\- Internal user identity headers.

\- Internal role headers.

\- Internal service identity headers.

\- Untrusted organization context headers.

\- Untrusted forwarding metadata.

\- Browser-supplied Authorization headers on session-authenticated routes.



Trusted identity information must originate from validated authentication mechanisms.



The gateway must not forward browser session cookies to business microservices unnecessarily.



Downstream responses must not be allowed to overwrite protected BFF session cookies.



Forwarded and X-Forwarded-\* headers must only be trusted from explicitly configured infrastructure proxies.



The gateway must prevent header spoofing from influencing security decisions or OAuth redirect construction.



\## 21. Tenant Context



Organization-scoped routes must preserve the requested organization identifier.



The requested organization must not be considered authorized solely because the gateway has forwarded the request.



Business services must independently verify:



\- Authenticated identity.

\- Active organization membership.

\- Organization status.

\- Required permissions.

\- Resource ownership.

\- Resource-specific authorization.



An active organization selected in Angular or stored in a BFF session is a user-interface context, not an authorization credential.



Multiple browser tabs may operate within different authorized organizations.



Tenant isolation must remain consistent with ADR-003 and ADR-006.



\## 22. Rate Limiting



The gateway will provide appropriate traffic controls.



Potential rate-limiting dimensions include:



\- Source IP address.

\- Authenticated user.

\- Session.

\- Route.

\- Organization identifier where reliably validated.



Sensitive authentication operations may require stricter limits.



Rate limiting must not rely on untrusted client-controlled identifiers.



Distributed rate limiting may be introduced when multiple gateway instances require consistent limits.



Spring Cloud Gateway's rate-limiting mechanisms and Redis-backed implementations may be evaluated.



Rate-limited requests should receive HTTP 429 responses.



Where appropriate, responses should provide retry guidance.



Exact limits must be established through testing and operational requirements.



Identity Service and other business services must retain their own protections for sensitive operations.



\## 23. Resilience and Failure Handling



The gateway must define:



\- Connection timeouts.

\- Response timeouts.

\- Request deadlines.

\- Request size limits.

\- Controlled retries.

\- Appropriate circuit breaker behavior where justified.



Automatic retries must not duplicate non-idempotent business operations.



Gateway retries must not be unnecessarily combined with downstream retries.



Authentication and authorization failures must not trigger security-bypassing fallback behavior.



If a required security dependency is unavailable, protected operations must fail closed.



The gateway must not convert downstream failures into misleading successful responses.



\## 24. API Error Handling



Initial gateway response policy:



| Status | Meaning |

|---|---|

| 401 | Browser session or authentication is invalid |

| 403 | Request is forbidden or CSRF validation fails |

| 404 | No approved route or authorized resource is available |

| 413 | Request exceeds the permitted size |

| 429 | Rate limit exceeded |

| 502 | Invalid or failed upstream response |

| 503 | Required service unavailable |

| 504 | Upstream request timed out |



Business-specific error responses should remain consistent with the relevant API contracts.



Unauthenticated API requests should receive an appropriate API error response rather than an unexpected HTML login page.



Interactive authentication navigation may use the required browser redirects.



Sensitive internal exception details must not be exposed.



\## 25. Logout and Session Revocation



Logout must be implemented as a protected state-changing operation.



Illustrative endpoint:



&#x20;   POST /bff/logout



Logout must:



1\. Validate applicable CSRF protection.

2\. Identify the current authenticated session.

3\. Invalidate the local BFF session.

4\. Remove or disable associated authorized-client credentials.

5\. Clear the browser session cookie.

6\. Coordinate authorization grant revocation with Identity Service.

7\. Coordinate OpenID Connect provider logout where applicable.

8\. Record relevant security events.



Local BFF logout must succeed in preventing continued use of the local session even if a remote revocation operation fails.



Remote revocation failures must be recorded and handled through an explicit recovery policy.



Previously issued JWTs must be evaluated according to ADR-006 revocation semantics.



Ending the BFF session, revoking OAuth tokens, and ending the provider's SSO session are related but distinct operations.



\## 26. Frontend Session Endpoints



The BFF may provide limited frontend-specific endpoints.



\### 26.1 Session Information



Illustrative endpoint:



&#x20;   GET /bff/session



Illustrative authenticated response:



```json

{

&#x20; "authenticated": true,

&#x20; "user": {

&#x20;   "id": "user-uuid",

&#x20;   "displayName": "Example User"

&#x20; }

}

```



The response must not expose:



\- Access tokens.

\- Refresh tokens.

\- ID tokens.

\- Raw session identifiers.

\- OAuth client secrets.

\- Internal security persistence details.



Unauthenticated requests may receive a minimal authenticated=false response.



\### 26.2 CSRF Token Endpoint



The BFF may expose the CSRF token required by the selected frontend integration mechanism.



The endpoint must not expose authentication credentials.



\### 26.3 Angular Responsibilities



Angular will:



\- Retrieve session information.

\- Initiate authentication navigation.

\- Send same-origin API requests.

\- Attach the required CSRF header.

\- Handle expired sessions.

\- Present appropriate authorization error states.

\- Maintain frontend navigation state.



Angular route guards and hidden interface controls improve user experience but must not be treated as backend authorization controls.



\## 27. API Composition



The BFF may perform lightweight frontend-specific API composition.



For example, the organization dashboard may require information from CRM, Project, and Organization Service.



Composition must:



\- Preserve user and tenant authorization.

\- Call only approved downstream services.

\- Apply appropriate deadlines.

\- Handle partial failures explicitly.

\- Avoid unnecessary sequential communication.

\- Avoid exposing unauthorized aggregate information.



The composition layer must not become the authoritative owner of business data.



Complex business orchestration must remain within the appropriate business context.



A separate dashboard composition component may be introduced if complexity justifies it.



\## 28. Security Headers and Transport Security



Production traffic must use HTTPS.



Appropriate security headers must be applied at the relevant public entry points.



These include:



\- Strict-Transport-Security.

\- Content-Security-Policy.

\- X-Content-Type-Options.

\- Referrer-Policy.

\- Permissions-Policy.

\- Content Security Policy frame-ancestors restrictions.



Security policies must remain compatible with Angular and the selected authentication flow.



Sensitive responses must use appropriate cache-control directives.



TLS configuration must not disable certificate validation.



The location of TLS termination must be explicitly documented.



Internal communication must comply with SECURITY.md.



\## 29. Observability



The gateway must provide operational visibility into browser-facing communication.



Relevant metrics include:



\- Request rate.

\- Request latency.

\- HTTP response status distribution.

\- Upstream failure rate.

\- Route-specific latency.

\- Rate-limited request count.

\- Active session count.

\- Token refresh failures.

\- Authentication flow failures.

\- Gateway resource utilization.



Structured logs must include appropriate correlation information.



Distributed trace context should be propagated to downstream services.



Sensitive tokens, cookies, credentials, and unnecessary personal information must never be logged.



High-cardinality user or tenant identifiers should not be used indiscriminately as metrics labels.



\## 30. Scalability and Availability



The gateway represents a logical entry point, not necessarily a single running instance.



The production architecture may use multiple gateway instances behind a load balancer.



Horizontal scaling requires appropriate coordination of:



\- Browser sessions.

\- OAuth authorized-client storage.

\- Refresh token rotation.

\- OIDC session associations.

\- Rate limiting.

\- Session revocation.



Shared session infrastructure introduces additional dependencies and availability requirements.



Health checks, readiness checks, graceful shutdown, and appropriate monitoring must be configured.



Management endpoints must remain restricted.



The initial development environment does not claim production-level high availability.



\## 31. Architectural Structure



The gateway will be located at:



&#x20;   services/api-gateway/



Illustrative package organization:



&#x20;   com.nexus.gateway

&#x20;   ├── config

&#x20;   ├── routing

&#x20;   ├── security

&#x20;   ├── session

&#x20;   ├── filter

&#x20;   ├── web

&#x20;   ├── composition

&#x20;   └── observability



The gateway is an infrastructure-oriented component.



It is not required to reproduce the complete domain-oriented package structure of the business microservices.



Packages and abstractions must only be introduced when required.



The gateway must not accumulate unrelated domain logic.



\## 32. Testing Strategy



\### 32.1 Routing Tests



Tests must verify:



\- Correct destination selection.

\- Organization-scoped route handling.

\- Route precedence.

\- Unsupported route rejection.

\- Prevention of internal endpoint exposure.

\- HTTP method restrictions where applicable.



\### 32.2 Authentication Tests



Tests must verify:



\- Successful OIDC authentication.

\- Authorization code exchange.

\- PKCE enforcement.

\- Invalid callback rejection.

\- State and nonce validation.

\- Session identifier rotation.

\- Secure token storage.

\- Expired session handling.



\### 32.3 Browser Security Tests



Tests must verify:



\- Session cookie attributes.

\- CSRF token issuance.

\- Valid CSRF token acceptance.

\- Missing or invalid CSRF token rejection.

\- CSRF token renewal after authentication.

\- Controlled CORS behavior.

\- Security header configuration.

\- Absence of browser-accessible OAuth credentials.



\### 32.4 Token Relay Tests



Tests must verify:



\- Correct access token forwarding.

\- Rejection of invalid session contexts.

\- Expired access token handling.

\- Refresh token rotation.

\- Concurrent refresh coordination.

\- Audience restrictions.

\- Prevention of token relay to unauthorized destinations.

\- Removal of untrusted Authorization headers.

\- Separation between independent user sessions.



\### 32.5 Resilience Tests



Tests must verify:



\- Downstream service unavailability.

\- Request timeouts.

\- Authorization server unavailability.

\- Session storage failure.

\- Rate limiting.

\- Safe handling of partial dashboard responses.

\- Prevention of duplicated business operations caused by retries.



\### 32.6 End-to-End Security Tests



Representative tests must verify:



1\. A user authenticates through the BFF.

2\. Angular receives a valid browser session.

3\. A protected request is sent with the appropriate session and CSRF information.

4\. The gateway forwards a valid access token.

5\. The downstream service independently validates authentication and authorization.

6\. The requested operation respects the tenant boundary.



Tests must also verify logout, session revocation, unauthorized tenant access, and direct access restrictions.



\## 33. Rationale



The combined API Gateway and Backend for Frontend architecture has been selected because NEXUS initially provides a single Angular frontend.



A conventional gateway would centralize routing but would not independently address browser token management.



The selected BFF architecture allows OAuth credentials to remain within trusted server-side infrastructure.



It simplifies frontend authentication responsibilities while preserving independent security enforcement within business microservices.



Combining gateway and BFF capabilities reduces the number of initial deployable components.



The architecture accepts additional server-side session management requirements in exchange for reduced direct browser token exposure and a more controlled frontend integration model.



The decision does not imply that combining Gateway and BFF responsibilities is appropriate for every system.



\## 34. Positive Consequences



\- Centralized browser-facing API routing.

\- Reduced public microservice exposure.

\- Reduced direct browser token exposure.

\- Simplified Angular authentication.

\- Consistent request filtering.

\- Centralized session management.

\- Improved traffic observability.

\- Support for same-origin deployment.

\- Explicit separation between frontend sessions and business authorization.

\- Reduced initial infrastructure compared with separate Gateway and BFF components.



\## 35. Negative Consequences



\- Increased gateway complexity.

\- Additional server-side session state.

\- CSRF protection requirements.

\- Potential gateway availability bottleneck.

\- Additional token storage responsibilities.

\- Concurrent refresh coordination requirements.

\- Potential dependence on distributed session infrastructure.

\- Additional security integration testing.

\- Risk of excessive gateway responsibilities.



\## 36. Risk Mitigation



The following measures will reduce identified risks:



\- Keep business rules within their owning services.

\- Use explicit routes and trusted destinations.

\- Enforce independent downstream authorization.

\- Restrict cookie scope and token exposure.

\- Maintain session-bound CSRF protection.

\- Use established OAuth client implementations.

\- Validate distributed session behavior before horizontal scaling.

\- Coordinate refresh operations safely.

\- Apply bounded timeouts and retries.

\- Protect forwarded headers.

\- Restrict management endpoints.

\- Monitor gateway availability and latency.

\- Avoid introducing unnecessary infrastructure.



\## 37. Validation Criteria



This decision will be validated when:



\- Angular communicates with business services through approved gateway routes.

\- User authentication follows the defined OIDC flow.

\- OAuth tokens remain server-side.

\- Authentication cookies follow the required security policy.

\- CSRF protection rejects unauthorized state-changing requests.

\- Token relay forwards credentials only to approved resource servers.

\- Downstream services independently enforce authorization.

\- Session expiration and logout behave according to policy.

\- Unauthorized cross-tenant access is rejected.

\- Internal endpoints are not unintentionally exposed.

\- Gateway failures are handled predictably.

\- Security and routing tests execute successfully in CI.



The gateway architecture must not be considered production-ready until the relevant controls have been implemented and verified.



\## 38. Open Implementation Decisions



The following implementation details require further validation:



\- Exact Spring Boot and Spring Cloud Gateway versions.

\- Final selection of reactive gateway configuration.

\- OAuth authorized-client persistence.

\- Session-bound CSRF integration with Angular.

\- Distributed refresh coordination.

\- Production session storage.

\- Redis adoption.

\- Rate-limiting thresholds.

\- Public ingress and domain configuration.

\- Service-specific token audience strategy.

\- Logout and remote revocation recovery.

\- Dashboard composition ownership.

\- Gateway timeout configuration.

\- Distributed deployment topology.



\## 39. Related Documents



\- SYSTEM\_ARCHITECTURE.md

\- SECURITY.md

\- NON\_FUNCTIONAL\_REQUIREMENTS.md

\- ADR-001 — Microservices Architecture

\- ADR-002 — Hexagonal Architecture

\- ADR-003 — Shared Multi-Tenancy Architecture

\- ADR-004 — Database per Service

\- ADR-005 — Event-Driven Communication

\- ADR-006 — Authentication and Authorization



\## 40. Review Conditions



This decision must be reconsidered if:



\- Multiple frontend applications require substantially different backend interfaces.

\- Gateway and BFF responsibilities become excessively coupled.

\- Reactive infrastructure introduces disproportionate development complexity.

\- Session management cannot satisfy the required security guarantees.

\- Gateway performance becomes an unacceptable bottleneck.

\- Independent BFF deployment provides demonstrated operational benefits.

\- New deployment requirements justify a different gateway technology.



Significant architectural changes must be documented through a new Architecture Decision Record.



\## 41. Technical References



\- Spring Cloud Gateway: https://docs.spring.io/spring-cloud-gateway/reference/

\- Spring Security: https://docs.spring.io/spring-security/reference/

\- Spring Session: https://docs.spring.io/spring-session/reference/

\- Angular Security: https://angular.dev/best-practices/security

\- OAuth 2.0 Security Best Current Practice — RFC 9700.

\- Proof Key for Code Exchange — RFC 7636.

\- OAuth 2.0 Token Revocation — RFC 7009.

\- OpenID Connect Core 1.0.

\- OpenID Connect RP-Initiated Logout 1.0.

\- OWASP Cross-Site Request Forgery Prevention Cheat Sheet.

\- OWASP Session Management Cheat Sheet.

\- OWASP Cross Site Scripting Prevention Cheat Sheet.

