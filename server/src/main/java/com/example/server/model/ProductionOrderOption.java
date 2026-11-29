package com.example.server.model;

import java.math.BigDecimal;

public record ProductionOrderOption(Long id, String orderNumber, String customerName, String branch, BigDecimal quotationAmount) {
}
