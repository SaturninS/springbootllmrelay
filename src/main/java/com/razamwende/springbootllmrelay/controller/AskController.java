package com.razamwende.springbootllmrelay.controller;

import com.razamwende.springbootllmrelay.client.LlmClient;
import com.razamwende.springbootllmrelay.model.AskRequest;
import com.razamwende.springbootllmrelay.model.AskResponse;
import com.razamwende.springbootllmrelay.model.Interaction;
import com.razamwende.springbootllmrelay.service.AskService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Validated
public class AskController {

    private final AskService askService;
    private final LlmClient llmClient;

    public AskController(AskService askService, LlmClient llmClient) {
        this.askService = askService;
        this.llmClient = llmClient;
    }

    @PostMapping("/ask")
    public ResponseEntity<AskResponse> ask(@Valid @RequestBody AskRequest request) {
        return ResponseEntity.ok(askService.ask(request));
    }

    @GetMapping("/history")
    public ResponseEntity<HistoryResponse> history(
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit) {
        List<Interaction> items = askService.getHistory(limit);
        return ResponseEntity.ok(new HistoryResponse(items.size(), items));
    }

    @GetMapping("/health")
    public ResponseEntity<HealthResponse> health() {
        boolean llmUp = llmClient.isAvailable();
        return ResponseEntity.ok(new HealthResponse("UP", llmUp ? "UP" : "DOWN", llmClient.getProviderName()));
    }

    private record HistoryResponse(int total, List<Interaction> items) {}
    private record HealthResponse(String api, String llm, String provider) {}
}
