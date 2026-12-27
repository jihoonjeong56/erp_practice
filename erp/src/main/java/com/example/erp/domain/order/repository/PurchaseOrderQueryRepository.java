package com.example.erp.domain.order;

import com.example.erp.domain.order.dto.PurchaseOrderSearchCondition;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

import static com.example.erp.domain.order.QPurchaseOrder.purchaseOrder;

@Repository
@RequiredArgsConstructor
public class PurchaseOrderQueryRepository {

    private final JPAQueryFactory queryFactory;

    public Page<PurchaseOrder> search(PurchaseOrderSearchCondition cond, Pageable pageable) {
        List<PurchaseOrder> content = queryFactory
                .selectFrom(purchaseOrder)
                .where(keywordContains(cond.keyword()), statusEq(cond.status()))
                .orderBy(purchaseOrder.id.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        JPAQuery<Long> countQuery = queryFactory
                .select(purchaseOrder.count())
                .from(purchaseOrder)
                .where(keywordContains(cond.keyword()), statusEq(cond.status()));

        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }

    private BooleanExpression keywordContains(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return null;
        }
        String kw = keyword.trim();
        return purchaseOrder.orderNo.containsIgnoreCase(kw)
                .or(purchaseOrder.supplierName.containsIgnoreCase(kw));
    }

    private BooleanExpression statusEq(OrderStatus status) {
        return status != null ? purchaseOrder.status.eq(status) : null;
    }
}