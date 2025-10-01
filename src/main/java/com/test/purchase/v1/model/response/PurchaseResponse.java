package com.test.purchase.v1.model.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.test.purchase.v1.entity.OrderProduct;
import com.test.purchase.v1.entity.Orders;
import com.test.purchase.v1.entity.Product;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class PurchaseResponse {
    private final Long ordersId;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private final LocalDateTime orderDate;
    private final List<PurchaseItem> purchaseList;
    private final long totalPrice;

    @Builder
    private record PurchaseItem(Long productId, String productName, long quantity, long price) {}

    public static PurchaseResponse from(Orders orders, List<OrderProduct> orderProductList) {
        return PurchaseResponse.builder()
                .ordersId(orders.getOrdersId())
                .orderDate(orders.getOrderDate())
                .purchaseList(
                    orderProductList.stream()
                        .map(orderProduct -> {
                            Product product = orderProduct.getProduct();
                            return PurchaseItem.builder()
                                    .productId(product.getProductId())
                                    .productName(product.getName())
                                    .quantity(orderProduct.getQuantity())
                                    .price(product.getPrice())
                                    .build();
                        })
                        .toList()
                )
                .totalPrice(orders.getTotalPrice())
            .build();
    }
}
