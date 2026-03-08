package com.razamwende.springbootllmrelay.client;

public interface LlmClient {
    String ask(String prompt, String model, double temperature);
    boolean isAvailable();
    String getProviderName();
}
