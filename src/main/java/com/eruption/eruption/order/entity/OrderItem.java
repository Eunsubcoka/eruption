package com.eruption.eruption.order.entity;

import com.eruption.eruption.global.common.BaseTimeEntity;
import com.eruption.eruption.product.entity.ProductOption;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderItem extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_option_id")
    private ProductOption productOption;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id")
    private Orders orders;

    @Column(nullable = false)
    private int qty;

    @Column(nullable = false)
    private int price;


    @Builder
    public OrderItem(ProductOption productOption, int qty, int price) {
        this.productOption = productOption;
        this.qty = qty;
        this.price = price;
    }

    public void assignOrders(Orders orders) {
        this.orders = orders;
    }
}