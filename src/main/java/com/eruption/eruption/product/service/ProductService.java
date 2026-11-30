package com.eruption.eruption.product.service;

import com.eruption.eruption.global.exception.BusinessException;
import com.eruption.eruption.global.exception.ErrorCode;
import com.eruption.eruption.product.dto.ProductDetailResponse;
import com.eruption.eruption.product.dto.ProductListResponse;
import com.eruption.eruption.product.entity.Product;
import com.eruption.eruption.product.entity.ProductOption;
import com.eruption.eruption.product.repository.ProductOptionRepository;
import com.eruption.eruption.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductOptionRepository productOptionRepository;

    // 굿즈 리스트 조회
    @Transactional(readOnly = true)
    public List<ProductListResponse> getProductList() {
        return productRepository.findAll().stream()
                .map(ProductListResponse::from)
                .toList();
    }

    // 굿즈 디테일 조회(굿즈와 굿즈 옵션을 담아서)
    @Transactional(readOnly = true)
    public ProductDetailResponse getProductDetail(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
        List<ProductOption> options = productOptionRepository.findByProductId(productId);

        return ProductDetailResponse.of(product,options);
    }
}
