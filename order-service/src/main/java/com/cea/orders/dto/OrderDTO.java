package com.cea.orders.dto;

import com.cea.orders.entity.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderDTO(
        String orderNumber,
        String customerDocument,
        String status,
        BigDecimal totalAmount,
        String description,
        boolean returnEligible,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static OrderDTO from(Order o) {
        return new OrderDTO(
                o.getOrderNumber(),
                o.getCustomerDocument(),
                o.getStatus().name(),
                o.getTotalAmount(),
                o.getDescription(),
                o.isReturnEligible(),
                o.getCreatedAt(),
                o.getUpdatedAt()
        );
    }
}
