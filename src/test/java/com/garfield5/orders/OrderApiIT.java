package com.garfield5.orders;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(OrderApiIT.PostgresConfiguration.class)
class OrderApiIT {
    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void createsPersistsAndRetrievesAnOrder() throws Exception {
        var created = post("""
                {"productCode":"SKU-INTEGRATION","quantity":7}
                """);

        assertEquals(201, created.statusCode());
        var body = JsonPath.parse(created.body());
        Number id = body.read("$.id");
        assertEquals("SKU-INTEGRATION", body.read("$.productCode"));
        assertEquals(7, body.<Integer>read("$.quantity"));
        String location = created.headers().firstValue("Location").orElseThrow();
        assertEquals("/orders/" + id, location);

        var row = jdbc.queryForMap(
                "select product_code, quantity from supplier_orders where id = ?", id.longValue());
        assertEquals("SKU-INTEGRATION", row.get("product_code"));
        assertEquals(7, row.get("quantity"));

        var fetched = get(location);
        assertEquals(200, fetched.statusCode());
        assertEquals(body.<Object>json(), JsonPath.parse(fetched.body()).<Object>json());
    }

    @Test
    void returnsNotFoundForAnUnknownOrder() throws Exception {
        var response = get("/orders/9223372036854775807");

        assertEquals(404, response.statusCode());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"productCode\":\"SKU-INVALID\",\"quantity\":0}",
            "{\"productCode\":\"SKU-INVALID\",\"quantity\":-1}",
            "{\"productCode\":\"SKU-INVALID\",\"quantity\":1.5}",
            "{\"productCode\":\"SKU-INVALID\",\"quantity\":null}",
            "{\"productCode\":\"   \",\"quantity\":1}"
    })
    void rejectsInvalidOrdersWithoutWritingARow(String body) throws Exception {
        Long before = orderCount();

        assertEquals(400, post(body).statusCode());
        assertEquals(before, orderCount());
    }

    @Test
    void rejectsProductCodeContainingNulWithoutWritingARow() throws Exception {
        Long before = orderCount();
        var response = post("""
                {"productCode":"ABC\\u0000DEF","quantity":1}
                """);
        Long after = orderCount();

        assertAll(
                () -> assertEquals(400, response.statusCode(), response.body()),
                () -> assertEquals(before, after, "Order count must stay unchanged"));
    }

    private Long orderCount() {
        return jdbc.queryForObject("select count(*) from supplier_orders", Long.class);
    }

    private HttpResponse<String> post(String body) throws IOException, InterruptedException {
        return send(HttpRequest.newBuilder(uri("/orders"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build());
    }

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        return send(HttpRequest.newBuilder(uri(path)).GET().build());
    }

    private HttpResponse<String> send(HttpRequest request) throws IOException, InterruptedException {
        try (var client = HttpClient.newHttpClient()) {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        }
    }

    private URI uri(String path) {
        return URI.create("http://127.0.0.1:" + port + path);
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class PostgresConfiguration {
        @Bean
        @ServiceConnection
        PostgreSQLContainer postgres() {
            return new PostgreSQLContainer("postgres:17-alpine");
        }
    }
}
