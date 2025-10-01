package com.test.purchase.v1.service;

import jakarta.persistence.OptimisticLockException;
import com.test.purchase.common.exceptions.Exceptions;
import com.test.purchase.v1.entity.OrderProduct;
import com.test.purchase.v1.entity.Orders;
import com.test.purchase.v1.entity.Product;
import com.test.purchase.v1.model.dto.PurchaseDTO;
import com.test.purchase.v1.model.request.PurchaseRequest;
import com.test.purchase.v1.model.response.ProductResponse;
import com.test.purchase.v1.model.response.PurchaseResponse;
import com.test.purchase.v1.repository.OrderProductRepository;
import com.test.purchase.v1.repository.OrderRepository;
import com.test.purchase.v1.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@Service
public class ShopService {
    // Repository
    private final ProductRepository productRepository;
    private final OrderProductRepository orderProductRepository;
    private final OrderRepository orderRepository;
    private final QuantityRCService quantityRCService;

    private static final int MAX_RETRIES = 3;

    public List<ProductResponse> getProductList() {
        return productRepository.findAll().stream()
                .map(ProductResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public PurchaseResponse processPurchase(PurchaseRequest purchaseRequest) {
        List<Long> productIds = purchaseRequest.getProductIds();
        List<Product> products = productRepository.findAllById(productIds);

        if (products.size() != productIds.size())
            throw new Exceptions.NotFoundProductException("요청한 상품을 찾을 수 없습니다");

        PurchaseDTO purchaseDTO = PurchaseDTO.from(purchaseRequest, products);

        // 재고 차감 선처리 (재시도 로직 포함)
        for (PurchaseDTO.PurchaseMapper purchaseMapper : purchaseDTO.getPurchaseList()) {
            purchaseProductWithRetry(purchaseMapper.getProduct().getProductId(), purchaseMapper.getQuantity());
        }

        // 주문 생성
        Orders orders = Orders.builder()
                .orderDate(LocalDateTime.now())
                .build();

        List<OrderProduct> orderProductList = new ArrayList<>();
        long totalPrice = this.createOrderProducts(orders, purchaseDTO, orderProductList);

        orders.setTotalPrice(totalPrice);
        orderRepository.save(orders);

        if(!ObjectUtils.isEmpty(orderProductList))
            orderProductRepository.saveAll(orderProductList);

        return PurchaseResponse.from(orders, orderProductList);
    }

    /**
     * 구매 목록의 상품에 대한 주문 처리를 수행하고 총액을 계산합니다.
     * @param orders 주문 엔티티
     * @param purchaseDTO 구매 요청 DTO
     * @param orderProductList 생성된 주문-상품 목록을 담을 리스트
     * @return 총 상품 주문 금액
     */
    private long createOrderProducts(Orders orders, PurchaseDTO purchaseDTO, List<OrderProduct> orderProductList) {
        long totalPrice = 0;
        for (PurchaseDTO.PurchaseMapper purchaseMapper : purchaseDTO.getPurchaseList()) {
            long quantity = purchaseMapper.getQuantity();
            long price = purchaseMapper.getProduct().getPrice();

            orderProductList.add(
                    OrderProduct.builder()
                            .orders(orders)
                            .product(purchaseMapper.getProduct())
                            .orderPrice(price)
                            .quantity(quantity)
                            .build()
            );
            totalPrice += price * quantity;
        }
        return totalPrice;
    }

    /**
     * 주문 요청을 받아 재시도 로직을 포함하여 처리합니다.
     * @param productId 상품 ID
     * @param quantity 주문 수량
     */
    private void purchaseProductWithRetry(Long productId, long quantity) {
        int retryCnt = 0;
        while (true) {
            try {
                // 별도 서비스의 트랜잭션 메소드 호출
                quantityRCService.decrease(productId, quantity);
                return; // 성공 시 루프 종료
            } catch (ObjectOptimisticLockingFailureException | OptimisticLockException e) {
                retryCnt++;
                log.warn("재고 차감 중 충돌 발생 (시도 {}/{}) - 상품 ID: {}", retryCnt, MAX_RETRIES, productId);
                if (retryCnt >= MAX_RETRIES) {
                    throw new Exceptions.PurchaseFail("주문에 실패했습니다. 다시 시도해주세요. - 상품 ID: " + productId);
                }
                try {
                    Thread.sleep(50); // 충돌 회피를 위한 짧은 대기
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }
}
