package com.deliverytech.delivery_api.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProdutoResponseDTO {
    @Schema(description = "ID do produto", example = "1")
    private Long id;

    @Schema(description = "Nome do produto", example = "Pizza Margherita")
    private String nome;

    @Schema(description = "Descrição do produto", example = "Deliciosa pizza com molho de tomate, queijo e manjericão")
    private String descricao;

    @Schema(description = "Preço do produto", example = "29.90")
    private BigDecimal preco;

    @Schema(description = "Categoria do produto", example = "Pizzas")
    private String categoria;

    
    @Schema(description = "Disponibilidade do produto", example = "true")
    private Boolean disponivel;

}
