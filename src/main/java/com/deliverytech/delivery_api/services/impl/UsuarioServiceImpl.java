package com.deliverytech.delivery_api.services.impl;

import com.deliverytech.delivery_api.dto.auth.RegisterRequestDTO;
import com.deliverytech.delivery_api.dto.auth.UserResponseDTO;
import com.deliverytech.delivery_api.entity.Usuario;
import com.deliverytech.delivery_api.enums.Role;
import com.deliverytech.delivery_api.exception.BusinessException;
import com.deliverytech.delivery_api.exception.ConflictException;
import com.deliverytech.delivery_api.repository.UsuarioRepository;
import com.deliverytech.delivery_api.services.UsuarioService;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service // <-- ANOTAÇÃO @Service ESTAVA FALTANDO
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, ModelMapper modelMapper) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.modelMapper = modelMapper;
    }


    @Override
    public UserResponseDTO registrar(RegisterRequestDTO dto) {

       if (dto == null || dto.getEmail() == null || dto.getEmail().isBlank()) {
        throw new BusinessException("Dados de registro inválidos.");
       }

        if (usuarioRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new ConflictException("Este e-mail já está em uso.");
        }

        Usuario novoUsuario = new Usuario();
        novoUsuario.setNome(dto.getNome());
        novoUsuario.setEmail(dto.getEmail());
        novoUsuario.setSenha(passwordEncoder.encode(dto.getSenha()));
        novoUsuario.setRole(dto.getRole());

        if (dto.getRole() == Role.RESTAURANTE) {
            if (dto.getRestauranteId() == null) {
                throw new BusinessException("O ID do restaurante é obrigatório para usuários do tipo RESTAURANTE.");
            }
            novoUsuario.setRestauranteId(dto.getRestauranteId());
        }

        Usuario usuarioSalvo = usuarioRepository.save(novoUsuario);


        return this.modelMapper.map(usuarioSalvo, UserResponseDTO.class);
    }
}