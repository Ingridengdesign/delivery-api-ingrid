package com.deliverytech.delivery_api.services.impl;

import com.deliverytech.delivery_api.dto.ItemPedidoRequestDTO;
import com.deliverytech.delivery_api.dto.PedidoRequestDTO;
import com.deliverytech.delivery_api.entity.Cliente;

import com.deliverytech.delivery_api.entity.Produto;
import com.deliverytech.delivery_api.entity.Restaurante;
import com.deliverytech.delivery_api.exception.BusinessException;
import com.deliverytech.delivery_api.repository.ClienteRepository;
import com.deliverytech.delivery_api.repository.PedidoRepository;
import com.deliverytech.delivery_api.repository.ProdutoRepository;
import com.deliverytech.delivery_api.repository.RestauranteRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;
    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private RestauranteRepository restauranteRepository;
    @Mock
    private ProdutoRepository produtoRepository;
    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private PedidoServiceImpl pedidoService;

    private Cliente cliente;
    private Restaurante restaurante;
    private Produto produto1;

    @BeforeEach
    void setup() {
        cliente = new Cliente();
        cliente.setAtivo(true);
        restaurante = new Restaurante();
        restaurante.setAtivo(true);
        restaurante.setTaxaEntrega(BigDecimal.ZERO);
        produto1 = new Produto();
        produto1.setRestaurante(restaurante);
        produto1.setDisponivel(true);
        produto1.setPreco(BigDecimal.TEN);
    }

    @Test
    @DisplayName("Deve lançar BusinessException ao criar pedido com produto indisponível")
    void deveLancarExcecao_quandoProdutoIndisponivel() {
        // Arrange
        produto1.setDisponivel(false);
        
        ItemPedidoRequestDTO itemDto = new ItemPedidoRequestDTO(1L, 1);
        PedidoRequestDTO pedidoDto = new PedidoRequestDTO(1L, 1L, "end", "", List.of(itemDto));

        when(clienteRepository.findById(anyLong())).thenReturn(Optional.of(cliente));
        when(restauranteRepository.findById(anyLong())).thenReturn(Optional.of(restaurante));
        when(produtoRepository.findById(anyLong())).thenReturn(Optional.of(produto1));

        // Act & Assert
        assertThrows(BusinessException.class, () -> {
            pedidoService.criarPedido(pedidoDto);
        });
    }
}