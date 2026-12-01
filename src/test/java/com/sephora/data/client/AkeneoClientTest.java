package com.sephora.data.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sephora.data.model.Product;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class AkeneoClientTest {

    private HttpServer server;

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    // Starts a local mock on a free port and returns its base URL
    private String start(HttpHandler auth, HttpHandler products) throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/auth/token", auth);
        server.createContext("/api/products", products);
        server.start();
        return "http://localhost:" + server.getAddress().getPort();
    }

    private static void reply(HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String queryParam(URI uri, String name) {
        for (String pair : uri.getQuery().split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv[0].equals(name)) {
                return kv[1];
            }
        }
        return "";
    }

    private static String product(int id) {
        return "{\"id\":" + id + ",\"nom\":\"P" + id + "\",\"brand_id\":3,"
                + "\"categorie\":\"Soin\",\"sous_categorie\":\"Visage\",\"prix\":10.0,"
                + "\"date_lancement\":\"2023-01-01\",\"is_vegan\":false,\"is_bio\":false}";
    }

    @Test
    void shouldAccumulatePagesUntilEmptyPage() throws Exception {
        String base = start(
                ex -> reply(ex, 200, "{\"access_token\":\"tok\"}"),
                ex -> {
                    if (!"Bearer tok".equals(ex.getRequestHeaders().getFirst("Authorization"))) {
                        reply(ex, 401, "{}");
                        return;
                    }
                    switch (queryParam(ex.getRequestURI(), "page")) {
                        case "1": reply(ex, 200, "[" + product(1) + "," + product(2) + "]"); break;
                        case "2": reply(ex, 200, "[" + product(3) + "]"); break;
                        default:  reply(ex, 200, "[]");
                    }
                });

        List<Product> products = new AkeneoClient(base, "xxx", "yyy").fetchAllProducts(2);

        assertEquals(3, products.size());
        assertEquals("P3", products.get(2).getNom());
    }

    @Test
    void shouldRenewExpiredTokenOnce() throws Exception {
        AtomicInteger authCalls = new AtomicInteger();
        String base = start(
                ex -> {
                    // First token is already expired; the second one is valid
                    String token = authCalls.incrementAndGet() == 1 ? "tok-old" : "tok-new";
                    reply(ex, 200, "{\"access_token\":\"" + token + "\"}");
                },
                ex -> {
                    if (!"Bearer tok-new".equals(ex.getRequestHeaders().getFirst("Authorization"))) {
                        reply(ex, 401, "{\"message\":\"Token expired\"}");
                        return;
                    }
                    String page = queryParam(ex.getRequestURI(), "page");
                    reply(ex, 200, "1".equals(page) ? "[" + product(1) + "]" : "[]");
                });

        List<Product> products = new AkeneoClient(base, "xxx", "yyy").fetchAllProducts(50);

        assertEquals(1, products.size());
        assertEquals(2, authCalls.get()); // authenticated once, then renewed once
    }

    @Test
    void shouldThrowApiExceptionOn404() throws Exception {
        String base = start(
                ex -> reply(ex, 200, "{\"access_token\":\"tok\"}"),
                ex -> reply(ex, 404, "{\"message\":\"Not found\"}"));
        AkeneoClient client = new AkeneoClient(base, "xxx", "yyy");

        ApiException e = assertThrows(ApiException.class, () -> client.fetchAllProducts(50));

        assertEquals(404, e.getStatus());
    }

    @Test
    void shouldFailOnMalformedJson() throws Exception {
        String base = start(
                ex -> reply(ex, 200, "{\"access_token\":\"tok\"}"),
                ex -> reply(ex, 200, "[{\"id\": 1, "));  // truncated JSON
        AkeneoClient client = new AkeneoClient(base, "xxx", "yyy");

        assertThrows(JsonProcessingException.class, () -> client.fetchAllProducts(50));
    }
}