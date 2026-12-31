package com.eruption.eruption.order.repository;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class StockRedisStore {
    private static final String PREFIX = "stock:";
    private final StringRedisTemplate redisTemplate;
    private final DefaultRedisScript<Long> decreaseScript;
    private final DefaultRedisScript<Long> increaseScript;

    public StockRedisStore(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.decreaseScript = new DefaultRedisScript<>();
        this.decreaseScript.setLocation(new ClassPathResource("scripts/decrease_stock.lua"));
        this.decreaseScript.setResultType(Long.class);
        this.increaseScript = new DefaultRedisScript<>();
        this.increaseScript.setLocation(new ClassPathResource("scripts/increase_stock.lua"));
        this.increaseScript.setResultType(Long.class);
    }

    public void initialize(Long optionId, int stock) {
        String key = PREFIX + optionId;
        redisTemplate.opsForValue().setIfAbsent(key, String.valueOf(stock));
    }   // 키가 없을 때만 저장
    public long decrease(Long optionId, int qty) {
        String key = PREFIX + optionId;
        Long result = redisTemplate.execute(decreaseScript, List.of(key), String.valueOf(qty));
        return Objects.requireNonNull(result);   // 1: 성공, 0: 품절, -1: 재고 정보 없음
    }    // 스크립트 실행
    public long increase(Long optionId, int qty) {
        String key = PREFIX + optionId;
        Long result = redisTemplate.execute(increaseScript, List.of(key), String.valueOf(qty));
        return Objects.requireNonNull(result);
    }       // 복구
}