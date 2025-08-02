package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.dto.ProdutoRequestDTO;
import com.deliverytech.delivery_api.dto.ProdutoResponseDTO;
import com.deliverytech.delivery_api.services.ProdutoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/produtos")
@CrossOrigin(origins = "*")
@Tag(name = "Produtos", description = "Endpoints para o gerenciamento de produtos")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RESTAURANTE')")
    @Operation(summary = "Cadastra um novo produto", description = "Cria um novo produto associado a um restaurante.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Produto criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de requisição inválidos"),
            @ApiResponse(responseCode = "404", description = "Restaurante associado não encontrado")
    })
    public ResponseEntity<ProdutoResponseDTO> cadastrar(@Valid @RequestBody ProdutoRequestDTO dto) {
        ProdutoResponseDTO produtoSalvo = produtoService.cadastrar(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(produtoSalvo.getId())
                .toUri();
        return ResponseEntity.created(location).body(produtoSalvo);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um produto por ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Produto encontrado"),
            @ApiResponse(responseCode = "404", description = "Produto não encontrado com o ID fornecido")
    })
    public ResponseEntity<ProdutoResponseDTO> buscarPorId(
            @Parameter(description = "ID do produto a ser buscado", required = true, example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(produtoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @authService.isProdutoOwner(#id)")
    @Operation(summary = "Atualiza os dados de um produto")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Produto atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de requisição inválidos"),
            @ApiResponse(responseCode = "404", description = "Produto ou restaurante associado não encontrado")
    })
    public ResponseEntity<ProdutoResponseDTO> atualizar(
            @Parameter(description = "ID do produto a ser atualizado", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody ProdutoRequestDTO dto) {
        return ResponseEntity.ok(produtoService.atualizar(id, dto));
    }

    @PatchMapping("/{id}/disponibilidade")
    @PreAuthorize("hasRole('ADMIN') or @authService.isProdutoOwner(#id)")
    @Operation(summary = "Altera a disponibilidade de um produto", description = "Altera o status de um produto (de disponível para indisponível, ou vice-versa).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status de disponibilidade alterado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Produto não encontrado com o ID fornecido")
    })
    public ResponseEntity<ProdutoResponseDTO> ativarDesativarProduto(
            @Parameter(description = "ID do produto para alterar a disponibilidade", required = true, example = "1")
            @PathVariable Long id) {
        ProdutoResponseDTO produtoAtualizado = produtoService.ativarDesativarProduto(id);
        return ResponseEntity.ok(produtoAtualizado);
    }

    @GetMapping
    @Operation(summary = "Lista produtos com filtros opcionais", description = "Lista todos os produtos disponíveis ou filtra por categoria ou preço máximo.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listagem realizada com sucesso")
    })
    public ResponseEntity<List<ProdutoResponseDTO>> listar(
            @Parameter(description = "Categoria para filtrar a lista de produtos", example = "Pizza")
            @RequestParam(required = false) String categoria,
            @Parameter(description = "Valor máximo para filtrar a lista de produtos", example = "50.00")
            @RequestParam(required = false) BigDecimal precoMaximo) {

        if (categoria != null) {
            return ResponseEntity.ok(produtoService.buscarPorCategoria(categoria));
        }
        if (precoMaximo != null) {
            return ResponseEntity.ok(produtoService.buscarPorPrecoMenorOuIgual(precoMaximo));
        }
        
        return ResponseEntity.ok(produtoService.buscarTodosProdutos());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @authService.isProdutoOwner(#id)")
    @Operation(summary = "Remove um produto", description = "Remove um produto permanentemente do sistema. Requer permissão de ADMIN ou ser o dono do restaurante ao qual o produto pertence.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Produto removido com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado. Você não tem permissão para remover este produto."),
            @ApiResponse(responseCode = "404", description = "Produto não encontrado com o ID fornecido")
    })
    public ResponseEntity<Void> remover(
            @Parameter(description = "ID do produto a ser removido", required = true, example = "1")
            @PathVariable Long id) {
        produtoService.remover(id);
        // O status 204 No Content é o padrão para uma operação DELETE bem-sucedida
        return ResponseEntity.noContent().build();
    }
}