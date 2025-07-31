package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.dto.PedidoResponseDTO;
import com.deliverytech.delivery_api.dto.relatorios.ClienteAtivoDTO;
import com.deliverytech.delivery_api.dto.relatorios.ProdutoMaisVendidoDTO;
import com.deliverytech.delivery_api.projection.RelatorioVendas;
import com.deliverytech.delivery_api.services.RelatorioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/relatorios")
@CrossOrigin(origins = "*")
@Tag(name = "Relatórios", description = "Endpoints para extração de dados e métricas de negócio")
public class RelatorioController {

    private final RelatorioService relatorioService;

    public RelatorioController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/vendas-por-restaurante")
    @Operation(summary = "Gera um relatório de vendas por restaurante")
    @ApiResponse(responseCode = "200", description = "Relatório gerado com sucesso")
    public ResponseEntity<List<RelatorioVendas>> getVendasPorRestaurante() {
        return ResponseEntity.ok(relatorioService.getVendasPorRestaurante());
    }

    @GetMapping("/produtos-mais-vendidos")
    @Operation(summary = "Lista os 10 produtos mais vendidos")
    @ApiResponse(responseCode = "200", description = "Relatório gerado com sucesso")
    public ResponseEntity<List<ProdutoMaisVendidoDTO>> getProdutosMaisVendidos() {
        return ResponseEntity.ok(relatorioService.getProdutosMaisVendidos());
    }

    @GetMapping("/clientes-ativos")
    @Operation(summary = "Lista os 10 clientes com mais pedidos")
    @ApiResponse(responseCode = "200", description = "Relatório gerado com sucesso")
    public ResponseEntity<List<ClienteAtivoDTO>> getClientesMaisAtivos() {
        return ResponseEntity.ok(relatorioService.getClientesMaisAtivos());
    }

    @GetMapping("/pedidos-por-periodo")
    @Operation(summary = "Busca pedidos por um período de datas")
    @ApiResponse(responseCode = "200", description = "Relatório gerado com sucesso")
    public ResponseEntity<List<PedidoResponseDTO>> getPedidosPorPeriodo(
            @Parameter(description = "Data de início do período (formato: AAAA-MM-DD)", required = true, example = "2025-07-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @Parameter(description = "Data de fim do período (formato: AAAA-MM-DD)", required = true, example = "2025-07-31")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        return ResponseEntity.ok(relatorioService.getPedidosPorPeriodo(dataInicio, dataFim));
    }
}