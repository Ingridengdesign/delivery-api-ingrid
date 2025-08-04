package com.deliverytech.delivery_api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RestauranteResponseDTO {
    private Long id;
    private String nome;
    private String categoria;
    private boolean ativo;
    private BigDecimal taxaEntrega;
    private BigDecimal avaliacao;
}