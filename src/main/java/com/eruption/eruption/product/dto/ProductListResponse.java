package com.eruption.eruption.product.dto;

import com.eruption.eruption.product.entity.Product;

import java.time.LocalDateTime;

public record ProductListResponse(Long id, String title,
                                LocalDateTime reservationStartAt,
                                LocalDateTime reservationEndAt) {

    public static ProductListResponse from(Product product) {
        return new ProductListResponse(product.getId(), product.getTitle(),
                product.getReservationStartAt(), product.getReservationEndAt());
    }
}

