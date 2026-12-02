package com.albedo.backend;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.net.URI;
import java.util.Locale;

public abstract class IsolatedPostgresTest {

    @DynamicPropertySource
    protected static void configureIsolatedDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", IsolatedPostgresTest::testDatabaseUrl);
        registry.add("spring.datasource.username", () -> environmentOrDefault(
                "ALBEDO_TEST_DB_USERNAME", "postgres"));
        registry.add("spring.datasource.password", () -> environmentOrDefault(
                "ALBEDO_TEST_DB_PASSWORD", ""));
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.jpa.show-sql", () -> "false");
    }

    private static String testDatabaseUrl() {
        String url = System.getenv("ALBEDO_TEST_DB_URL");
        if (url == null || url.isBlank()) {
            throw new IllegalStateException(
                    "Define ALBEDO_TEST_DB_URL con una base PostgreSQL desechable llamada albedo_test."
            );
        }

        if (!url.startsWith("jdbc:postgresql://")) {
            throw new IllegalStateException(
                    "ALBEDO_TEST_DB_URL debe ser PostgreSQL y apuntar a una base aislada albedo_test."
            );
        }

        try {
            URI uri = URI.create(url.substring("jdbc:".length()));
            String database = uri.getPath() == null ? "" : uri.getPath().replaceFirst("^/", "");
            if (!"albedo_test".equals(database.toLowerCase(Locale.ROOT))) {
                throw new IllegalStateException(
                        "Las pruebas requieren una base aislada llamada albedo_test; la URL no se muestra."
                );
            }
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(
                    "ALBEDO_TEST_DB_URL no es una URL PostgreSQL válida; la URL no se muestra."
            );
        }
        return url;
    }

    private static String environmentOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null ? defaultValue : value;
    }
}
