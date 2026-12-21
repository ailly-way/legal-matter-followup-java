package com.example.legaltech;

public record ServiceConfig(String apiKey, String baseUrl) {
    public static ServiceConfig fromEnvironment() {
        return new ServiceConfig(System.getenv("INFRAI_API_KEY"), "https://api.infrai.cc/v1");
    }
}
