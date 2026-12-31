package com.example.productservice.models.repositories;

import com.example.productservice.models.entities.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    long countByProductId(Long productId);
}
