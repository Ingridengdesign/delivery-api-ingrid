package com.deliverytech.delivery_api.services.impl;


import com.deliverytech.delivery_api.entity.Cliente;
import com.deliverytech.delivery_api.repository.ClienteRepository;

import com.deliverytech.delivery_api.exception.EntityNotFoundException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.Optional;


import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private ClienteServiceImpl clienteService;

    @Test
    @DisplayName("Deve buscar um cliente por ID quando ele existir")
    void deveBuscarClientePorId_QuandoIdExistir() {
        // Arrange
        Cliente clienteExistente = new Cliente();
        clienteExistente.setId(1L);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteExistente));

        clienteService.buscarPorId(1L);

        verify(clienteRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Deve lançar EntityNotFoundException ao buscar um ID que não existe")
    void deveLancarExcecao_QuandoBuscarIdInexistente() {

        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());


        assertThrows(EntityNotFoundException.class, () -> {
            clienteService.buscarPorId(99L);
        });
    }

   
}