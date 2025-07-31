package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.dto.ProdutoResponseDTO;
import com.deliverytech.delivery_api.dto.RestauranteRequestDTO;
import com.deliverytech.delivery_api.dto.RestauranteResponseDTO;
import com.deliverytech.delivery_api.projection.RelatorioVendas;
import com.deliverytech.delivery_api.services.ProdutoService;
import com.deliverytech.delivery_api.services.RestauranteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/restaurantes")
@CrossOrigin(origins = "*")
public class RestauranteController {

    private final RestauranteService restauranteService;
    private final ProdutoService produtoService;

    // 1. Injeção de ambas as dependências via construtor
    public RestauranteController(RestauranteService restauranteService, ProdutoService produtoService) {
        this.restauranteService = restauranteService;
        this.produtoService = produtoService;
    }

    @PostMapping
    public ResponseEntity<RestauranteResponseDTO> cadastrar(@Valid @RequestBody RestauranteRequestDTO dto) {
        RestauranteResponseDTO restaurante = restauranteService.cadastrar(dto);
        
        // 4. Adicionando o header Location
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(restaurante.getId())
                .toUri();
        
        return ResponseEntity.created(location).body(restaurante);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestauranteResponseDTO> buscarPorId(@PathVariable Long id) {
        RestauranteResponseDTO restaurante = restauranteService.buscarPorId(id);
        return ResponseEntity.ok(restaurante);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<RestauranteResponseDTO> atualizar(@PathVariable Long id, @Valid @RequestBody RestauranteRequestDTO dto) {
        RestauranteResponseDTO restauranteAtualizado = restauranteService.atualizar(id, dto);
        return ResponseEntity.ok(restauranteAtualizado);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<RestauranteResponseDTO> ativarDesativarRestaurante(@PathVariable Long id) {
        RestauranteResponseDTO restauranteAtualizado = restauranteService.ativarDesativarRestaurante(id);
        return ResponseEntity.ok(restauranteAtualizado);
    }

    // 2. Endpoint unificado para listagem e filtros
    @GetMapping
    public ResponseEntity<List<RestauranteResponseDTO>> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String categoria) {
        
        if (nome != null) {
            // A busca por nome único geralmente retorna um objeto, não uma lista.
            // Se a sua intenção é buscar por nomes que CONTÊM o texto, o serviço deveria retornar uma lista.
            // Por enquanto, vamos assumir que ele retorna um único objeto e o colocamos em uma lista.
            return ResponseEntity.ok(List.of(restauranteService.buscarPorNome(nome)));
        }
        
        if (categoria != null) {
            return ResponseEntity.ok(restauranteService.buscarPorCategoria(categoria));
        }

        // Comportamento padrão: listar todos os restaurantes ativos
        return ResponseEntity.ok(restauranteService.listarAtivos());
    }
    
    // 3. Endpoint para buscar os produtos de um restaurante
    @GetMapping("/{restauranteId}/produtos")
    public ResponseEntity<List<ProdutoResponseDTO>> buscarProdutosPorRestaurante(@PathVariable Long restauranteId) {
        List<ProdutoResponseDTO> produtos = produtoService.buscarPorRestaurante(restauranteId);
        return ResponseEntity.ok(produtos);
    }
    
    // Endpoints específicos que você tinha, mantidos por clareza
    @GetMapping("/taxa-entrega")
    public ResponseEntity<List<RestauranteResponseDTO>> buscarPorTaxaEntrega(@RequestParam BigDecimal taxa) {
        List<RestauranteResponseDTO> restaurantes = restauranteService.buscarPorTaxaEntrega(taxa);
        return ResponseEntity.ok(restaurantes);
    }

    @GetMapping("/top-5")
    public ResponseEntity<List<RestauranteResponseDTO>> listarTop5PorNome() {
        List<RestauranteResponseDTO> top5Restaurantes = restauranteService.listarTop5PorNome();
        return ResponseEntity.ok(top5Restaurantes);
    }

    @GetMapping("/relatorio-vendas")
    public ResponseEntity<List<RelatorioVendas>> relatorioVendasPorRestaurante() {
        List<RelatorioVendas> relatorio = restauranteService.relatorioVendasPorRestaurante();
        return ResponseEntity.ok(relatorio);
    }
}