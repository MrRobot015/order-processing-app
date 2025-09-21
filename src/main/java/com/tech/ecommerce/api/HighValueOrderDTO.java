package com.tech.ecommerce.api;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class HighValueOrderDTO {
    private Long orderId;
    private Long customerId;
    private BigDecimal totalAmount;
}
