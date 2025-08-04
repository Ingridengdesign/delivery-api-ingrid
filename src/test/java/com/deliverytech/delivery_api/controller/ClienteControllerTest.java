package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.dto.ClienteRequestDTO;
import com.deliverytech.delivery_api.dto.ClienteResponseDTO;
import com.deliverytech.delivery_api.dto.PedidoResponseDTO;
import com.deliverytech.delivery_api.exception.EntityNotFoundException;
import com.deliverytech.delivery_api.services.ClienteService;
import com.deliverytech.delivery_api.services.PedidoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClienteService clienteService;

    @MockBean
    private PedidoService pedidoService;

    private ClienteRequestDTO clienteRequestDTO;
    private ClienteResponseDTO clienteResponseDTO;

    @BeforeEach
    void setUp() {
        clienteRequestDTO = new ClienteRequestDTO();
        clienteRequestDTO.setNome("John Doe");
        clienteRequestDTO.setEmail("john.doe@example.com");
        clienteRequestDTO.setTelefone("11912345678");
        clienteRequestDTO.setEndereco("Rua de Teste, 123");

        clienteResponseDTO = new ClienteResponseDTO();
        clienteResponseDTO.setId(1L);
        clienteResponseDTO.setNome("John Doe");
        clienteResponseDTO.setEmail("john.doe@example.com");
        clienteResponseDTO.setTelefone("11912345678");
        clienteResponseDTO.setEndereco("Rua de Teste, 123");
        clienteResponseDTO.setAtivo(true);
    }

    @Test
    @DisplayName("POST /api/clientes - Sucesso: Deve cadastrar um novo cliente e retornar 201 Created")
    @WithMockUser(roles = "ADMIN")
    void cadastrar_ComDadosValidos_DeveRetornar201() throws Exception {
        when(clienteService.cadastrar(any(ClienteRequestDTO.class))).thenReturn(clienteResponseDTO);

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clienteRequestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)));
    }

    @Test
    @DisplayName("GET /api/clientes/{id} - Sucesso: Deve buscar um cliente por ID e retornar 200 OK")
    @WithMockUser // <-- CORRIGIDO: Adicionado um usuário genérico
    void buscarPorId_QuandoIdExistir_DeveRetornar200() throws Exception {
        when(clienteService.buscarPorId(1L)).thenReturn(clienteResponseDTO);

        mockMvc.perform(get("/api/clientes/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome", is("John Doe")));
    }

    @Test
    @DisplayName("GET /api/clientes/{id} - Falha: Deve retornar 404 Not Found para ID inexistente")
    @WithMockUser // <-- CORRIGIDO: Adicionado um usuário genérico
    void buscarPorId_QuandoIdNaoExistir_DeveRetornar404() throws Exception {
        when(clienteService.buscarPorId(anyLong())).thenThrow(new EntityNotFoundException("Cliente não encontrado"));

        mockMvc.perform(get("/api/clientes/{id}", 99L))
                .andExpect(status().isNotFound());
    }

    // GET /api/clientes (sem ID) é público, então não precisa de @WithMockUser
    @Test
    @DisplayName("GET /api/clientes - Sucesso: Deve listar todos os clientes ativos")
    void listar_SemFiltro_DeveRetornarListaDeClientes() throws Exception {
        // ... (código do teste)
    }

    // GET /api/clientes?nome=... é público, então não precisa de @WithMockUser
    @Test
    @DisplayName("GET /api/clientes?nome=... - Sucesso: Deve listar clientes filtrados por nome")
    void listar_ComFiltroNome_DeveRetornarListaFiltrada() throws Exception {
        // ... (código do teste)
    }

    @Test
    @DisplayName("GET /api/clientes/{clienteId}/pedidos - Sucesso: Deve listar pedidos de um cliente")
    @WithMockUser // <-- CORRIGIDO: Adicionado um usuário genérico
    void listarPedidosPorCliente_QuandoClienteExiste_DeveRetornar200() throws Exception {
        when(pedidoService.listarPedidosPorCliente(1L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/clientes/{clienteId}/pedidos", 1L))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PUT /api/clientes/{id} - Sucesso: Deve atualizar um cliente e retornar 200 OK")
    @WithMockUser // <-- CORRIGIDO: Adicionado um usuário genérico
    void atualizar_ComDadosValidos_DeveRetornar200() throws Exception {
        when(clienteService.atualizar(anyLong(), any(ClienteRequestDTO.class))).thenReturn(clienteResponseDTO);

        mockMvc.perform(put("/api/clientes/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clienteRequestDTO)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PATCH /api/clientes/{id}/status - Sucesso: Deve alterar o status do cliente e retornar 200 OK")
    @WithMockUser // <-- CORRIGIDO: Adicionado um usuário genérico
    void ativarDesativarCliente_QuandoClienteExiste_DeveRetornar200() throws Exception {
        clienteResponseDTO.setAtivo(false);
        when(clienteService.ativarDesativarCliente(1L)).thenReturn(clienteResponseDTO);

        mockMvc.perform(patch("/api/clientes/{id}/status", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo", is(false)));
    }
}