package com.example.productservice.models.services;

import com.example.productservice.models.dto.req.ProductReq;
import com.example.productservice.models.dto.res.ProductRes;
import com.example.productservice.models.entities.PurchaseOrder;

public interface ProductService {
    // thêm mới
    ProductRes createProduct(ProductReq req);

    // lấy và lưu vào cache
    ProductRes findById(Long id);

    // cập nhật và xóa cache
    ProductRes updateProduct(Long id, ProductReq req);

    // xóa sản phẩm và cache
    void deleteProduct(Long id);

    // mua 1 sản phẩm (có khóa phân tán)
    PurchaseOrder buyProduct(Long id);

    // số đơn đã mua thành công
    long countOrders(Long id);
}
