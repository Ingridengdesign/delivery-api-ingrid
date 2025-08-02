package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.dto.auth.LoginRequestDTO;
import com.deliverytech.delivery_api.dto.auth.LoginResponseDTO;
import com.deliverytech.delivery_api.dto.auth.RegisterRequestDTO;
import com.deliverytech.delivery_api.dto.auth.UserResponseDTO;
import com.deliverytech.delivery_api.entity.Usuario;

import com.deliverytech.delivery_api.security.JwtUtil;
import com.deliverytech.delivery_api.services.UsuarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import java.net.URI;

import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação", description = "Endpoints para registro e login de usuários")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UsuarioService usuarioService;
    private final ModelMapper modelMapper;
    
    // <-- MUDANÇA: O construtor está correto, pois o UsuarioService já deve ter as dependências.
    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil, UsuarioService usuarioService, ModelMapper modelMapper) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.usuarioService = usuarioService;
        this.modelMapper = modelMapper;
    }

@PostMapping("/register")
@Operation(summary = "Registra um novo usuário", description = "Cria uma nova conta de usuário no sistema.")
@ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Usuário registrado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados de requisição inválidos"),
        @ApiResponse(responseCode = "409", description = "Este e-mail já está em uso")
})
public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody RegisterRequestDTO dto) {

    UserResponseDTO userResponse = usuarioService.registrar(dto);


    URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
            .path("/api/usuarios/{id}") 
            .buildAndExpand(userResponse.getId())
            .toUri();


    return ResponseEntity.created(location).body(userResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(dto.email(), dto.senha());
        Authentication authentication = authenticationManager.authenticate(token);

        Usuario usuario = (Usuario) authentication.getPrincipal();
        String jwt = jwtUtil.generateToken(usuario);
        UserResponseDTO userResponse = modelMapper.map(usuario, UserResponseDTO.class);
        
        // <-- MUDANÇA: Usando um construtor padronizado.
        return ResponseEntity.ok(new LoginResponseDTO(jwt, userResponse));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getMe(Authentication authentication) {
        Usuario usuario = (Usuario) authentication.getPrincipal();
        UserResponseDTO userResponse = modelMapper.map(usuario, UserResponseDTO.class);
        return ResponseEntity.ok(userResponse);
    }
}