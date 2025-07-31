package com.deliverytech.delivery_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record PagedResponseDTO<T>(
    @Schema(description = "Lista de itens da página atual")
    List<T> content,

    @Schema(description = "Metadados da paginação")
    PageMetadata page
) {
    public record PageMetadata(
        @Schema(description = "Número da página atual (começando em 0)", example = "0")
        int number,

        @Schema(description = "Tamanho da página", example = "10")
        int size,

        @Schema(description = "Total de elementos em todas as páginas", example = "50")
        long totalElements,

        @Schema(description = "Total de páginas disponíveis", example = "5")
        int totalPages
    ) {}
}