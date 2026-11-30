package com.eruption.eruption.product.dto;

import com.eruption.eruption.product.entity.Product;
import com.eruption.eruption.product.entity.ProductOption;

import java.time.LocalDateTime;
import java.util.List;

public record ProductDetailResponse(Long id, String title, String description,
                                  LocalDateTime reservationStartAt, LocalDateTime reservationEndAt,
                                  List<ProductOptionResponse> options) {

    public static ProductDetailResponse of(Product product, List<ProductOption> options) {
        List<ProductOptionResponse> optionResponses = options.stream()
                .map(ProductOptionResponse::from).toList();

        return new ProductDetailResponse(product.getId(),
                product.getTitle(),
                product.getDescription(),
                product.getReservationStartAt(),
                product.getReservationEndAt(),
                optionResponses);
    }
}
