package com.test.purchase.v1.model.dto;

import com.test.purchase.v1.entity.Product;
import com.test.purchase.v1.model.request.PurchaseRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseDTO {
    private List<PurchaseMapper> purchaseList;

    @Getter
    @Builder
    public static class PurchaseMapper {
        Product product;
        Long quantity;
    }

    /**
     * PurchaseRequest와 상품 목록을 받아서 PurchaseDTO로 변환.
     * @param request 구매 요청 정보
     * @param products 상품 목록
     * @return PurchaseDTO 객체
     * @throws IllegalArgumentException 유효하지 않은 상품 ID가 포함된 경우
     */
    public static PurchaseDTO from(PurchaseRequest request, List<Product> products) {
        List<PurchaseMapper> purchaseMappers = request.getPurchaseProduct().stream()
            .map(purchaseProduct -> PurchaseMapper.builder()
                .product(
                    products.stream()
                        .filter(product -> product.getProductId().equals(purchaseProduct.getProductId()))
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("Invalid product ID: " + purchaseProduct.getProductId()))
                ).quantity(purchaseProduct.getQuantity())
                .build()
            )
            .toList();

        return PurchaseDTO.builder()
            .purchaseList(purchaseMappers)
            .build();
    }
}
