package com.eruption.eruption.product.repository;

import com.eruption.eruption.product.entity.ProductOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductOptionRepository extends JpaRepository<ProductOption, Long> {
        List<ProductOption> findByProductId(Long productId);
        @Query("select o from ProductOption o join fetch o.product where o.id in :ids")
        List<ProductOption> findAllWithProductByIdIn(@Param("ids") List<Long> ids);
}

