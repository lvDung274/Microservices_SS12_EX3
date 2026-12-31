package com.example.productservice.models.services.impl;

import com.example.productservice.configs.ProductLock;
import com.example.productservice.configs.RedisConfig;
import com.example.productservice.exceptions.HttpConflictException;
import com.example.productservice.exceptions.HttpNotFoundException;
import com.example.productservice.models.dto.req.ProductReq;
import com.example.productservice.models.dto.res.ProductRes;
import com.example.productservice.models.entities.Product;
import com.example.productservice.models.entities.PurchaseOrder;
import com.example.productservice.models.repositories.ProductRepository;
import com.example.productservice.models.repositories.PurchaseOrderRepository;
import com.example.productservice.models.services.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final ProductLock productLock;
    private final TransactionTemplate transactionTemplate;

    @Value("${app.db-delay-ms:0}")
    private long dbDelayMs;

    @Override
    public ProductRes createProduct(ProductReq req) {
        Product product = new Product();
        apply(product, req);
        return ProductRes.from(productRepository.save(product));
    }

    // Key trong redis: products::{id}. Có cache thì không chạy vào thân hàm.
    // sync = true: khi cache hết hạn, chỉ 1 luồng đọc DB, các luồng khác chờ (trong cùng 1 instance)
    @Override
    @Cacheable(value = RedisConfig.CACHE_PRODUCTS, key = "#id", sync = true)
    public ProductRes findById(Long id) {
        log.info("Cache miss -> đọc DB, productId = {}", id);
        simulateSlowQuery();
        return ProductRes.from(getProduct(id));
    }

    // Xóa cache sau khi lưu DB thành công, lần đọc sau sẽ nạp dữ liệu mới
    @Override
    @CacheEvict(value = RedisConfig.CACHE_PRODUCTS, key = "#id")
    public ProductRes updateProduct(Long id, ProductReq req) {
        // Cùng khóa với lúc mua, tránh ghi đè lên số lượng vừa bị trừ
        return productLock.execute(id, () -> {
            Product product = getProduct(id);
            apply(product, req);
            return ProductRes.from(productRepository.save(product));
        });
    }

    // Giành khóa -> kiểm tra tồn kho -> trừ kho và ghi đơn -> commit -> mở khóa
    // Không đặt @Transactional ở đây, vì khi đó khóa được mở trước khi dữ liệu commit
    @Override
    @CacheEvict(value = RedisConfig.CACHE_PRODUCTS, key = "#id")
    public PurchaseOrder buyProduct(Long id) {
        return productLock.execute(id, () -> transactionTemplate.execute(status -> {
            Product product = getProduct(id);
            if (product.getStock() == null || product.getStock() <= 0) {
                throw new HttpConflictException("Sản phẩm đã hết hàng");
            }
            product.setStock(product.getStock() - 1);
            productRepository.save(product);
            return purchaseOrderRepository.save(new PurchaseOrder(null, id));
        }));
    }

    @Override
    public long countOrders(Long id) {
        return purchaseOrderRepository.countByProductId(id);
    }

    @Override
    @CacheEvict(value = RedisConfig.CACHE_PRODUCTS, key = "#id")
    public void deleteProduct(Long id) {
        productRepository.delete(getProduct(id));
    }

    private Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new HttpNotFoundException("Product not found with id = " + id));
    }

    private void apply(Product product, ProductReq req) {
        product.setName(req.name());
        product.setDescription(req.description());
        product.setImageUrl(req.imageUrl());
        product.setPrice(req.price());
        product.setStock(req.stock());
    }

    private void simulateSlowQuery() {
        try {
            Thread.sleep(dbDelayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
