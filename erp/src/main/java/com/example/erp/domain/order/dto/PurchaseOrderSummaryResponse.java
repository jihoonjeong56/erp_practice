package com.example.erp.domain.order.dto;

import com.example.erp.domain.order.OrderStatus;
import com.example.erp.domain.order.PurchaseOrder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
public class PurchaseOrderSummaryResponse {
    private final Long id;
    private final String orderNo;
    private final String supplierName;
    private final OrderStatus status;
    private final String orderedBy;
    private final String approvedBy;
    private final LocalDate expectedDate;
    private final int itemCount;
    private final long totalAmount;
    private final LocalDateTime createdAt;

    public PurchaseOrderSummaryResponse(PurchaseOrder o) {
        this.id = o.getId();
        this.orderNo = o.getOrderNo();
        this.supplierName = o.getSupplierName();
        this.status = o.getStatus();
        this.orderedBy = o.getOrderedBy();
        this.approvedBy = o.getApprovedBy();
        this.expectedDate = o.getExpectedDate();
        this.itemCount = o.getItems().size();
        this.totalAmount = o.getItems().stream()
                .mapToLong(i -> i.getQuantity() * i.getUnitPrice())
                .sum();
        this.createdAt = o.getCreatedAt();
    }

}
