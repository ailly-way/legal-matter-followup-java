package com.example.legaltech;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class InfraiClient {
    private final String baseUrl;
    private final String key;
    private final HttpClient http;

    public InfraiClient(ServiceConfig config) {
        String key = config.apiKey();
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("INFRAI_API_KEY is required");
        }
        this.key = key;
        this.baseUrl = config.baseUrl();
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    public String configureAutorecharge(double triggerBalance, double rechargeAmount, String idempotencyKey)
            throws IOException, InterruptedException {
        String body = "{\"trigger_balance\":" + triggerBalance + ",\"recharge_amount\":"
                + rechargeAmount + ",\"idempotency_key\":\"" + escape(idempotencyKey) + "\"}";
        return put("/account/autorecharge/configure", body);
    }

    public String balance() throws IOException, InterruptedException {
        return get("/account/balance");
    }

    public String sendEmail(String to, String subject, String body) throws IOException, InterruptedException {
        String payload = "{\"to\":\"" + escape(to) + "\",\"subject\":\"" + escape(subject)
                + "\",\"body\":\"" + escape(body) + "\"}";
        return post("/email/send", payload);
    }

    private String get(String path) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(20)).header("Authorization", "Bearer " + key)
                .header("Accept", "application/json").method("GET", HttpRequest.BodyPublishers.noBody()).build();
        return execute(request);
    }

    private String post(String path, String body) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(20)).header("Authorization", "Bearer " + key)
                .header("Content-Type", "application/json")
                .method("POST", HttpRequest.BodyPublishers.ofString(body)).build();
        return execute(request);
    }

    private String put(String path, String body) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(20)).header("Authorization", "Bearer " + key)
                .header("Content-Type", "application/json")
                .method("PUT", HttpRequest.BodyPublishers.ofString(body)).build();
        return execute(request);
    }

    private String execute(HttpRequest request) throws IOException, InterruptedException {
        for (int attempt = 0; attempt < 3; attempt++) {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            boolean ok = envelope.contains("\"ok\":true");
            if (response.statusCode() == 429) {
                long wait = response.headers().firstValueAsLong("Retry-After").orElse(1L << attempt);
                Thread.sleep(Math.min(wait, 8) * 1000L);
                continue;
            }
            if (!ok) {
                throw new IOException("Infrai request rejected: " + envelope);
            }
            return envelope;
        }
        throw new IOException("Infrai request did not complete");
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
}
