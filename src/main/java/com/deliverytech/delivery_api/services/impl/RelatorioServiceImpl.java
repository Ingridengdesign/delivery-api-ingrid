package com.deliverytech.delivery_api.services.impl;

import com.deliverytech.delivery_api.dto.PedidoResponseDTO;
import com.deliverytech.delivery_api.dto.relatorios.ClienteAtivoDTO;
import com.deliverytech.delivery_api.dto.relatorios.ProdutoMaisVendidoDTO;
import com.deliverytech.delivery_api.entity.Pedido;
import com.deliverytech.delivery_api.projection.RelatorioVendas;
import com.deliverytech.delivery_api.repository.ClienteRepository;
import com.deliverytech.delivery_api.repository.PedidoRepository;
import com.deliverytech.delivery_api.repository.ProdutoRepository;
import com.deliverytech.delivery_api.repository.RestauranteRepository;
import com.deliverytech.delivery_api.services.RelatorioService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
public class RelatorioServiceImpl implements RelatorioService {

    private final RestauranteRepository restauranteRepository;
    private final ProdutoRepository produtoRepository;
    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;
    private final ModelMapper modelMapper;

    public RelatorioServiceImpl(RestauranteRepository restauranteRepository, ProdutoRepository produtoRepository, ClienteRepository clienteRepository, PedidoRepository pedidoRepository, ModelMapper modelMapper) {
        this.restauranteRepository = restauranteRepository;
        this.produtoRepository = produtoRepository;
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public List<RelatorioVendas> getVendasPorRestaurante() {
        return restauranteRepository.relatorioVendasPorRestaurante();
    }

    @Override
    public List<ProdutoMaisVendidoDTO> getProdutosMaisVendidos() {
        return produtoRepository.findProdutosMaisVendidos();
    }

    @Override
    public List<ClienteAtivoDTO> getClientesMaisAtivos() {
        return clienteRepository.findClientesMaisAtivos();
    }

    @Override
    public List<PedidoResponseDTO> getPedidosPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        LocalDateTime inicio = dataInicio.atStartOfDay();
        LocalDateTime fim = dataFim.atTime(LocalTime.MAX);
        List<Pedido> pedidos = pedidoRepository.findByDataPedidoBetween(inicio, fim);
        return pedidos.stream()
                .map(pedido -> modelMapper.map(pedido, PedidoResponseDTO.class))
                .collect(Collectors.toList());
    }
}