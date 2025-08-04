package com.deliverytech.delivery_api.dto.error; // Use o mesmo pacote dos seus outros DTOs

public record ApiFieldError(
    String field,
    String message
) {}