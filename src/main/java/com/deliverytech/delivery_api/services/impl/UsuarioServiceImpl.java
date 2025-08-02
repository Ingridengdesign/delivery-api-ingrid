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
        // 1. Valida se o e-mail já existe
        if (usuarioRepository.findByEmail(dto.email()).isPresent()) {
            throw new ConflictException("Este e-mail já está em uso.");
        }

        // 2. Cria a entidade Usuario
        Usuario novoUsuario = new Usuario();
        novoUsuario.setNome(dto.nome());
        novoUsuario.setEmail(dto.email());
        novoUsuario.setSenha(passwordEncoder.encode(dto.senha()));
        novoUsuario.setRole(dto.role());
        // Os valores padrão (ativo=true, dataCriacao=now()) já são definidos na entidade

        // 3. Lógica condicional para restauranteId
        if (dto.role() == Role.RESTAURANTE) {
            if (dto.restauranteId() == null) {
                // Lança um erro de regra de negócio
                throw new BusinessException("O ID do restaurante é obrigatório para usuários do tipo RESTAURANTE.");
            }
            // Aqui você poderia adicionar uma verificação se o restaurante existe
            novoUsuario.setRestauranteId(dto.restauranteId());
        }

        // 4. Salva o novo usuário no banco
        Usuario usuarioSalvo = usuarioRepository.save(novoUsuario);

        // 5. Mapeia a entidade salva para o DTO de resposta e retorna
        return this.modelMapper.map(usuarioSalvo, UserResponseDTO.class);
    }
}