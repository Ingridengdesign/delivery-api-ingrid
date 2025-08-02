package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.dto.ItemPedidoRequestDTO;
import com.deliverytech.delivery_api.dto.PedidoRequestDTO;
import com.deliverytech.delivery_api.dto.PedidoResponseDTO;
import com.deliverytech.delivery_api.dto.UpdateStatusDTO;
import com.deliverytech.delivery_api.security.SecurityUtils;
import com.deliverytech.delivery_api.services.PedidoService;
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
@RequestMapping("/api/pedidos")
@CrossOrigin(origins = "*")
@Tag(name = "Pedidos", description = "Endpoints para o gerenciamento de pedidos")
public class PedidoController {

    private final PedidoService pedidoService;
    private final SecurityUtils securityUtils;

    public PedidoController(PedidoService pedidoService, SecurityUtils securityUtils) {
        this.pedidoService = pedidoService;
        this.securityUtils = securityUtils;
    }

    @PostMapping
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Cria um novo pedido", description = "Endpoint para clientes criarem um novo pedido a partir de um restaurante e uma lista de itens.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Pedido criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de requisição inválidos (ex: cliente inativo, produto indisponível)"),
            @ApiResponse(responseCode = "404", description = "Cliente, restaurante ou produto não encontrado")
    })
    public ResponseEntity<PedidoResponseDTO> criarPedido(@Valid @RequestBody PedidoRequestDTO dto) {
        PedidoResponseDTO pedido = pedidoService.criarPedido(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(pedido.getId())
                .toUri();
        return ResponseEntity.created(location).body(pedido);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um pedido por ID", description = "Retorna os detalhes completos de um pedido, incluindo seus itens.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
            @ApiResponse(responseCode = "404", description = "Pedido não encontrado com o ID fornecido")
    })
    public ResponseEntity<PedidoResponseDTO> buscarPorId(
            @Parameter(description = "ID do pedido a ser buscado", required = true, example = "1")
            @PathVariable Long id) {
        PedidoResponseDTO pedido = pedidoService.buscarPorId(id);
        return ResponseEntity.ok(pedido);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Atualiza o status de um pedido", description = "Permite a transição do status de um pedido (ex: de PENDENTE para CONFIRMADO).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status do pedido atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Transição de status inválida"),
            @ApiResponse(responseCode = "404", description = "Pedido não encontrado com o ID fornecido")
    })
    public ResponseEntity<Void> atualizarStatus(
            @Parameter(description = "ID do pedido a ter o status atualizado", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusDTO dto) {
        pedidoService.atualizarStatusPedido(id, dto.getStatus());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancela um pedido", description = "Muda o status de um pedido para CANCELADO, se a regra de negócio permitir.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Pedido cancelado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Pedido não pode ser cancelado no status atual"),
            @ApiResponse(responseCode = "404", description = "Pedido não encontrado com o ID fornecido")
    })
    public ResponseEntity<Void> cancelarPedido(
            @Parameter(description = "ID do pedido a ser cancelado", required = true, example = "1")
            @PathVariable Long id) {
        pedidoService.cancelarPedido(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/calcular")
    @Operation(summary = "Calcula o total de um pedido sem salvar", description = "Recebe uma lista de itens e retorna o valor total calculado, útil para simulações no carrinho de compras.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cálculo realizado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Produto não encontrado na lista de itens")
    })
    public ResponseEntity<BigDecimal> calcularValorTotalPedido(@RequestBody List<ItemPedidoRequestDTO> itens) {
        BigDecimal valorTotal = pedidoService.calcularValorTotalPedido(itens);
        return ResponseEntity.ok(valorTotal);
    }

    // --- NOVO ENDPOINT ADICIONADO ---
    @GetMapping("/meus")
    @PreAuthorize("hasRole('CLIENTE')") // Apenas usuários com a role CLIENTE podem acessar
    @Operation(summary = "Lista os pedidos do cliente autenticado", description = "Retorna o histórico de pedidos do usuário que está fazendo a requisição.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listagem de pedidos realizada com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado (não é um cliente)")
    })
    public ResponseEntity<List<PedidoResponseDTO>> listarMeusPedidos() {
        // Usa o SecurityUtils para pegar o ID do usuário logado
        Long clienteId = securityUtils.getCurrentUserId();
        
        // Reutiliza o método de serviço que já existe
        List<PedidoResponseDTO> pedidos = pedidoService.listarPedidosPorCliente(clienteId);
        return ResponseEntity.ok(pedidos);
    }
}