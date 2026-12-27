package com.example.erp.domain.order.repository;

import com.example.erp.domain.order.PurchaseOrder;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

    // 상태를 바꾸는 모든 작업은 발주 행을 잠그고 시작 ( 동시 승인 ,중복 입고 방지)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM PurchaseOrder o WHERE o.id = :id")
    Optional<PurchaseOrder> findByIdForUpdate(@Param("id") Long id);


    // 상제 조회 : 품목과 품목 마스터를 한 번에
    @Query("SELECT DISTINCT o FROM PurchaseOrder 0 " +
            "LEFT JOIN FETCH o.items i LEFT JOIN FETCH i.item WHERE o.id = :id")
    Optional<PurchaseOrder> findDetailById(@Param("id") Long id);
}
