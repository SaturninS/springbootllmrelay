package com.razamwende.springbootllmrelay.service;

import com.razamwende.springbootllmrelay.client.LlmClient;
import com.razamwende.springbootllmrelay.config.LlmProperties;
import com.razamwende.springbootllmrelay.model.AskRequest;
import com.razamwende.springbootllmrelay.model.AskResponse;
import com.razamwende.springbootllmrelay.model.Interaction;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Deque;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedDeque;

@Service
public class AskService {

    private static final int MAX_HISTORY = 100;

    private final LlmClient llmClient;
    private final LlmProperties props;
    private final Deque<Interaction> history = new ConcurrentLinkedDeque<>();

    public AskService(LlmClient llmClient, LlmProperties props) {
        this.llmClient = llmClient;
        this.props = props;
    }

    public AskResponse ask(AskRequest request) {
        String model = request.model() != null ? request.model() : props.getDefaultModel();
        double temperature = request.temperature() != null ? request.temperature() : props.getDefaultTemperature();

        long start = System.currentTimeMillis();
        String response = llmClient.ask(request.prompt(), model, temperature);
        long durationMs = System.currentTimeMillis() - start;

        String id = UUID.randomUUID().toString();
        Instant timestamp = Instant.now();

        history.addFirst(new Interaction(id, request.prompt(), response, model, durationMs, timestamp));
        if (history.size() > MAX_HISTORY) {
            history.removeLast();
        }

        return new AskResponse(id, request.prompt(), response, model, durationMs, timestamp);
    }

    public List<Interaction> getHistory(int limit) {
        return history.stream().limit(limit).toList();
    }
}
