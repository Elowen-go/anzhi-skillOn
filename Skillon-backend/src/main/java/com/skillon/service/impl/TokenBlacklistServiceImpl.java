package com.skillon.service.impl;

import com.skillon.service.TokenBlacklistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Token黑名单服务实现类
 * 使用Redis存储已登出的token
 */
@Service
public class TokenBlacklistServiceImpl implements TokenBlacklistService {

    /**
     * Redis key前缀
     */
    private static final String BLACKLIST_KEY_PREFIX = "token:blacklist:";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 将token添加到黑名单
     * @param token JWT token
     * @param expirationMillis 过期时间（毫秒）
     */
    @Override
    public void addToBlacklist(String token, long expirationMillis) {
        String key = BLACKLIST_KEY_PREFIX + token;
        redisTemplate.opsForValue().set(key, "1", expirationMillis, TimeUnit.MILLISECONDS);
    }

    /**
     * 检查token是否在黑名单中
     * @param token JWT token
     * @return true表示在黑名单中
     */
    @Override
    public boolean isBlacklisted(String token) {
        String key = BLACKLIST_KEY_PREFIX + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
}
