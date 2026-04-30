package com.skillon.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtils {

    private static String secret;
    private static long expiration;

    /**
     * 设置JWT密钥
     * @param secret 密钥
     */
    @Value("${jwt.secret}")
    public void setSecret(String secret) {
        JwtUtils.secret = secret;
    }

    /**
     * 设置JWT过期时间
     * @param expiration 过期时间（毫秒）
     */
    @Value("${jwt.expiration}")
    public void setExpiration(long expiration) {
        JwtUtils.expiration = expiration;
    }

    /**
     * 获取JWT签名密钥
     * @return 签名密钥
     */
    private static SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成JWT token
     * @param username 用户名
     * @param role 角色
     * @return JWT token
     */
    public static String generateToken(String username, Integer role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * 从token中获取角色
     * @param token JWT token
     * @return 角色
     */
    public static Integer getRoleFromToken(String token) {
        return getClaimsFromToken(token).get("role", Integer.class);
    }

    /**
     * 从token中获取用户名
     * @param token JWT token
     * @return 用户名
     */
    public static Claims getClaimsFromToken(String token) {
        return Jwts.parser()
            .verifyWith(getSigningKey())   
            .build()
            .parseSignedClaims(token)      
            .getPayload();                 
    }

    /**
     * 从token中获取用户名
     * @param token JWT token
     * @return 用户名
     */
    public static String getUsernameFromToken(String token) {
        return getClaimsFromToken(token).getSubject();
    }

    /**
     * 验证token是否过期
     * @param token JWT token
     * @return 是否过期
     */
    public static boolean isTokenExpired(String token) {
        return getClaimsFromToken(token).getExpiration().before(new Date());
    }

    /**
     * 验证token是否有效
     * @param token JWT token
     * @param username 用户名
     * @return 是否有效
     */
    public static boolean validateToken(String token, String username) {
        return username.equals(getUsernameFromToken(token)) && !isTokenExpired(token);
    }

    /**
     * 获取token的剩余有效时间
     * @param token JWT token
     * @return 剩余时间（毫秒）
     */
    public static long getRemainingTimeMillis(String token) {
        Date expiration = getClaimsFromToken(token).getExpiration();
        return expiration.getTime() - System.currentTimeMillis();
    }
}