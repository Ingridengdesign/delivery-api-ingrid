package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.dto.ItemPedidoRequestDTO;
import com.deliverytech.delivery_api.dto.PedidoRequestDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.security.test.context.support.WithMockUser; 


@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class PedidoControllerTest {

    @Autowired
    private MockMvc mockMvc; // Para simular as requisições HTTP

    @Autowired
    private ObjectMapper objectMapper; // Para converter objetos Java para JSON

    @Test
    @Sql("/data-test.sql") 
    @WithMockUser(username = "cliente.teste@email.com", roles = {"CLIENTE"})
    void criarPedido_ComDadosValidos_DeveRetornarStatus201EValorCalculado() throws Exception {
        // Arrange
        ItemPedidoRequestDTO item1 = new ItemPedidoRequestDTO();
        item1.setProdutoId(1L); // Supondo que o produto 1 custa 35.90 no seu data-test.sql
        item1.setQuantidade(1);

        ItemPedidoRequestDTO item2 = new ItemPedidoRequestDTO();
        item2.setProdutoId(3L); // Supondo que o produto 3 custa 28.90 no seu data-test.sql
        item2.setQuantidade(1);

        PedidoRequestDTO pedidoDTO = new PedidoRequestDTO();
        pedidoDTO.setClienteId(1L);
        pedidoDTO.setRestauranteId(1L); // Supondo que a taxa de entrega é 5.00
        pedidoDTO.setEnderecoEntrega("Rua de Teste, 123");
        pedidoDTO.setItens(List.of(item1, item2));

        // Act & Assert
        mockMvc.perform(post("/api/pedidos") // Faz o POST
                        .contentType(MediaType.APPLICATION_JSON) // com o corpo em JSON
                        .content(objectMapper.writeValueAsString(pedidoDTO)))
                .andExpect(status().isCreated()) // Espera o status 201 Created
                .andExpect(header().exists("Location")) // Espera o header Location
                .andExpect(jsonPath("$.subtotal", is(64.80))) // 35.90 + 28.90
                .andExpect(jsonPath("$.taxaEntrega", is(5.00)))
                .andExpect(jsonPath("$.valorTotal", is(69.80))); // 64.80 + 5.00
    }
}