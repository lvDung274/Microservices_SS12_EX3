package com.example.productservice.configs;

import com.example.productservice.exceptions.LockBusyException;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

// Khóa phân tán theo sản phẩm: dùng chung cho mọi instance của product-service
@Component
@RequiredArgsConstructor
public class ProductLock {
    private static final long WAIT_SECONDS = 10;

    private final RedissonClient redissonClient;

    public <T> T execute(Long productId, Supplier<T> action) {
        RLock lock = redissonClient.getLock("lock:product:" + productId);
        try {
            // Không đặt leaseTime: watchdog của Redisson tự gia hạn khi đang xử lý,
            // nếu instance bị sập thì khóa tự hết hạn (mặc định 30 giây)
            if (!lock.tryLock(WAIT_SECONDS, TimeUnit.SECONDS)) {
                throw new LockBusyException("Hệ thống đang bận, vui lòng thử lại");
            }
            return action.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new LockBusyException("Yêu cầu bị gián đoạn, vui lòng thử lại");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
