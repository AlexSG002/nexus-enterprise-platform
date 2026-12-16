package com.nexus.identity;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.util.UriComponentsBuilder;


import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;

import static org.springframework.security.test.web.servlet.request
        .SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup
        .SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request
        .MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result
        .MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result
        .MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request
        .SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request
        .MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result
        .MockMvcResultMatchers.jsonPath;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@Import(IdentitySecurityTestConfiguration.class)
class IdentityAuthorizationServerHttpTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:18.7");

    @LocalServerPort
    private int port;

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void shouldExposeOAuth2Metadata() throws Exception {
        var request = HttpRequest.newBuilder()
                .uri(URI.create(
                        "http://localhost:" + port
                                + "/.well-known/oauth-authorization-server"
                ))
                .GET()
                .build();

        try (var client = HttpClient.newHttpClient()) {
            var response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(response.body())
                    .contains("authorization_endpoint")
                    .contains("token_endpoint");
        }
    }

    @TestConfiguration
    static class HttpTestConfiguration {

        @Bean
        @Order(1)
        SecurityFilterChain authorizationServerChain(HttpSecurity http) {

            var authorizationServer =
                    new OAuth2AuthorizationServerConfigurer();

            http
                    .securityMatcher(authorizationServer.getEndpointsMatcher())
                    .with(authorizationServer, Customizer.withDefaults());

            return http.build();
        }

        @Bean
        @Order(2)
        SecurityFilterChain remainingRequestsChain(HttpSecurity http) {

            http.authorizeHttpRequests(auth ->
                    auth.anyRequest().denyAll()
            );

            return http.build();
        }
    }

    private String createAuthorizationCode(String verifier) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(verifier.getBytes(StandardCharsets.US_ASCII));

        String challenge = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(digest);

        var result = mvc.perform(get("/oauth2/authorize")
                        .with(user("test-user"))
                        .queryParam("response_type", "code")
                        .queryParam("client_id", "nexus-bff-test")
                        .queryParam("redirect_uri",
                                "http://127.0.0.1:8081/login/oauth2/code/nexus")
                        .queryParam("scope", "nexus.api")
                        .queryParam("state", "test-state")
                        .queryParam("code_challenge", challenge)
                        .queryParam("code_challenge_method", "S256"))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        String location = result.getResponse().getHeader("Location");

        assertThat(location).isNotNull();

        String code = UriComponentsBuilder.fromUriString(location)
                .build()
                .getQueryParams()
                .getFirst("code");

        assertThat(code).isNotBlank();
        return code;
    }

    @Test
    void shouldRejectAuthorizationWithoutPkce() throws Exception {
        mvc.perform(get("/oauth2/authorize")
                        .with(user("test-user"))
                        .queryParam("response_type", "code")
                        .queryParam("client_id", "nexus-bff-test")
                        .queryParam("redirect_uri",
                                "http://127.0.0.1:8081/login/oauth2/code/nexus")
                        .queryParam("scope", "nexus.api")
                        .queryParam("state", "test-state"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string(
                        "Location", containsString("error=invalid_request")
                ));
    }

    @Test
    void shouldIssueCodeWithS256Challenge() throws Exception {
        String verifier = "a".repeat(43);

        byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(verifier.getBytes(StandardCharsets.US_ASCII));

        String challenge = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(digest);

        mvc.perform(get("/oauth2/authorize")
                        .with(user("test-user"))
                        .queryParam("response_type", "code")
                        .queryParam("client_id", "nexus-bff-test")
                        .queryParam("redirect_uri",
                                "http://127.0.0.1:8081/login/oauth2/code/nexus")
                        .queryParam("scope", "nexus.api")
                        .queryParam("state", "test-state")
                        .queryParam("code_challenge", challenge)
                        .queryParam("code_challenge_method", "S256"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string(
                        "Location", containsString("code=")
                ));
    }

    @Test
    void shouldExchangeCodeWithCorrectVerifier() throws Exception {
        String verifier = "a".repeat(43);
        String code = createAuthorizationCode(verifier);

        mvc.perform(post("/oauth2/token")
                        .with(httpBasic("nexus-bff-test", "test-only-secret"))
                        .param("grant_type", "authorization_code")
                        .param("code", code)
                        .param("redirect_uri",
                                "http://127.0.0.1:8081/login/oauth2/code/nexus")
                        .param("code_verifier", verifier))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").isNotEmpty());
    }

    @Test
    void shouldRejectIncorrectVerifier() throws Exception {
        String code = createAuthorizationCode("a".repeat(43));

        mvc.perform(post("/oauth2/token")
                        .with(httpBasic("nexus-bff-test", "test-only-secret"))
                        .param("grant_type", "authorization_code")
                        .param("code", code)
                        .param("redirect_uri",
                                "http://127.0.0.1:8081/login/oauth2/code/nexus")
                        .param("code_verifier", "b".repeat(43)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("invalid_grant"));
    }
}