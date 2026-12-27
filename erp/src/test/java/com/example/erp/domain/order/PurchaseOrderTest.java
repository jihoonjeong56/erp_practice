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

    @Test
    @DisplayName("품목이 없으면 제출할 수 없다.")
    void submitWithoutItems(){
        PurchaseOrder order = PurchaseOrder.builder()
                .orderNo("PO-20261222-001").supplierName("한빛철강")
                .orderedBy("manager01")
                .build();
        assertError(order::submit, ErrorCode.ORDER_ITEM_REQUIRED);
    }

    @Test
    @DisplayName("작성자 본인은 승인할 수 없다")
    void cannotApproveOwnOrder() {
        PurchaseOrder order = draftOrder();
        order.submit();

        assertError(() -> order.approve("manager01"), ErrorCode.CANNOT_APPROVE_OWN_ORDER);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
    }

    @Test
    @DisplayName("반려는 사유가 필수다")
    void rejectRequiresReason() {
        PurchaseOrder order = draftOrder();
        order.submit();

        assertError(() -> order.reject("admin", " "), ErrorCode.REJECT_REASON_REQUIRED);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
    }

    @Test
    @DisplayName("반려 후 재작성 하려면 사유가 지워지고 다시 제출할 수 있따.")
    void rejectThenReopen(){
        PurchaseOrder order = draftOrder();
        order.submit();
        order.reject("admin", "수량 재확인 필요");
        assertThat(order.getRejectReason()).isEqualTo("수량 재확인 필요");

        order.reopen();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.DRAFT);
        assertThat(order.getRejectReason()).isNull();

        order.submit();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
    }

    @Test
    @DisplayName("승인된 발주는 취소할 수 없고, DRAFT가 아니면  품목을 바꿀 수 없다.")
    void invalidOperations(){
        PurchaseOrder order = draftOrder();
        order.submit();
        order.approve("admin");

        assertError(order::cancel, ErrorCode.INVALID_ORDER_STATUS);
        assertError(() -> order.addItem(item(), 10, 100), ErrorCode.INVALID_ORDER_STATUS);
    }

    @Test
    @DisplayName("수량이 0 이하ㅁ이면 품목을 추가할 수 없다.")
    void invalidQuantity(){
        PurchaseOrder order = draftOrder();

        assertError(() -> order.addItem(item(), 0, 100), ErrorCode.INVALID_INPUT);
    }


}
