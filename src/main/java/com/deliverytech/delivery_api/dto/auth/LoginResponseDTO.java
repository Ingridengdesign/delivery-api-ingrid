package com.deliverytech.delivery_api.dto.auth;

// Usar um 'record' cria automaticamente o construtor (String, UserResponseDTO) que precisamos.
public record LoginResponseDTO(
    String token,
    UserResponseDTO user
) {}