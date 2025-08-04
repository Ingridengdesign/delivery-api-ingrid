package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.dto.ProdutoRequestDTO;
import com.deliverytech.delivery_api.dto.ProdutoResponseDTO;
import com.deliverytech.delivery_api.services.ProdutoService;
import com.deliverytech.delivery_api.services.AuthorizationService;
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

import java.math.BigDecimal;
import java.util.Collections;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProdutoService produtoService;

    @MockBean
    private AuthorizationService authService;

    private ProdutoRequestDTO produtoRequestDTO;
    private ProdutoResponseDTO produtoResponseDTO;

    @BeforeEach
    void setUp() {
        // Usando o construtor vazio e setters para criar o DTO de requisição
        produtoRequestDTO = new ProdutoRequestDTO();
        produtoRequestDTO.setNome("Pizza Teste");
        produtoRequestDTO.setDescricao("Pizza de teste com ingredientes de teste.");
        produtoRequestDTO.setPreco(new BigDecimal("45.50"));
        produtoRequestDTO.setCategoria("Pizza");
        produtoRequestDTO.setRestauranteId(1L);

        // Usando o construtor vazio e setters para criar o DTO de resposta
        produtoResponseDTO = new ProdutoResponseDTO();
        produtoResponseDTO.setId(1L);
        produtoResponseDTO.setNome("Pizza Teste");
        produtoResponseDTO.setDescricao("Pizza de teste com ingredientes de teste.");
        produtoResponseDTO.setPreco(new BigDecimal("45.50"));
        produtoResponseDTO.setCategoria("Pizza");
        produtoResponseDTO.setDisponivel(true);
    }


    @Test
    @WithMockUser(roles = {"ADMIN"})
    @DisplayName("POST /api/produtos - Sucesso: Deve cadastrar um novo produto e retornar 201 Created")
    void cadastrar_ComDadosValidos_DeveRetornar201() throws Exception {
        when(produtoService.cadastrar(any(ProdutoRequestDTO.class))).thenReturn(produtoResponseDTO);

        mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(produtoRequestDTO)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.nome", is("Pizza Teste")));
    }

    @Test
    @DisplayName("GET /api/produtos/{id} - Sucesso: Deve buscar um produto por ID e retornar 200 OK")
    void buscarPorId_QuandoIdExistir_DeveRetornar200() throws Exception {
        when(produtoService.buscarPorId(1L)).thenReturn(produtoResponseDTO);

        mockMvc.perform(get("/api/produtos/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.nome", is("Pizza Teste")));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    @DisplayName("PUT /api/produtos/{id} - Sucesso: Deve atualizar um produto e retornar 200 OK")
    void atualizar_ComDadosValidos_DeveRetornar200() throws Exception {
        when(authService.isProdutoOwner(anyLong())).thenReturn(true);
        when(produtoService.atualizar(anyLong(), any(ProdutoRequestDTO.class))).thenReturn(produtoResponseDTO);

        mockMvc.perform(put("/api/produtos/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(produtoRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome", is("Pizza Teste")));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    @DisplayName("PATCH /api/produtos/{id}/disponibilidade - Sucesso: Deve alterar a disponibilidade do produto e retornar 200 OK")
    void ativarDesativarProduto_QuandoProdutoExiste_DeveRetornar200() throws Exception {
        produtoResponseDTO.setDisponivel(false);
        when(authService.isProdutoOwner(anyLong())).thenReturn(true);
        when(produtoService.ativarDesativarProduto(1L)).thenReturn(produtoResponseDTO);

        mockMvc.perform(patch("/api/produtos/{id}/disponibilidade", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disponivel", is(false)));
    }

    @Test
    @DisplayName("GET /api/produtos - Sucesso: Deve listar todos os produtos")
    void listar_SemFiltros_DeveRetornarListaDeProdutos() throws Exception {
        when(produtoService.buscarTodosProdutos()).thenReturn(Collections.singletonList(produtoResponseDTO));

        mockMvc.perform(get("/api/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nome", is("Pizza Teste")));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    @DisplayName("DELETE /api/produtos/{id} - Sucesso: Deve remover um produto e retornar 204 No Content")
    void remover_QuandoProdutoExiste_DeveRetornar204() throws Exception {
        when(authService.isProdutoOwner(anyLong())).thenReturn(true);
        doNothing().when(produtoService).remover(1L);

        mockMvc.perform(delete("/api/produtos/{id}", 1L))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = {"USER"})
    @DisplayName("DELETE /api/produtos/{id} - Falha: Deve retornar 403 Forbidden para usuário sem permissão")
    void remover_SemPermissao_DeveRetornar403() throws Exception {
        when(authService.isProdutoOwner(anyLong())).thenReturn(false);

        mockMvc.perform(delete("/api/produtos/{id}", 1L))
                .andExpect(status().isForbidden());
    }
}