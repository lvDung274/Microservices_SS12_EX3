package com.example.productservice.configs;

import com.example.productservice.models.dto.res.ProductRes;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

import java.time.Duration;

@Configuration
public class RedisConfig {
    public static final String CACHE_PRODUCTS = "products";

    // Cache "products": TTL lấy từ application.yaml, value lưu dạng JSON để dễ đọc bằng redis-cli
    @Bean
    public RedisCacheManagerBuilderCustomizer productCacheCustomizer(
            @Value("${spring.cache.redis.time-to-live}") Duration timeToLive) {
        return builder -> builder.withCacheConfiguration(
                CACHE_PRODUCTS,
                RedisCacheConfiguration.defaultCacheConfig()
                        .entryTtl(timeToLive)
                        .serializeValuesWith(SerializationPair.fromSerializer(
                                new JacksonJsonRedisSerializer<>(ProductRes.class)))
        );
    }
}
