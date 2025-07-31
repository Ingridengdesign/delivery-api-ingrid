package com.deliverytech.delivery_api.dto;

import com.deliverytech.delivery_api.enums.StatusPedido;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateStatusDTO {
    
    @NotNull(message = "O novo status não pode ser nulo.")
    private StatusPedido status;
}