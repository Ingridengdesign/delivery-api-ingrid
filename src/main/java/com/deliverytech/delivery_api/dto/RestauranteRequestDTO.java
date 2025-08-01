package com.deliverytech.delivery_api.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

import com.deliverytech.delivery_api.validation.anotations.ValidCEP;
import com.deliverytech.delivery_api.validation.anotations.ValidCategoria;
import com.deliverytech.delivery_api.validation.anotations.ValidHorarioFuncionamento;
import com.deliverytech.delivery_api.validation.anotations.ValidTelefone;

@Data
public class RestauranteRequestDTO {

    @NotBlank(message = "O nome é obrigatório")
    @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres")
    private String nome;
    
    @ValidCategoria(message = "Categoria inválida")
    private String categoria;

    @ValidTelefone(message = "O formato do telefone é inválido")
    private String telefone;

    @NotNull(message = "A taxa de entrega é obrigatória")
    @PositiveOrZero(message = "A taxa de entrega deve ser um valor positivo ou zero")
    private BigDecimal taxaEntrega;

    @NotNull(message = "O tempo de entrega é obrigatório")
    @Min(value = 10, message = "O tempo de entrega mínimo é de 10 minutos")
    @Max(value = 120, message = "O tempo de entrega máximo é de 120 minutos")
    private Integer tempoDeEntregaEmMinutos;
    
    @NotBlank(message = "O endereço é obrigatório")
    private String endereco;

    @NotBlank(message = "O CEP é obrigatório")
    @ValidCEP 
    private String cep;

    @NotBlank(message = "O horário de funcionamento é obrigatório")
    @ValidHorarioFuncionamento(message = "Formato do horário de funcionamento inválido. Use HH:MM-HH:MM")
    private String horarioFuncionamento;
}