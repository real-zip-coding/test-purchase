package com.test.purchase.v1.repository;

import com.test.purchase.v1.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
