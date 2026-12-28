package com.example.erp.domain.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import javax.sound.sampled.Line;
import java.time.LocalDate;
import java.util.List;

@Getter
public class PurchaseOrderRequest {

    @NotBlank(message = "공급사명은 필수 입니다.")
    private String supplierName;

    private LocalDate expectedDate;

    private String memo;

    @NotEmpty(message = "발주 품목은 1개 이상이어야 합니다.")
    @Valid
    private List<Line> items;

    @Getter
    public static class Line {
        @NotNull(message = "품목은 필수 입니다.")
        private Long itemId;

        @NotNull(message = "수량은 필수입니다.")
        @Min(value = 1, message = "수량은 1 이상이어야 합니다.")
        private Integer quantity;

        @NotNull(message = "단가는 필수이빈다.")
        @Min(value = 0, message = "단가는 0 이상이어야 합니다.")
        private Long unitPrice;
    }
}
