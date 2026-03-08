package com.razamwende.springbootllmrelay.model;

import java.time.Instant;

public record AskResponse(
        String id,
        String prompt,
        String response,
        String model,
        long durationMs,
        Instant timestamp
) {}
