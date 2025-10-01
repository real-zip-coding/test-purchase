package com.test.purchase.v1.entity;

import jakarta.persistence.*;
import com.test.purchase.common.exceptions.Exceptions;
import lombok.*;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Entity
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="product_id")
    private Long productId;

    private String name;

    private long price;

    private long quantity;

    @Version
    private Long version;

    public void decreaseQuantity(long quantity) {
        if (this.quantity - quantity < 0)
            throw new Exceptions.NotEnoughQuantityException("재고가 부족합니다.");

        this.quantity -= quantity;
    }
}
