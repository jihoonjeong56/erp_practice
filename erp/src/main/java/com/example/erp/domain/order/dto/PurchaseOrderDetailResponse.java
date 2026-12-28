package com.example.erp.domain.order.dto;

import com.example.erp.domain.order.OrderStatus;
import com.example.erp.domain.order.PurchaseOrder;
import com.example.erp.domain.order.PurchaseOrderItem;
import com.example.erp.domain.order.PurchaseOrderStatusHistory;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
public class PurchaseOrderDetailResponse {
    private final Long id;
    private final String orderNo;
    private final String supplierName;
    private final OrderStatus status;
    private final String orderedBy;
    private final String approvedBy;
    private final String rejectReason;
    private final LocalDate expectedDate;
    private final String memo;
    private final long totalAmount;
    private final LocalDateTime createdAt;
    private final List<LineResponse> items;
    private final List<HistoryResponse> histories;

    public PurchaseOrderDetailResponse(PurchaseOrder o, List<PurchaseOrderStatusHistory> histories){
        this.id = o.getId();
        this.orderNo = o.getOrderNo();
        this.supplierName = o.getSupplierName();
        this.status = o.getStatus();
        this.orderedBy = o.getOrderedBy();
        this.approvedBy = o.getApprovedBy();
        this.rejectReason = o.getRejectReason();
        this.expectedDate = o.getExpectedDate();
        this.memo = o.getMemo();
        this.createdAt = o.getCreatedAt();
        this.items = o.getItems().stream().map(LineResponse::new).toList();
        this.totalAmount = this.items.stream().mapToLong(LineResponse::getAmount).sum();
        this.histories = histories.stream().map(HistoryResponse::new).toList();
    }

    @Getter
    public static class LineResponse {
        private final Long itemId;
        private final String itemCode;
        private final String itemName;
        private final String unit;
        private final int quantity;
        private final long unitPrice;
        private final long amount;

        public LineResponse(PurchaseOrderItem i) {
            this.itemId = i.getItem().getId();
            this.itemCode = i.getItem().getItemCode();
            this.itemName = i.getItem().getItemName();
            this.unit = i.getItem().getUnit();
            this.quantity = i.getQuantity();
            this.unitPrice = i.getUnitPrice();
            this.amount = (long) i.getQuantity() * i.getUnitPrice();
        }
    }

    @Getter
    public static class HistoryResponse {
        private final OrderStatus fromStatus;
        private final OrderStatus toStatus;
        private final String changedBy;
        private final String reason;
        private final LocalDateTime changedAt;

        public HistoryResponse(PurchaseOrderStatusHistory h){
            this.fromStatus = h.getFromStatus();
            this.toStatus = h.getToStatus();
            this.changedBy = h.getChangedBy();
            this.reason = h.getReason();
            this.changedAt = h.getCreatedAt();
        }
    }
}
