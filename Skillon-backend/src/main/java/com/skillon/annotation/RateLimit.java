package com.skillon.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * API限流注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {

    /**
     * 时间窗口（秒），默认60秒
     */
    int window() default 60;

    /**
     * 时间窗口内最大请求次数，默认10次
     */
    int limit() default 10;

    /**
     * 是否根据IP限流，默认是
     */
    boolean byIp() default true;

    /**
     * 是否根据用户ID限流，默认是
     */
    boolean byUserId() default true;

    /**
     * 自定义key（可选）
     */
    String key() default "";
}
