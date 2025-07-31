package com.deliverytech.delivery_api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.deliverytech.delivery_api.entity.Cliente;
import com.deliverytech.delivery_api.entity.Restaurante;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class PedidoResponseDTO {

    @Schema(description = "ID do pedido", example = "1")
    private Long id;
    @Schema(description = "Número do pedido", example = "123456")
    private String numeroPedido;

    @Schema(description = "Data e hora do pedido", example = "2023-10-01T12:00:00")
    private LocalDateTime dataPedido;

    @Schema(description = "status do pedido", example = "PENDENTE")
    private String status;

    @Schema(description = "Valor total do pedido", example = "99.90")
    private BigDecimal valorTotal;
    
    @Schema(description = "Observações do pedido", example = "Entregar sem cebola")
    private String observacoes;

    @Schema(description = "Cliente do pedido")
    private Cliente cliente;

    @Schema(description = "Restaurante do pedido")
    private Restaurante restaurante;

    @Schema(description = "Endereço de entrega do pedido", example = "Rua Exemplo, 123, São Paulo, SP")
    private String enderecoEntrega;

    @Schema(description = "Taxa de entrega do pedido", example = "5.00")
    private BigDecimal taxaEntrega;
    
    List<ItemPedidoRequestDTO> itens;

}