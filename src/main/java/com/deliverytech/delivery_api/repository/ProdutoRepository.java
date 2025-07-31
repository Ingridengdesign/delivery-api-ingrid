package com.deliverytech.delivery_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.deliverytech.delivery_api.dto.relatorios.ProdutoMaisVendidoDTO;
import com.deliverytech.delivery_api.entity.Produto;

import java.math.BigDecimal;
import java.util.List;


@Repository
public interface ProdutoRepository extends JpaRepository <Produto, Long> {


    @Query("""
    SELECT new com.deliverytech.delivery_api.dto.relatorios.ProdutoMaisVendidoDTO(p.nome, SUM(ip.quantidade))
    FROM ItemPedido ip JOIN ip.produto p
    GROUP BY p.nome
    ORDER BY SUM(ip.quantidade) DESC
    LIMIT 10
    """)
    List<ProdutoMaisVendidoDTO> findProdutosMaisVendidos();


    // buscar produto por restaurante ID
     List<Produto> findByRestauranteId(Long restauranteId);

    // Apenas produtos disponíveis
    List<Produto> findByDisponivelTrue();

    // Produtos por categoria
    List<Produto> findByCategoria(String categoria);

    // Por faixa de preço (menor ou igual)
    List<Produto> findByPrecoLessThanEqual(BigDecimal preco);

    // Buscar produto por nome
    Produto findByNome(String nome);

    List<Produto> findByRestauranteIdAndDisponivelTrue(Long restauranteId);

    List<Produto> findByCategoriaAndDisponivelTrue(String categoria);
    
}