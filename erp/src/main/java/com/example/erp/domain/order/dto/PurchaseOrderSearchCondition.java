package com.example.erp.domain.order.dto;

import com.example.erp.domain.order.OrderStatus;

public record PurchaseOrderSearchCondition(
        String keyword,
        OrderStatus status
) {
}
