package com.example.erp.domain.order.repository;

import com.example.erp.domain.order.PurchaseOrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PurchaseOrderStatusHistoryRepository extends JpaRepository<PurchaseOrderStatusHistory, Long> {
    List<PurchaseOrderStatusHistory> findByOrderIdOrderByIdAsc(Long orderId);
}
