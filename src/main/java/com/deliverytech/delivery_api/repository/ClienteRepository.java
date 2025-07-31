package com.deliverytech.delivery_api.repository;

import com.deliverytech.delivery_api.dto.relatorios.ClienteAtivoDTO;
import com.deliverytech.delivery_api.entity.Cliente;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByEmail(String email);
    
    Optional<Cliente> findByTelefone(String telefone);

    List<Cliente> findByAtivoTrue();

    List<Cliente> findByNomeContainingIgnoreCase(String nome);

    boolean existsByEmail(String email);

    //projection

    @Query("""
        SELECT new com.deliverytech.delivery_api.dto.relatorios.ClienteAtivoDTO(c.nome, COUNT(p.id))
        FROM Pedido p JOIN p.cliente c
        GROUP BY c.nome
        ORDER BY COUNT(p.id) DESC
        LIMIT 10
    """)
    List<ClienteAtivoDTO> findClientesMaisAtivos();

}