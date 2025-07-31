package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.dto.ClienteRequestDTO;
import com.deliverytech.delivery_api.dto.ClienteResponseDTO;
import com.deliverytech.delivery_api.dto.PedidoResponseDTO;
import com.deliverytech.delivery_api.services.ClienteService;
import com.deliverytech.delivery_api.services.PedidoService;
// Imports do Swagger/OpenAPI
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "*")
@Tag(name = "Clientes", description = "Endpoints para o gerenciamento de clientes")
public class ClienteController {

    private final ClienteService clienteService;
    private final PedidoService pedidoService;

    public ClienteController(ClienteService clienteService, PedidoService pedidoService) {
        this.clienteService = clienteService;
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @Operation(summary = "Cadastra um novo cliente", description = "Cria um novo cliente no sistema e retorna os dados do cliente criado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Cliente cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de requisição inválidos"),
            @ApiResponse(responseCode = "409", description = "Cliente com este e-mail já existe")
    })
    public ResponseEntity<ClienteResponseDTO> cadastrar(@Valid @RequestBody ClienteRequestDTO dto) {
        ClienteResponseDTO clienteSalvo = clienteService.cadastrar(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(clienteSalvo.getId())
                .toUri();
        return ResponseEntity.created(location).body(clienteSalvo);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um cliente por ID", description = "Retorna os dados de um cliente específico baseado no seu ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cliente encontrado"),
            @ApiResponse(responseCode = "404", description = "Cliente não encontrado com o ID fornecido")
    })
    public ResponseEntity<ClienteResponseDTO> buscarPorId(
            @Parameter(description = "ID do cliente a ser buscado", required = true, example = "1")
            @PathVariable Long id) {
        ClienteResponseDTO cliente = clienteService.buscarPorId(id);
        return ResponseEntity.ok(cliente);
    }

    @GetMapping
    @Operation(summary = "Lista clientes", description = "Lista todos os clientes ativos ou filtra por nome.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listagem realizada com sucesso")
    })
    public ResponseEntity<List<ClienteResponseDTO>> listar(
            @Parameter(description = "Nome para filtrar a lista de clientes", example = "Silva")
            @RequestParam(name = "nome", required = false) String nome) {
        if (nome != null && !nome.isEmpty()) {
            List<ClienteResponseDTO> clientes = clienteService.buscarPorNome(nome);
            return ResponseEntity.ok(clientes);
        } else {
            List<ClienteResponseDTO> clientes = clienteService.listarAtivos();
            return ResponseEntity.ok(clientes);
        }
    }

    @GetMapping("/{clienteId}/pedidos")
    @Operation(summary = "Lista os pedidos de um cliente específico", description = "Retorna o histórico de pedidos de um cliente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listagem de pedidos realizada com sucesso"),
            @ApiResponse(responseCode = "404", description = "Cliente não encontrado com o ID fornecido")
    })
    public ResponseEntity<List<PedidoResponseDTO>> listarPedidosPorCliente(
            @Parameter(description = "ID do cliente para buscar seus pedidos", required = true, example = "1")
            @PathVariable Long clienteId) {
        List<PedidoResponseDTO> pedidos = pedidoService.listarPedidosPorCliente(clienteId);
        return ResponseEntity.ok(pedidos);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza os dados de um cliente", description = "Atualiza os dados de um cliente existente a partir do seu ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cliente atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de requisição inválidos"),
            @ApiResponse(responseCode = "404", description = "Cliente não encontrado com o ID fornecido")
    })
    public ResponseEntity<ClienteResponseDTO> atualizar(
            @Parameter(description = "ID do cliente a ser atualizado", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody ClienteRequestDTO dto) {
        ClienteResponseDTO clienteAtualizado = clienteService.atualizar(id, dto);
        return ResponseEntity.ok(clienteAtualizado);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Ativa ou desativa um cliente (toggle)", description = "Altera o status de um cliente (de ativo para inativo, ou vice-versa).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status do cliente alterado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Cliente não encontrado com o ID fornecido")
    })
    public ResponseEntity<ClienteResponseDTO> ativarDesativarCliente(
            @Parameter(description = "ID do cliente para alterar o status", required = true, example = "1")
            @PathVariable Long id) {
        ClienteResponseDTO clienteAtualizado = clienteService.ativarDesativarCliente(id);
        return ResponseEntity.ok(clienteAtualizado);
    }
}