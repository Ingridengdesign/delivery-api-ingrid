package com.deliverytech.delivery_api.services;

import com.deliverytech.delivery_api.dto.PagedResponseDTO;
import com.deliverytech.delivery_api.dto.RestauranteRequestDTO;
import com.deliverytech.delivery_api.dto.RestauranteResponseDTO;
import com.deliverytech.delivery_api.projection.RelatorioVendas;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface RestauranteService {

    RestauranteResponseDTO cadastrar(RestauranteRequestDTO dto);

    RestauranteResponseDTO buscarPorId(Long id);

    RestauranteResponseDTO atualizar(Long id, RestauranteRequestDTO dto);

    RestauranteResponseDTO ativarDesativarRestaurante(Long id);

    RestauranteResponseDTO inativarRestaurante(Long id);
    
    // Este método é para busca exata de um nome
    RestauranteResponseDTO buscarPorNome(String nome);

    // Este método agora foi substituído pelo "listar" paginado, mas pode ser mantido se for usado em outro lugar
    List<RestauranteResponseDTO> buscarPorCategoria(String categoria);

    // Método de listagem unificado com paginação e filtro por categoria
    PagedResponseDTO<RestauranteResponseDTO> listar(String categoria, Pageable pageable);

    BigDecimal calcularTaxaEntrega(Long restauranteId, String cep);

    List<RestauranteResponseDTO> buscarPorTaxaEntrega(BigDecimal taxaEntrega);

    List<RestauranteResponseDTO> buscarPorPreco(BigDecimal precoMinimo, BigDecimal precoMaximo);

    List<RestauranteResponseDTO> listarTop5PorNome();

    List<RelatorioVendas> relatorioVendasPorRestaurante();

}