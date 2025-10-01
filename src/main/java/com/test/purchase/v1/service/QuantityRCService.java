package com.test.purchase.v1.service;

import com.test.purchase.common.exceptions.Exceptions;
import com.test.purchase.v1.entity.Product;
import com.test.purchase.v1.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class QuantityRCService {

    private final ProductRepository productRepository;

    /**
     * 재시도 로직 포함 상품 재고 차감
     * @param productId
     * @param quantity
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void decrease(Long productId, long quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new Exceptions.NotFoundProductException("상품을 찾을 수 없습니다. ID: " + productId));
        product.decreaseQuantity(quantity);
    }
}