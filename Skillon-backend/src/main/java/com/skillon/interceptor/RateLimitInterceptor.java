package com.skillon.interceptor;

import com.skillon.annotation.RateLimit;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

/**
 * API限流拦截器
 */
@Component
@Slf4j
public class RateLimitInterceptor implements HandlerInterceptor {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String RATE_LIMIT_PREFIX = "rate:limit:";

    /**
     * 拦截处理方法
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param handler 处理器对象
     * @return 是否继续处理（true表示继续，false表示中断）
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        Method method = handlerMethod.getMethod();
        RateLimit rateLimit = method.getAnnotation(RateLimit.class);
        if (rateLimit == null) {
            return true;
        }

        // 构建限流key（只按IP）
        String key = buildRateLimitKey(request, rateLimit);
        
        // 增加请求次数
        Long count;
        try {
            count = redisTemplate.opsForValue().increment(key);
            if (count == null) {
                count = 1L;
                redisTemplate.opsForValue().set(key, 1, rateLimit.window(), TimeUnit.SECONDS);
            } else if (count == 1L) {
                redisTemplate.expire(key, rateLimit.window(), TimeUnit.SECONDS);
            }
        } catch (RuntimeException ex) {
            // Redis is an acceleration and protection layer here; its outage must not turn public reads into 500s.
            log.warn("Rate limiter unavailable, allowing request: {}", request.getRequestURI());
            return true;
        }

        // 检查是否超过限制
        if (count > rateLimit.limit()) {
            response.setStatus(429);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":429,\"message\":\"请求过于频繁，请稍后再试！\",\"data\":null}");
            return false;
        }

        return true;
    }

    /**
     * 构建限流key（只按IP）
     * @param request HTTP请求对象
     * @param rateLimit 限流注解对象
     * @return 限流key
     */
    private String buildRateLimitKey(HttpServletRequest request, RateLimit rateLimit) {
        StringBuilder keyBuilder = new StringBuilder(RATE_LIMIT_PREFIX);

        // 使用接口路径
        keyBuilder.append(request.getRequestURI()).append(":");

        // 根据IP限流
        String ip = getClientIpAddress(request);
        keyBuilder.append(ip);

        return keyBuilder.toString();
    }

    /**
     * 从请求中获取IP地址（优先使用X-Forwarded-For、X-Real-IP、Proxy-Client-IP、WL-Proxy-Client-IP）
     * @param request HTTP请求对象
     * @return 客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String[] headers = {
                "X-Forwarded-For",
                "X-Real-IP",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP"
        };

        for (String header : headers) {
            String ip = request.getHeader(header);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                return ip.split(",")[0].trim();
            }
        }

        return request.getRemoteAddr();
    }
}
