package com.example.erp.domain.order;


import com.example.erp.common.exception.BusinessException;
import com.example.erp.common.response.ErrorCode;
import com.example.erp.common.utils.BaseTimeEntity;
import com.example.erp.domain.item.Item;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Purchase_order")
@Getter
@NoArgsConstructor
public class PurchaseOrder extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String orderNo;

    @Column(nullable = false, length = 100)
    private String supplierName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    @Column(nullable = false, length=50)
    private String orderedBy;

    @Column(length = 50)
    private String approvedBy;

    @Column(length = 255)
    private String rejectReason;

    private LocalDate expectedDate;

    @Column(length = 255)
    private String memo;

    @BatchSize(size = 100)
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseOrderItem> items = new ArrayList<>();

    @Builder
    public PurchaseOrder(String orderNo, String supplierName, String orderedBy, LocalDate expectedDate, String memo) {
        this.orderNo = orderNo;
        this.supplierName = supplierName;
        this.orderedBy = orderedBy;
        this.expectedDate = expectedDate;
        this.memo = memo;
        this.status = OrderStatus.DRAFT;
    }

    /*작성단계 (DRAFT에서만 가능)*/
    public void updateDraft(String supplierNAme, LocalDate expectedDate, String memo) {
        requireDraft();
        this.supplierName = supplierNAme;
        this.expectedDate = expectedDate;
        this.memo = memo;
    }

    public void addItem(Item item, int quantity, long unitPrice) {
        requireDraft();
        if (quantity <= 0 || unitPrice < 0){
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
        items.add(new PurchaseOrderItem(this, item, quantity, unitPrice));
    }

    public void clearItems() {
        requireDraft();
        items.clear();
    }

    /*상태 전이*/

    public void submit(){
        requireTransition(OrderStatus.PENDING);
        if (items.isEmpty()) {
            throw new BusinessException(ErrorCode.ORDER_ITEM_REQUIRED);
        }
        this.status = OrderStatus.PENDING;
    }

    public void approve(String approver){
        requireTransition(OrderStatus.APPROVED);
        requireNotOrderer(approver);
        this.approvedBy = approver;
        this.status = OrderStatus.APPROVED;
    }

    public void reject(String approver, String reason){
        requireTransition(OrderStatus.REJECTED);
        requireNotOrderer(approver);
        if(reason == null || reason.isBlank()){
            throw new BusinessException(ErrorCode.REJECT_REASON_REQUIRED);
        }
        this.rejectReason = reason;
        this.status = OrderStatus.REJECTED;
    }

    public void reopen(){
        requireTransition(OrderStatus.DRAFT);
        this.rejectReason = null;
        this.status = OrderStatus.DRAFT;
    }

    public void complete(){
        requireTransition(OrderStatus.COMPLETED);
        this.status = OrderStatus.COMPLETED;
    }

    public void cancel(){
        requireTransition(OrderStatus.CANCELLED);
        this.status = OrderStatus.CANCELLED;
    }

    /*내부 검증*/
    public void requireTransition(OrderStatus next){
        if(!status.canTransitionTo(next)){
            throw new BusinessException(ErrorCode.INVALID_ORDER_STATUS);
        }
    }

    public void requireDraft(){
        if(status != OrderStatus.DRAFT){
            throw new BusinessException(ErrorCode.INVALID_ORDER_STATUS);
        }
    }

    public void requireNotOrderer(String username){
        if(orderedBy.equals(username)){
            throw new BusinessException(ErrorCode.CANNOT_APPROVE_OWN_ORDER);
        }
    }

    public void assignOrderNo(String orderNo){
        this.orderNo = orderNo;
    }

}
