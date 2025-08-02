package com.deliverytech.delivery_api.dto.auth;

import com.deliverytech.delivery_api.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor // <-- ESSA ANOTAÇÃO É CRUCIAL
@AllArgsConstructor
public class UserResponseDTO {
    private Long id;
    private String nome;
    private String email;
    private Role role;
    private boolean ativo;
    private LocalDateTime dataCriacao;
    private Long restauranteId;
}