package com.eruption.eruption.order.facade;

import com.eruption.eruption.global.exception.BusinessException;
import com.eruption.eruption.global.exception.ErrorCode;
import com.eruption.eruption.order.dto.CreateOrderRequest;
import com.eruption.eruption.order.dto.OrderResponse;
import com.eruption.eruption.order.repository.StockRedisStore;
import com.eruption.eruption.order.service.OrderService;
import com.eruption.eruption.product.repository.ProductOptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderFacade {

    private final OrderService orderService;
    private final StockRedisStore stockRedisStore;
    private final ProductOptionRepository productOptionRepository;

    public OrderResponse createOrder(Long userId, CreateOrderRequest createOrderRequest) {

        List<CreateOrderRequest.OrderItemRequest> decreased = new ArrayList<>();

        try {
            for (CreateOrderRequest.OrderItemRequest item : createOrderRequest.items()) {
                reserve(item.optionId(), item.qty());   // 실패하면 예외
                decreased.add(item);                    // 성공한 것만 기록
            }
            return orderService.createOrder(userId, createOrderRequest);
        } catch (RuntimeException e) {
            decreased.forEach(i -> stockRedisStore.increase(i.optionId(), i.qty()));
            throw e;
        }
    }

    private void reserve(Long optionId, Integer qty) {
        long result = stockRedisStore.decrease(optionId, qty);
        if (result == -1) {                                    // 키 없음
            int dbStock = productOptionRepository.findStockQtyById(optionId).orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_OPTION_NOT_FOUND));
            stockRedisStore.initialize(optionId, dbStock);     // SETNX
            result = stockRedisStore.decrease(optionId, qty);  // 한 번만 재시도
        }

        if (result == 0) throw new BusinessException(ErrorCode.OUT_OF_STOCK);
        if (result != 1) throw new IllegalStateException("Redis 재고 적재 실패: optionId=" + optionId);
    }
}

