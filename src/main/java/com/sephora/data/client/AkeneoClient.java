package com.sephora.data.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sephora.data.model.Product;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class AkeneoClient {

    private static final Logger LOG = Logger.getLogger(AkeneoClient.class.getName());

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String baseUrl;
    private final String clientId;
    private final String secret;
    private String token;

    public AkeneoClient(String baseUrl, String clientId, String secret) {
        this.baseUrl = baseUrl;
        this.clientId = clientId;
        this.secret = secret;
    }

    // Step 1: get a Bearer token
    public void authenticate() throws IOException, InterruptedException {
        String body = mapper.writeValueAsString(Map.of("client_id", clientId, "secret", secret));
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/auth/token"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        checkStatus(response.statusCode(), "/auth/token");

        JsonNode json = mapper.readTree(response.body());
        String newToken = json.path("access_token").asText("");
        if (newToken.isEmpty()) {
            throw new IOException("Réponse d'authentification sans access_token");
        }
        token = newToken;
        LOG.info("Authentification réussie");
    }

    // Steps 2 and 3: loop over pages until one is empty, accumulating the products
    public List<Product> fetchAllProducts(int limit) throws IOException, InterruptedException {
        if (token == null) {
            authenticate();
        }
        List<Product> all = new ArrayList<>();
        for (int page = 1; ; page++) {
            List<Product> batch = fetchPage(page, limit);
            if (batch.isEmpty()) {
                break;
            }
            all.addAll(batch);
            LOG.info("Page " + page + " : " + batch.size() + " produits");
        }
        return all;
    }

    private List<Product> fetchPage(int page, int limit) throws IOException, InterruptedException {
        String path = "/api/products?page=" + page + "&limit=" + limit;
        HttpResponse<String> response = get(path);

        // Expired token: authenticate again once, then retry the same page
        if (response.statusCode() == 401) {
            LOG.warning("Token expiré (401) : nouvelle authentification");
            authenticate();
            response = get(path);
        }

        checkStatus(response.statusCode(), path);
        // Malformed JSON throws JsonProcessingException, which is an IOException
        return mapper.readValue(response.body(), new TypeReference<List<Product>>() {});
    }

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .header("Authorization", "Bearer " + token)
                .GET()
                .build();
        return http.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private void checkStatus(int status, String path) throws ApiException {
        if (status < 200 || status >= 300) {
            throw new ApiException(status, "Erreur HTTP " + status + " sur " + path);
        }
    }
}