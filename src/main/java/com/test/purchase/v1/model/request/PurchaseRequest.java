package com.test.purchase.v1.model.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public class PurchaseRequest {
    @NotEmpty(message = "구매할 상품 목록은 비어있을 수 없습니다.")
    @Valid
    @Builder.Default // 빌더 사용 시 ArrayList로 초기화하도록 설정
    private List<PurchaseProduct> purchaseProduct = new ArrayList<>();

    @Getter
    @Builder
    @NoArgsConstructor(access = AccessLevel.PROTECTED)
    @AllArgsConstructor(access = AccessLevel.PROTECTED)
    public static class PurchaseProduct {
        @NotNull(message = "상품 아이디는 필수값입니다.")
        @Min(value = 1, message = "상품 아이디는 1 이상이어야 합니다.")
        private Long productId;

        @NotNull(message = "상품 수량은 필수값입니다.")
        @Min(value = 1, message = "상품 수량은 1개 이상이어야 합니다.")
        private Long quantity;
    }

    @JsonIgnore
    public List<Long> getProductIds() {
        return purchaseProduct.stream()
            .map(PurchaseProduct::getProductId).toList();
    }
}