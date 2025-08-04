package com.deliverytech.delivery_api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PedidoRequestDTO {
    private Long clienteId;
    private Long restauranteId;
    private String enderecoEntrega;
    private String observacoes;
    private List<ItemPedidoRequestDTO> itens;
}