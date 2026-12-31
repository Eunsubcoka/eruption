package com.eruption.eruption;

import com.eruption.eruption.product.entity.Product;
import com.eruption.eruption.product.entity.ProductOption;
import com.eruption.eruption.product.repository.ProductOptionRepository;
import com.eruption.eruption.product.repository.ProductRepository;
import com.eruption.eruption.order.dto.CreateOrderRequest;
import com.eruption.eruption.order.repository.OrderItemRepository;
import com.eruption.eruption.order.repository.OrdersRepository;
import com.eruption.eruption.order.service.OrderService;
import com.eruption.eruption.user.entity.User;
import com.eruption.eruption.user.enums.UserRole;
import com.eruption.eruption.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
public class StockConcurrencyTest  {
    @Autowired
    OrderService orderService;
    @Autowired
    UserRepository userRepository;
    @Autowired
    ProductRepository productRepository;
    @Autowired
    ProductOptionRepository productOptionRepository;
    @Autowired
    OrdersRepository ordersRepository;
    @Autowired
    OrderItemRepository orderItemRepository;
    @Value("${spring.datasource.url}")
    String dbUrl;

    Long userId;
    Long optionId;

    @BeforeEach
    void setUp() {
        // 안전장치: 개발 DB를 가리키면 즉시 중단
        assertThat(dbUrl).contains("eruption_test");

        User user = userRepository.save(User.builder()
                .email("test1@test.com").password("qwer1234")
                .name("Eun").role(UserRole.ROLE_USER).build());

        Product product = productRepository.save(Product.builder()
                .title("우사기").description("한정 굿즈")
                .reservationStartAt(LocalDateTime.now().minusDays(1))
                .reservationEndAt(LocalDateTime.now().plusDays(30)).build());

        ProductOption option = productOptionRepository.save(ProductOption.builder()
                .product(product).name("우사기 마우스")
                .price(30000).stockQty(10).maxQty(1).build());

        userId = user.getId();
        optionId = option.getId();

    }

    @AfterEach
    void tearDown() {
        orderItemRepository.deleteAll();
        ordersRepository.deleteAll();
        productOptionRepository.deleteAll();
        productRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void 한_번_주문하면_재고가_하나_줄어든다() {
        CreateOrderRequest request = new CreateOrderRequest(
                List.of(new CreateOrderRequest.OrderItemRequest(optionId, 1)));
        // when: 위 request로 createOrder 1회
        orderService.createOrder(userId, request);
        // then: productOptionRepository.findById(optionId)로 새로 조회 → 재고 9
        ProductOption productOption = productOptionRepository.findById(optionId).orElseThrow();
        assertThat(productOption.getStockQty()).isEqualTo(9);

    }
    @RepeatedTest(100)
    void 여러_명이_주문하면_어떻게_되는지() throws InterruptedException {
        CreateOrderRequest request = new CreateOrderRequest(
                List.of(new CreateOrderRequest.OrderItemRequest(optionId, 1)));
        // 스레드 100
        ExecutorService pool = Executors.newFixedThreadPool(100);

        CountDownLatch ready = new CountDownLatch(100);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(100);
        AtomicInteger success = new AtomicInteger(0);
        ConcurrentHashMap<String, AtomicInteger> errors = new ConcurrentHashMap<>();

        for (int i = 0; i < 100; i++) {
            pool.submit(() -> {
                try {
                    ready.countDown();
                    start.await();
                    orderService.createOrder(userId, request);
                    success.incrementAndGet();
                }
                catch (Exception e){
                    errors.computeIfAbsent(e.getClass().getSimpleName()+" "+e.getCause(), k -> new AtomicInteger())
                            .incrementAndGet();
                }
                finally {
                    done.countDown();
                }
            });
        }
        // 진행
        ready.await(5, TimeUnit.SECONDS);
        start.countDown();                 // 출발!
        boolean finished = done.await(60,TimeUnit.SECONDS);
        pool.shutdown();

// 검증
        ProductOption productOption = productOptionRepository.findById(optionId).orElseThrow();
        System.out.println("finished : " + finished);
        System.out.println(errors);
        System.out.println("성공: "+success.get()+ "최종 재고:" +productOption.getStockQty()+" 주문수 : " + ordersRepository.count());
        int failTotal = errors.values().stream().mapToInt(AtomicInteger::get).sum();
        assertThat(success.get() + failTotal).isEqualTo(100);


    }

}

