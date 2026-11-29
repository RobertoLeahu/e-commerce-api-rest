package com.api.auth.dto;

public record RegisterResponseDTO(
        String mensaje,
        String activationToken
) {}
