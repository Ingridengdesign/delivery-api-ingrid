package com.deliverytech.delivery_api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RestauranteResponseDTO {
    @Schema(description = "ID do restaurante", example = "1")
    private Long id;
    
    @Schema(description = "Nome do restaurante", example = "Restaurante Exemplo")
    private String nome;

    @Schema(description = "Descrição do restaurante", example = "Italiana")
    private String categoria;

    @Schema(description = "Endereço do restaurante", example = "Rua Exemplo, 123, São Paulo, SP")
    private String endereco;

    @Schema(description = "Telefone do restaurante", example = "(11) 91234-5678")
    private String telefone;

    @Schema(description = "Taxa de entrega do restaurante", example = "5.00")
    private BigDecimal taxaEntrega;

    @Schema(description = "Avaliação do restaurante", example = "4.5")
    private BigDecimal avaliacao;

    @Schema(description = "Status do restaurante", example = "true")
    private Boolean ativo;

}
