package com.deliverytech.delivery_api.services;

import org.springframework.stereotype.Service;

import com.deliverytech.delivery_api.dto.auth.RegisterRequestDTO;
import com.deliverytech.delivery_api.dto.auth.UserResponseDTO;

@Service
public interface UsuarioService {
    UserResponseDTO registrar(RegisterRequestDTO dto);
}