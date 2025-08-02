package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.dto.PagedResponseDTO;
import com.deliverytech.delivery_api.dto.ProdutoResponseDTO;
import com.deliverytech.delivery_api.dto.RestauranteRequestDTO;
import com.deliverytech.delivery_api.dto.RestauranteResponseDTO;
import com.deliverytech.delivery_api.projection.RelatorioVendas;
import com.deliverytech.delivery_api.services.ProdutoService;
import com.deliverytech.delivery_api.services.RestauranteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/restaurantes")
@CrossOrigin(origins = "*")
@Tag(name = "Restaurantes", description = "Endpoints para o gerenciamento de restaurantes e seus recursos associados")
public class RestauranteController {

    private final RestauranteService restauranteService;
    private final ProdutoService produtoService;

    public RestauranteController(RestauranteService restauranteService, ProdutoService produtoService) {
        this.restauranteService = restauranteService;
        this.produtoService = produtoService;
    }

    

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RESTAURANTE')")
    @Operation(summary = "Cadastra um novo restaurante")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Restaurante criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de requisição inválidos"),
            @ApiResponse(responseCode = "409", description = "Restaurante com este nome já existe")
    })
    public ResponseEntity<RestauranteResponseDTO> cadastrar(@Valid @RequestBody RestauranteRequestDTO dto) {
        RestauranteResponseDTO restaurante = restauranteService.cadastrar(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(restaurante.getId())
                .toUri();
        return ResponseEntity.created(location).body(restaurante);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um restaurante por ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Restaurante encontrado"),
            @ApiResponse(responseCode = "404", description = "Restaurante não encontrado com o ID fornecido")
    })
    public ResponseEntity<RestauranteResponseDTO> buscarPorId(
            @Parameter(description = "ID do restaurante a ser buscado", required = true, example = "1")
            @PathVariable Long id) {
        RestauranteResponseDTO restaurante = restauranteService.buscarPorId(id);
        return ResponseEntity.ok(restaurante);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('RESTAURANTE') and @authService.isRestauranteOwner(#id))")
    @Operation(summary = "Atualiza os dados de um restaurante")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Restaurante atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de requisição inválidos"),
            @ApiResponse(responseCode = "404", description = "Restaurante não encontrado com o ID fornecido"),
            @ApiResponse(responseCode = "409", description = "Já existe outro restaurante com o nome fornecido")
    })
    public ResponseEntity<RestauranteResponseDTO> atualizar(
            @Parameter(description = "ID do restaurante a ser atualizado", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody RestauranteRequestDTO dto) {
        RestauranteResponseDTO restauranteAtualizado = restauranteService.atualizar(id, dto);
        return ResponseEntity.ok(restauranteAtualizado);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Ativa ou desativa um restaurante (toggle)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status do restaurante alterado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Restaurante não encontrado com o ID fornecido")
    })
    public ResponseEntity<RestauranteResponseDTO> ativarDesativarRestaurante(
            @Parameter(description = "ID do restaurante para alterar o status", required = true, example = "1")
            @PathVariable Long id) {
        RestauranteResponseDTO restauranteAtualizado = restauranteService.ativarDesativarRestaurante(id);
        return ResponseEntity.ok(restauranteAtualizado);
    }

    @GetMapping
    @Operation(summary = "Lista restaurantes com filtros e paginação", description = "Lista todos os restaurantes ativos de forma paginada. Permite filtrar por categoria.")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Listagem realizada com sucesso")})
    public ResponseEntity<PagedResponseDTO<RestauranteResponseDTO>> listar(
            @Parameter(description = "Categoria para filtrar a lista de restaurantes", example = "Italiana")
            @RequestParam(required = false) String categoria,
            @Parameter(hidden = true) @PageableDefault(size = 10, sort = "nome") Pageable pageable) {

        PagedResponseDTO<RestauranteResponseDTO> response = restauranteService.listar(categoria, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{restauranteId}/produtos")
    @Operation(summary = "Busca os produtos de um restaurante", description = "Retorna uma lista de todos os produtos disponíveis para um restaurante específico.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Produtos listados com sucesso"),
            @ApiResponse(responseCode = "404", description = "Restaurante não encontrado com o ID fornecido")
    })
    public ResponseEntity<List<ProdutoResponseDTO>> buscarProdutosPorRestaurante(
            @Parameter(description = "ID do restaurante para buscar seus produtos", required = true, example = "1")
            @PathVariable Long restauranteId) {
        List<ProdutoResponseDTO> produtos = produtoService.buscarPorRestaurante(restauranteId);
        return ResponseEntity.ok(produtos);
    }


    @GetMapping("/taxa-entrega")
    @Operation(summary = "Busca restaurantes por taxa de entrega máxima")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Listagem realizada com sucesso")})
    public ResponseEntity<List<RestauranteResponseDTO>> buscarPorTaxaEntrega(
            @Parameter(description = "Valor máximo da taxa de entrega para o filtro", required = true, example = "5.00")
            @RequestParam BigDecimal taxa) {
        List<RestauranteResponseDTO> restaurantes = restauranteService.buscarPorTaxaEntrega(taxa);
        return ResponseEntity.ok(restaurantes);
    }

    @GetMapping("/top-5")
    @Operation(summary = "Lista os 5 melhores restaurantes por nome")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Listagem realizada com sucesso")})
    public ResponseEntity<List<RestauranteResponseDTO>> listarTop5PorNome() {
        List<RestauranteResponseDTO> top5Restaurantes = restauranteService.listarTop5PorNome();
        return ResponseEntity.ok(top5Restaurantes);
    }

    @GetMapping("/relatorio-vendas")
    @Tag(name = "Relatórios", description = "Endpoints para extração de dados e métricas de negócio")
    @Operation(summary = "Gera um relatório de vendas por restaurante")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Relatório gerado com sucesso")})
    public ResponseEntity<List<RelatorioVendas>> relatorioVendasPorRestaurante() {
        List<RelatorioVendas> relatorio = restauranteService.relatorioVendasPorRestaurante();
        return ResponseEntity.ok(relatorio);
    }
}