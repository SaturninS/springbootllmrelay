package com.razamwende.springbootllmrelay.client;

import com.razamwende.springbootllmrelay.config.LlmProperties;
import com.razamwende.springbootllmrelay.exception.LlmUnavailableException;
import org.springframework.http.MediaType;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

public class OpenAiClient implements LlmClient {

    private final RestClient restClient;
    private final LlmProperties props;

    public OpenAiClient(LlmProperties props) {
        this.props = props;
        this.restClient = RestClient.builder()
                .baseUrl(props.getOpenai().getBaseUrl())
                .defaultHeader("Authorization", "Bearer " + props.getOpenai().getApiKey())
                .build();
    }

    @Override
    public String ask(String prompt, String model, double temperature) {
        try {
            var messages = List.of(Map.of("role", "user", "content", prompt));
            var request = new ChatRequest(model, messages, temperature);
            var response = restClient.post()
                    .uri("/v1/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(ChatResponse.class);
            if (response == null || response.choices().isEmpty()) return "";
            return response.choices().getFirst().message().content();
        } catch (ResourceAccessException e) {
            throw new LlmUnavailableException("OpenAI provider injoignable : " + e.getMessage());
        }
    }

    @Override
    public boolean isAvailable() {
        return props.getOpenai().getApiKey() != null && !props.getOpenai().getApiKey().isBlank();
    }

    @Override
    public String getProviderName() {
        return "openai";
    }

    private record ChatRequest(String model, List<Map<String, String>> messages, double temperature) {}
    private record ChatResponse(List<Choice> choices) {
        private record Choice(Message message) {}
        private record Message(String role, String content) {}
    }
}
