package com.example.productservice.models.entities;

import jakarta.persistence.*;
import lombok.*;

// Mỗi lần mua thành công ghi 1 đơn, dùng để đối chiếu với tồn kho
@Entity
@Table(name = "purchase_orders")
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class PurchaseOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id")
    private Long productId;
}
