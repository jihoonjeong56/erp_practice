package com.example.erp.domain.order;

import com.example.erp.common.exception.BusinessException;
import com.example.erp.common.response.ErrorCode;
import com.example.erp.domain.item.Item;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


class PurchaseOrderTest {
    private static final Set<String> ALLOWED = Set.of(
            "DRAFT>PENDING", "DRAFT>CANCELLED",
            "PENDING>APPROVED", "PENDING>REJECTED", "PENDING>CANCELLED",
            "REJECTED>DRAFT",
            "APPROVED>COMPLETED"
    );

    private Item item(){
        return Item.builder().itemCode("ITM-001").itemName("나사").unit("EA").safetyStock(100).build();
    }

    private PurchaseOrder draftOrder(){
        PurchaseOrder order = PurchaseOrder.builder()
                .orderNo("PO-20261222-001").supplierName("한빛 철강")
                .orderedBy("manager01").expectedDate(LocalDate.of(2027,1,10))
                .memo("정기발주").build();
        order.addItem(item(), 100, 500);
        return order;
    }

    private void assertError(Runnable action, ErrorCode expected) {
        assertThatThrownBy(action::run)
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", expected);
    }

    @ParameterizedTest
    @EnumSource(OrderStatus.class)
    @DisplayName("허용된 전이 외에는 모두 불가")
    void transitionMatrix(OrderStatus from){
        for (OrderStatus to : OrderStatus.values()){
            boolean expected = ALLOWED.contains(from + ">" + to);
            assertThat(from.canTransitionTo(to))
                    .as(from + " -> " + to)
                    .isEqualTo(expected);
        }
    }

    @Test
    @DisplayName("정상 흐름: 작성 -> 제출 -> 승인 -> 입고")
    void happyPath(){
        PurchaseOrder order = draftOrder();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.DRAFT);

        order.submit();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);

        order.approve("admin");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.APPROVED);
        assertThat(order.getApprovedBy()).isEqualTo("admin");

        order.complete();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.COMPLETED);
    }

    

}
