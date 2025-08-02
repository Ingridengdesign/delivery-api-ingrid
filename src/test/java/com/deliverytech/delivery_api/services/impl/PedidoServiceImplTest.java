package com.deliverytech.delivery_api.services.impl;

import com.deliverytech.delivery_api.dto.PedidoRequestDTO;
import com.deliverytech.delivery_api.entity.Cliente;
import com.deliverytech.delivery_api.exception.BusinessException;
import com.deliverytech.delivery_api.repository.ClienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PedidoServiceImplTest {

    @Mock 
    private ClienteRepository clienteRepository;

    @InjectMocks
    private PedidoServiceImpl pedidoService;

    @Test
    void criarPedido_QuandoClienteEstaInativo_DeveLancarBusinessException() {
        // Arrange (Organizar o cenário)
        PedidoRequestDTO pedidoDTO = new PedidoRequestDTO();
        pedidoDTO.setClienteId(1L);

        Cliente clienteFalso = new Cliente();
        clienteFalso.setId(1L);
        clienteFalso.setAtivo(false); // Definimos o cliente como inativo

        // Ensinamos o mock: "Quando o método findById(1L) for chamado, retorne o nosso clienteFalso"
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteFalso));

        // Act & Assert (Agir e Verificar)
        // Verificamos se, ao chamar o criarPedido, uma BusinessException é lançada
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            pedidoService.criarPedido(pedidoDTO);
        });

        // Verificamos se a mensagem da exceção é a que esperamos
        assertEquals("Cliente inativo não pode fazer pedidos.", exception.getMessage());
    }
}