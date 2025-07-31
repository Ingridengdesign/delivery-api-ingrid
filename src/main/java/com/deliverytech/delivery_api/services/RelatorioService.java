package com.deliverytech.delivery_api.services;

import com.deliverytech.delivery_api.projection.RelatorioVendas; 
import com.deliverytech.delivery_api.dto.relatorios.ProdutoMaisVendidoDTO;
import com.deliverytech.delivery_api.dto.relatorios.ClienteAtivoDTO;
import com.deliverytech.delivery_api.dto.PedidoResponseDTO;
import java.time.LocalDate;
import java.util.List;

public interface RelatorioService {
    List<RelatorioVendas> getVendasPorRestaurante();
    List<ProdutoMaisVendidoDTO> getProdutosMaisVendidos();
    List<ClienteAtivoDTO> getClientesMaisAtivos();
    List<PedidoResponseDTO> getPedidosPorPeriodo(LocalDate dataInicio, LocalDate dataFim);
    
}