package com.deliverytech.delivery_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class ClienteResponseDTO {

    @Schema(description = "ID do cliente", example = "1")
    private Long id;

    @Schema(description = "Nome do cliente", example = "João da Silva")
    private String nome;
    @Schema(description = "Email do cliente", example = "email@email.com")
    private String email;


    @Schema(description = "Telefone do cliente", example = "(11) 91234-5678")
    private String telefone;

    @Schema(description = "Endereço do cliente", example = "Rua Exemplo, 123, São Paulo, SP")
    private String endereco;

    @Schema(description = "Status do cliente", example = "true")
    private boolean ativo;
}