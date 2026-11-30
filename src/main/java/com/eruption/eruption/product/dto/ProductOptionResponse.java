package com.eruption.eruption.product.dto;


import com.eruption.eruption.product.entity.ProductOption;

public record ProductOptionResponse(Long id, String name, int price, int stockQty, int maxQty) {
    public static ProductOptionResponse from(ProductOption option) {
        return new ProductOptionResponse(option.getId(), option.getName(), option.getPrice(), option.getStockQty(), option.getMaxQty());
    }
}
