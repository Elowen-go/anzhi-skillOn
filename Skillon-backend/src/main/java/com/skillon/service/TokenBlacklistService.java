package com.skillon.service;

/**
 * Token黑名单服务接口
 * 用于管理已登出用户的token
 */
public interface TokenBlacklistService {
    
    /**
     * 将token添加到黑名单
     * @param token JWT token
     * @param expirationMillis 过期时间（毫秒）
     */
    void addToBlacklist(String token, long expirationMillis);
    
    /**
     * 检查token是否在黑名单中
     * @param token JWT token
     * @return true表示在黑名单中
     */
    boolean isBlacklisted(String token);
}
