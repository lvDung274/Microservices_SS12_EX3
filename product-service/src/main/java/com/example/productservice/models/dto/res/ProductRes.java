package com.example.productservice.models.dto.res;

import com.example.productservice.models.entities.Product;

public record ProductRes(
        Long id,
        String name,
        String description,
        String imageUrl,
        Double price,
        Integer stock
) {
    public static ProductRes from(Product product) {
        return new ProductRes(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getImageUrl(),
                product.getPrice(),
                product.getStock()
        );
    }
}
