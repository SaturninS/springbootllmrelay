package com.razamwende.springbootllmrelay.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

public record AskRequest(
        @NotBlank(message = "Le prompt ne peut pas être vide") String prompt,
        String model,
        @DecimalMin(value = "0.0", message = "La température doit être >= 0.0")
        @DecimalMax(value = "2.0", message = "La température doit être <= 2.0")
        Double temperature
) {}
