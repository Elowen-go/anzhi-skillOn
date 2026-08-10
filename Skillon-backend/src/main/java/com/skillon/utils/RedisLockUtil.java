package com.skillon.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class RedisLockUtil {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String LOCK_PREFIX = "lock:";

    /**
     * 尝试获取锁
     *
     * @param lockKey 锁的key
     * @param timeoutSeconds 锁的过期时间（秒）
     * @return 是否获取成功
     */
    public boolean tryLock(String lockKey, long timeoutSeconds) {
        String key = LOCK_PREFIX + lockKey;
        // 使用Redis的SETNX命令（SET if Not eXists）
        // setIfAbsent 对应 SETNX
        try {
            Boolean success = redisTemplate.opsForValue().setIfAbsent(key, "1", timeoutSeconds, TimeUnit.SECONDS);
            return Boolean.TRUE.equals(success);
        } catch (RuntimeException ex) {
            log.warn("Redis lock unavailable, skipping distributed job: {}", lockKey);
            return false;
        }
    }

    /**
     * 释放锁
     *
     * @param lockKey 锁的key
     */
    public void unlock(String lockKey) {
        String key = LOCK_PREFIX + lockKey;
        try {
            redisTemplate.delete(key);
        } catch (RuntimeException ex) {
            log.debug("Redis lock release failed: {}", lockKey, ex);
        }
    }
}
