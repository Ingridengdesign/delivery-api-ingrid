package com.deliverytech.delivery_api.repository;

import com.deliverytech.delivery_api.entity.Restaurante;
import com.deliverytech.delivery_api.projection.RelatorioVendas;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface RestauranteRepository extends JpaRepository<Restaurante, Long> {

    boolean existsByNome(String nome);

    Optional<Restaurante> findByNome(String nome);

    // Métodos de busca para o Service
    List<Restaurante> findByCategoriaAndAtivoTrue(String categoria);
    
    // Métodos paginados para o Service unificado
    Page<Restaurante> findByAtivoTrue(Pageable pageable);
    Page<Restaurante> findByCategoriaIgnoreCaseAndAtivoTrue(String categoria, Pageable pageable);

    // Métodos para buscas específicas e relatórios
    List<Restaurante> findByTaxaEntregaLessThanEqual(BigDecimal taxaEntrega);
    List<Restaurante> findByTaxaEntregaBetween(BigDecimal precoMinimo, BigDecimal precoMaximo);
    List<Restaurante> findTop5ByOrderByNomeAsc();

    @Query("""
        SELECT new com.deliverytech.delivery_api.projection.RelatorioVendas(
            r.nome,
            COUNT(p.id),
            SUM(p.valorTotal)
        )
        FROM Pedido p JOIN p.restaurante r
        GROUP BY r.nome
        ORDER BY SUM(p.valorTotal) DESC
    """)
    List<RelatorioVendas> relatorioVendasPorRestaurante();
}