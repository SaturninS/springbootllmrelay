package com.razamwende.springbootllmrelay.client;

import com.razamwende.springbootllmrelay.config.LlmProperties;
import com.razamwende.springbootllmrelay.exception.LlmUnavailableException;
import org.springframework.http.MediaType;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.Map;

public class OllamaClient implements LlmClient {

    private final RestClient restClient;

    public OllamaClient(LlmProperties props) {
        this.restClient = RestClient.builder()
                .baseUrl(props.getBaseUrl())
                .build();
    }

    @Override
    public String ask(String prompt, String model, double temperature) {
        try {
            var request = new GenerateRequest(model, prompt, false, Map.of("temperature", temperature));
            var response = restClient.post()
                    .uri("/api/generate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(GenerateResponse.class);
            return response != null ? response.response() : "";
        } catch (ResourceAccessException e) {
            throw new LlmUnavailableException("Ollama provider injoignable : " + e.getMessage());
        }
    }

    @Override
    public boolean isAvailable() {
        try {
            restClient.get().uri("/").retrieve().toBodilessEntity();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String getProviderName() {
        return "ollama";
    }

    private record GenerateRequest(String model, String prompt, boolean stream, Map<String, Object> options) {}
    private record GenerateResponse(String model, String response, boolean done) {}
}
