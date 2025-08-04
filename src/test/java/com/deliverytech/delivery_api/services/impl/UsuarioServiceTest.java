package com.deliverytech.delivery_api.services.impl;

import com.deliverytech.delivery_api.dto.auth.RegisterRequestDTO;
import com.deliverytech.delivery_api.entity.Usuario;
import com.deliverytech.delivery_api.enums.Role;
import com.deliverytech.delivery_api.exception.ConflictException;
import com.deliverytech.delivery_api.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private ModelMapper modelMapper;
    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    @Test
    @DisplayName("Deve registrar um novo usuário com sucesso")
    void deveRegistrarUsuarioComSucesso() {
        // Arrange
        RegisterRequestDTO dto = new RegisterRequestDTO("João", "joao@email.com", "123456", Role.CLIENTE, null);
        when(usuarioRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("senha_criptografada");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        usuarioService.registrar(dto);

        // Assert
        verify(usuarioRepository, times(1)).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Deve lançar ConflictException ao registrar e-mail duplicado")
    void deveLancarExcecao_quandoEmailDuplicado() {
        // Arrange
        RegisterRequestDTO dto = new RegisterRequestDTO("Maria", "maria@email.com", "123456", Role.CLIENTE, null);
        when(usuarioRepository.findByEmail("maria@email.com")).thenReturn(Optional.of(new Usuario()));

        // Act & Assert
        assertThrows(ConflictException.class, () -> {
            usuarioService.registrar(dto);
        });
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }
}