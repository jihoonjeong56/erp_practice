package com.example.erp.domain.order;

import com.example.erp.common.response.ApiResponse;
import com.example.erp.common.response.PageResponse;
import com.example.erp.domain.order.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<Long>> create(
            @Valid @RequestBody PurchaseOrderRequest request,
            @AuthenticationPrincipal String username
            ){
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(orderService.create(request,username)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> update(
            @PathVariable Long id,
            @Valid @RequestBody PurchaseOrderRequest request,
            @AuthenticationPrincipal String username
    ){
        orderService.update(id, request, username);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<PurchaseOrderSummaryResponse>>> search(
            PurchaseOrderSearchCondition condition,
            @PageableDefault(size = 10) Pageable pageable
            ){
        return ResponseEntity.ok(ApiResponse.ok(orderService.search(condition, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PurchaseOrderDetailResponse>> get(
            @PathVariable Long id
    ){
        return ResponseEntity.ok(ApiResponse.ok(orderService.get(id)));
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<ApiResponse<Void>> submit(
            @PathVariable Long id, @AuthenticationPrincipal String username
    ){
        orderService.submit(id, username);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<Void>> approve(
            @PathVariable Long id, @AuthenticationPrincipal String username
    ){
        orderService.approve(id, username);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<Void>> reject(
            @PathVariable Long id,
            @Valid @RequestBody PurchaseOrderRejectRequest request,
            @AuthenticationPrincipal String username
            ){
        orderService.reject(id, request.getReason(), username);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/{id}/reopen")
    public ResponseEntity<ApiResponse<Void>> reopen(
            @PathVariable Long id, @AuthenticationPrincipal String username
    ){
        orderService.reopen(id, username);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<Void>> cancel(
            @PathVariable Long id, Authentication authentication
    ){
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        orderService.cancel(id, authentication.getName(), admin);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

}
