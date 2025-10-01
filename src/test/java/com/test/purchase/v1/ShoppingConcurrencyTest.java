package com.test.purchase.v1; // 패키지 경로 수정

import com.test.purchase.v1.entity.Product;
import com.test.purchase.v1.model.request.PurchaseRequest;
import com.test.purchase.v1.repository.OrderProductRepository;
import com.test.purchase.v1.repository.OrderRepository;
import com.test.purchase.v1.repository.ProductRepository;
import com.test.purchase.v1.service.ShopService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class ShoppingConcurrencyTest {
    @Autowired
    private ShopService shopService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderProductRepository orderProductRepository;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = productRepository.saveAndFlush(
                    Product.builder()
                        .name("테스트 상품")
                        .price(10000L)
                        .quantity(100L)
                        .build()
                );
    }

    @AfterEach
    void tearDown() {
        // 테스트 데이터 정리
        orderProductRepository.deleteAllInBatch();
        orderRepository.deleteAllInBatch();
        productRepository.deleteAllInBatch();
    }

    @Test
    @DisplayName("상품 동시 주문 시 재고 차감 테스트")
    void concurrentPurchase_DecreaseQuantity_Test() throws InterruptedException {
        int threadCount = 150;
        ExecutorService executorService = Executors.newFixedThreadPool(5);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger failureCount = new AtomicInteger(0);

        // when
        for (int i = 0; i < threadCount; i++) {
            executorService.submit(() -> {
                try {
                    PurchaseRequest.PurchaseProduct purchaseProduct = PurchaseRequest.PurchaseProduct.builder()
                            .productId(testProduct.getProductId())
                            .quantity(1L)
                            .build();
                    PurchaseRequest request = PurchaseRequest.builder()
                            .purchaseProduct(List.of(purchaseProduct))
                            .build();
                    shopService.processPurchase(request);
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }
        latch.await();
        executorService.shutdown();

        Product resultProduct = productRepository.findById(testProduct.getProductId()).orElseThrow();

        // 최종 재고가 0인지 확인
        assertThat(resultProduct.getQuantity()).isZero();
        // 재고(50)를 초과한 요청(50)만큼 실패했는지 확인
        assertThat(failureCount.get()).isEqualTo(50);
    }
}