package com.razamwende.springbootllmrelay.model;

import java.time.Instant;

public record Interaction(
        String id,
        String prompt,
        String response,
        String model,
        long durationMs,
        Instant timestamp
) {}
