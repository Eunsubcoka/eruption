package com.eruption.eruption.product.entity;

import com.eruption.eruption.global.common.BaseTimeEntity;
import com.eruption.eruption.global.exception.BusinessException;
import com.eruption.eruption.global.exception.ErrorCode;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductOption extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int price;

    @Column(nullable = false)
    private int stockQty;

    @Column(nullable = false)
    private int maxQty;

    public void decreaseStock(int qty) {
        if(qty <= 0) throw new BusinessException(ErrorCode.INVALID_INPUT);
        if(qty > maxQty) throw new BusinessException(ErrorCode.EXCEED_MAX_QTY);
        if(stockQty < qty) throw new BusinessException(ErrorCode.OUT_OF_STOCK);
        this.stockQty -= qty;
    }

    @Builder
    public ProductOption(Product product, String name, int price,
                       int stockQty, int maxQty) {
        this.product = product;
        this.name = name;
        this.price = price;
        this.stockQty = stockQty;
        this.maxQty = maxQty;

    }
}