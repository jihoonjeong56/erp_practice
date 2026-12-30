package com.example.erp.domain.order;

import com.example.erp.common.exception.BusinessException;
import com.example.erp.common.response.ErrorCode;
import com.example.erp.common.response.PageResponse;
import com.example.erp.domain.item.Item;
import com.example.erp.domain.item.ItemRepository;
import com.example.erp.domain.order.dto.PurchaseOrderDetailResponse;
import com.example.erp.domain.order.dto.PurchaseOrderRequest;
import com.example.erp.domain.order.dto.PurchaseOrderSearchCondition;
import com.example.erp.domain.order.dto.PurchaseOrderSummaryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseOrderService {

    private final PurchaseOrderRepository orderRepository;
    private final PurchaseOrderQueryRepository orderQueryRepository;
    private final PurchaseOrderStatusHistoryRepository historyRepository;
    private final ItemRepository itemRepository;

    /* 조회 */
    public PageResponse<PurchaseOrderSummaryResponse> search(
            PurchaseOrderSearchCondition cond, Pageable pageable
    ){
        Page<PurchaseOrderSummaryResponse> page = orderQueryRepository
                .search(cond, pageable)
                .map(PurchaseOrderSummaryResponse::new);
        return new PageResponse<>(page);
    }

    public PurchaseOrderDetailResponse get (Long id) {
        PurchaseOrder order = orderRepository.findDetailById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
        return new PurchaseOrderDetailResponse(order, historyRepository.findByOrderIdOrderByIdAsc(id));
    }

    /* 작성, 수정 */

    @Transactional
    public Long create(PurchaseOrderRequest request, String username){
        PurchaseOrder order = PurchaseOrder.builder()
                .orderNo("TMP-" + UUID.randomUUID().toString().substring(0, 8)) // 임시값
                .supplierName(request.getSupplierName())
                .orderedBy(username)
                .expectedDate(request.getExpectedDate())
                .memo(request.getMemo())
                .build();
        addItems(order, request.getItems());
        orderRepository.save(order);

        order.assignOrderNo("PO-" + LocalDate.now().format(DateTimeFormatter.ISO_DATE)
        + "-" + String.format("%05d", order.getId()));
        record(order, null, OrderStatus.DRAFT, username, null);
        return order.getId();
    }

    @Transactional
    public  void update(Long id ,PurchaseOrderRequest request, String username){
        PurchaseOrder order = getForUpdate(id);
        requireOrderer(order, username);
        order.updateDraft(request.getSupplierName(), request.getExpectedDate(), request.getMemo());
        order.clearItems();
        addItems(order, request.getItems());
    }

    /* 상태 전이 */

    @Transactional
    public void submit(Long id, String username){
        PurchaseOrder order = getForUpdate(id);
        requireOrderer(order, username);
        transition(order, username, null, order::submit);
    }

    @Transactional
    public void approve(Long id, String username){
        PurchaseOrder order = getForUpdate(id);
        transition(order, username, null, () -> order.approve(username));
    }

    @Transactional
    public void reject(Long id, String reason, String username){
        PurchaseOrder order = getForUpdate(id);
        transition(order, username, reason, ()-> order.reject(username, reason));
    }

    @Transactional
    public void reopen(Long id, String username){
        PurchaseOrder order = getForUpdate(id);
        requireOrderer(order, username);
        transition(order, username, null, order::reopen);
    }

    @Transactional
    public void cancel(Long id, String username, boolean admin){
        PurchaseOrder order = getForUpdate(id);
        if(!admin){
            requireOrderer(order, username);
        }
        transition(order, username, null, order::cancel);
    }


    /* 내부 메서드 */
    private PurchaseOrder getForUpdate(Long id){
        return orderRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
    }

    private void requireOrderer(PurchaseOrder order, String username){
        if (!order.getOrderedBy().equals(username)){
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
    }

    private void transition(PurchaseOrder order, String username, String reason, Runnable action){
        OrderStatus from = order.getStatus();
        action.run();
        record(order, from, order.getStatus(), username, reason);
    }

    private void record(PurchaseOrder order, OrderStatus from, OrderStatus to, String username, String reason){
        historyRepository.save(PurchaseOrderStatusHistory.builder()
                        .order(order).fromStatus(from).toStatus(to).changedBy(username).reason(reason)
                .build());
    }

    private void addItems(PurchaseOrder order, List<PurchaseOrderRequest.Line> lines){
        Set<Long> ids = new HashSet<>();
        for (PurchaseOrderRequest.Line line : lines){
            if(!ids.add(line.getItemId())){
                throw new BusinessException(ErrorCode.INVALID_INPUT);
            }
        }
        Map<Long, Item> itemMap = itemRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));

        for (PurchaseOrderRequest.Line line : lines){
            Item item = itemMap.get(line.getItemId());
            if(item == null){
                throw new BusinessException(ErrorCode.ITEM_NOT_FOUND);
            }
            if(!"Y".equals(item.getUseYn())){
                throw new BusinessException(ErrorCode.INVALID_INPUT); // 미사용 품목
            }
            order.addItem(item, line.getQuantity(), line.getUnitPrice());
        }
    }

}
