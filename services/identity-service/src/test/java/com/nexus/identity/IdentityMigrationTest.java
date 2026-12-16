package com.nexus.identity;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import java.util.UUID;
import java.util.Locale;
import org.springframework.dao.DuplicateKeyException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(properties = "spring.datasource.password=test")
class IdentityMigrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:18.7");

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void shouldApplyInitialMigration() {
        Integer migrations = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM flyway_schema_history
                WHERE version = '1' AND success = true
                """,
                Integer.class
        );

        assertThat(migrations).isEqualTo(1);
    }

    @Test
    void shouldCreateUsersTable() {
        Integer tables = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM information_schema.tables
                WHERE table_schema = 'public'
                  AND table_name = 'users'
                """,
                Integer.class
        );

        assertThat(tables).isEqualTo(1);
    }

    @Test
    void shouldRejectEquivalentEmails() {
        UUID id = UUID.randomUUID();
        String email = "alex-" + id + "@example.com";

        String insert = """
            INSERT INTO users (id, email, first_name, last_name)
            VALUES (?, ?, ?, ?)
            """;

        jdbcTemplate.update(insert, id, email, "Alex", "Garcia");

        try {
            assertThatThrownBy(() ->
                    jdbcTemplate.update(
                            insert,
                            UUID.randomUUID(),
                            "  " + email.toUpperCase(Locale.ROOT) + "  ",
                            "Alex",
                            "Garcia"
                    )
            ).isInstanceOf(DuplicateKeyException.class);
        } finally {
            jdbcTemplate.update("DELETE FROM users WHERE id = ?", id);
        }
    }
}