package com.eruption.eruption.product.service;


import com.eruption.eruption.global.exception.BusinessException;
import com.eruption.eruption.product.dto.ProductDetailResponse;
import com.eruption.eruption.product.entity.Product;
import com.eruption.eruption.product.entity.ProductOption;
import com.eruption.eruption.product.repository.ProductOptionRepository;
import com.eruption.eruption.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    ProductRepository productRepository;
    @InjectMocks
    ProductService productService;
    @Mock
    ProductOptionRepository productOptionRepository;


    @Test
    void 굿즈_상세조회시_굿즈정보와_옵션목록이_함께_반환된다() {
        // given
        Product product = Product.builder()
                .title("테스트 굿즈")
                .description("설명")
                .reservationStartAt(LocalDateTime.now())
                .reservationEndAt(LocalDateTime.now().plusDays(7))
                .build();

        ProductOption option1 = ProductOption.builder()
                .product(product).name("기본 옵션").price(15000).stockQty(10).maxQty(2).build();
        ProductOption option2 = ProductOption.builder()
                .product(product).name("한정 옵션").price(25000).stockQty(1).maxQty(1).build();

        given(productRepository.findById(1L)).willReturn(Optional.of(product));
        given(productOptionRepository.findByProductId(1L)).willReturn(List.of(option1, option2));

        // when
        ProductDetailResponse response = productService.getProductDetail(1L);

        // then
        assertThat(response.title()).isEqualTo("테스트 굿즈");
        assertThat(response.options()).hasSize(2);
        assertThat(response.options().get(0).name()).isEqualTo("기본 옵션");
    }
    @Test
    void 없는_굿즈를_조회하면_예외가_발생한다(){
        // given
        given(productRepository.findById(999L)).willReturn(Optional.empty());

        // when 없는 굿즈 조회
        assertThatThrownBy(() ->
                productService.getProductDetail(999L))
                .isInstanceOf(BusinessException.class);
        // then
    }

}
