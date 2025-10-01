package com.test.purchase.v1.repository;

import com.test.purchase.v1.entity.Orders;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Orders, Long> {
}
