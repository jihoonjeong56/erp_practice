package com.example.erp.domain.order.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class PurchaseOrderRejectRequest {
    @NotBlank(message = "반려 사유는 필수입니다.")
    private String reason;
}
