package com.eruption.eruption.order.dto;

import com.eruption.eruption.order.entity.OrderItem;

public record OrderItemResponse(Long productId, String productTitle, Long optionId,
                                String optionName, int qty, int price, int lineAmt) {

    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(item.getProductOption().getProduct().getId(), item.getProductOption().getProduct().getTitle(),
                item.getProductOption().getId(), item.getProductOption().getName(), item.getQty(), item.getPrice(),
                item.getPrice() * item.getQty());
    }
}
