package com.test.purchase.v1.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Entity
public class Orders {
    private static final long MINIMUM_FREE_DELIVERY = 50000L;
    private static final long DELIVERY_FEE = 2500L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="orders_id")
    private Long ordersId;

    @Column(name="order_date")
    private LocalDateTime orderDate;

    @Column(name="total_price")
    private long totalPrice;

    public void setTotalPrice(long totalPrice) {
        // 5만원 미만일 경우 배송비 4500원 추가
        this.totalPrice = totalPrice < MINIMUM_FREE_DELIVERY
                ? totalPrice + DELIVERY_FEE
                : totalPrice;
    }
}
