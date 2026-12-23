package com.example.erp.domain.order;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum OrderStatus {
    DRAFT, PENDING, APPROVED, REJECTED, COMPLETED, CANCELLED;

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED = Map.of(
            DRAFT, EnumSet.of(PENDING, CANCELLED),
            PENDING, EnumSet.of(APPROVED, REJECTED, CANCELLED),
            REJECTED, EnumSet.of(DRAFT),
            APPROVED, EnumSet.of(COMPLETED),
            COMPLETED, EnumSet.noneOf(OrderStatus.class),
            CANCELLED, EnumSet.noneOf(OrderStatus.class)
    );

    public boolean canTransitionTo(OrderStatus next){
        return ALLOWED.get(this).contains(next);
    }
}
