package com.eruption.eruption.product.controller;

import com.eruption.eruption.global.exception.ApiResponse;
import com.eruption.eruption.product.dto.ProductDetailResponse;
import com.eruption.eruption.product.dto.ProductListResponse;
import com.eruption.eruption.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    // 굿즈 목록조회
    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductListResponse>>> getProducts() {
            return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.ok(productService.getProductList()));
    }
    // 굿즈 상세조회
    @GetMapping("/{productId}")
    public ResponseEntity<ApiResponse<ProductDetailResponse>> getProductDetail(
            @PathVariable Long productId) {
            return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.ok(productService.getProductDetail(productId)));
    }


}
