package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.dto.auth.LoginRequestDTO;
import com.deliverytech.delivery_api.dto.auth.RegisterRequestDTO;
import com.deliverytech.delivery_api.dto.auth.UserResponseDTO;
import com.deliverytech.delivery_api.entity.Usuario;
import com.deliverytech.delivery_api.enums.Role;
import com.deliverytech.delivery_api.security.JwtUtil;
import com.deliverytech.delivery_api.services.UsuarioService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private JwtUtil jwtUtil;

    private RegisterRequestDTO registerRequestDTO;
    private UserResponseDTO userResponseDTO;
    private LoginRequestDTO loginRequestDTO;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        registerRequestDTO = new RegisterRequestDTO();
        registerRequestDTO.setNome("Test User");
        registerRequestDTO.setEmail("test@example.com");
        registerRequestDTO.setSenha("password123");

        userResponseDTO = new UserResponseDTO();
        userResponseDTO.setId(1L);
        userResponseDTO.setNome("Test User");
        userResponseDTO.setEmail("test@example.com");
        userResponseDTO.setRole(Role.CLIENTE);

        loginRequestDTO = new LoginRequestDTO("test@example.com", "password123");

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Test User");
        usuario.setEmail("test@example.com");
        usuario.setSenha("encodedPassword"); // In a real scenario, this would be encoded
        usuario.setRole(Role.CLIENTE);
    }



    @Test
    @DisplayName("Deve registrar um novo usuário com sucesso e retornar 201")
    void register_ComDadosValidos_DeveRetornar201() throws Exception {
        // Arrange
        RegisterRequestDTO dto = new RegisterRequestDTO();
        dto.setNome("Nome Válido");
        dto.setEmail("email.valido@teste.com");
        dto.setSenha("senhaValida123");
        dto.setRole(Role.CLIENTE);

        // --- CORREÇÃO APLICADA AQUI ---
        // Criamos o DTO de resposta usando o construtor vazio e setters
        UserResponseDTO mockResponse = new UserResponseDTO();
        mockResponse.setId(1L);
        mockResponse.setNome(dto.getNome());
        mockResponse.setEmail(dto.getEmail());
        mockResponse.setRole(dto.getRole());
        // --------------------------------

        // Ensinamos o mock a retornar o objeto que acabamos de criar
        when(usuarioService.registrar(any(RegisterRequestDTO.class)))
            .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("POST /register - Falha: Deve retornar 400 Bad Request para dados inválidos")
    void register_ComDadosInvalidos_DeveRetornar400() throws Exception {

        RegisterRequestDTO invalidDto = new RegisterRequestDTO();
        invalidDto.setNome(""); // Nome inválido
        invalidDto.setEmail("email.valido@teste.com");
        invalidDto.setSenha("senhaValida123");
        invalidDto.setRole(Role.CLIENTE);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))

                .andExpect(status().isBadRequest())
    
                .andExpect(jsonPath("$.fieldErrors").exists())

                .andExpect(jsonPath("$.fieldErrors[0].field", is("nome")));
    }

    @Test
    @DisplayName("POST /login - Sucesso: Deve autenticar e retornar 200 OK com token JWT")
    void login_ComCredenciaisValidas_DeveRetornar200ComToken() throws Exception {
        // Arrange
        Authentication authentication = new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
        when(jwtUtil.generateToken(any(Usuario.class))).thenReturn("dummy.jwt.token");

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", is("dummy.jwt.token")))
                .andExpect(jsonPath("$.user.id", is(1)))
                .andExpect(jsonPath("$.user.nome", is("Test User")))
                .andExpect(jsonPath("$.user.email", is("test@example.com")));
    }

    @Test
    @DisplayName("POST /login - Falha: Deve retornar 401 Unauthorized para credenciais inválidas")
    void login_ComCredenciaisInvalidas_DeveRetornar401() throws Exception {
        // Arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Credenciais inválidas"));

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequestDTO)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /me - Sucesso: Deve retornar 200 OK com detalhes do usuário autenticado")
    void getMe_QuandoAutenticado_DeveRetornar200ComDetalhesDoUsuario() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/auth/me")
                        .with(user(usuario))) // Simula um usuário autenticado com o principal sendo o objeto 'usuario'
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.nome", is("Test User")))
                .andExpect(jsonPath("$.email", is("test@example.com")))
                .andExpect(jsonPath("$.role", is("CLIENTE")));
    }

      @Test
    @DisplayName("GET /me - Falha: Deve retornar 401 Unauthorized quando não autenticado")
    void getMe_QuandoNaoAutenticado_DeveRetornar401() throws Exception {
        // Act & Assert
        // Act & Assert
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }
}
        
