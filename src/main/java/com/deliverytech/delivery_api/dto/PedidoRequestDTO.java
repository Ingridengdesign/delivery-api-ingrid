package com.deliverytech.delivery_api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class PedidoRequestDTO {

    @NotNull(message = "O ID do cliente é obrigatório.")
    private Long clienteId;

    @NotNull(message = "O ID do restaurante é obrigatório.")
    private Long restauranteId;

    private String enderecoEntrega;

    private String observacoes;

    @NotEmpty(message = "A lista de itens não pode estar vazia.")
    @Valid
    private List<ItemPedidoRequestDTO> itens;
}