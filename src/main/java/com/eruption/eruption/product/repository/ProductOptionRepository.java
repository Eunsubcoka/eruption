package com.eruption.eruption.product.repository;

import com.eruption.eruption.product.entity.ProductOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductOptionRepository extends JpaRepository<ProductOption, Long> {
        List<ProductOption> findByProductId(Long productId);
        @Query("select o from ProductOption o join fetch o.product where o.id in :ids order by o.id")
        List<ProductOption> findAllWithProductByIdIn(@Param("ids") List<Long> ids);
        @Modifying
        @Query("update ProductOption o set o.stockQty = o.stockQty - :qty " +
                "where o.id = :id and o.stockQty >= :qty")
        int decreaseStock(@Param("id") Long id, @Param("qty") int qty);
        @Query("select o.stockQty from ProductOption o where o.id = :id")
        Optional<Integer> findStockQtyById(@Param("id") Long id);
}

