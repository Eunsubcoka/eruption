package com.eruption.eruption.product.repository;

import com.eruption.eruption.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ProductRepository extends JpaRepository<Product, Long> {
}
