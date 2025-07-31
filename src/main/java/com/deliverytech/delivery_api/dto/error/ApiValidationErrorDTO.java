package com.deliverytech.delivery_api.dto.error;

import java.time.LocalDateTime;
import java.util.List;

public record ApiValidationErrorDTO(
        LocalDateTime timestamp,
        Integer status,
        String error,
        String message,
        String path,
        List<ApiFieldError> fieldErrors 
) {}

record ApiFieldError(String field, String message) {}