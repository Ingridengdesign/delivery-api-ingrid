package com.deliverytech.delivery_api.projection;

import java.math.BigDecimal;

public record RelatorioVendas(
    String nomeRestaurante,
    Long totalPedidos,
    BigDecimal faturamentoTotal
) {}