package com.skillon.config;

import com.skillon.filter.JwtFilter;
import com.skillon.service.TokenBlacklistService;
import com.skillon.service.UserService;
import com.skillon.utils.JwtUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;
import org.springframework.web.client.RestTemplate;

/**
 * Spring Security配置类
 * 配置认证、授权和安全相关的功能
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtUtils jwtUtils;
    private final UserService userService;
    private final TokenBlacklistService tokenBlacklistService;

    public SecurityConfig(JwtUtils jwtUtils, UserService userService, TokenBlacklistService tokenBlacklistService) {
        this.jwtUtils = jwtUtils;
        this.userService = userService;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    /**
     * 配置JWT过滤器
     * @return JwtFilter实例
     */
    @Bean
    public JwtFilter jwtFilter() {
        return new JwtFilter(jwtUtils, userService, tokenBlacklistService);
    }

    /**
     * 配置认证管理器
     * @param authenticationConfiguration 认证配置
     * @return 认证管理器
     * @throws Exception 异常
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
    
    /**
     * 配置RestTemplate
     * @return RestTemplate实例
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    /**
     * 配置安全过滤器链
     * @param http HttpSecurity实例
     * @return 配置好的SecurityFilterChain
     * @throws Exception 异常
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 禁用CSRF
            .csrf(AbstractHttpConfigurer::disable)
            // 配置CORS
            .cors(cors -> cors
                .configurationSource(request -> {
                    org.springframework.web.cors.CorsConfiguration config = new org.springframework.web.cors.CorsConfiguration();
                    // 开发环境
                    config.addAllowedOrigin("http://localhost:3000");
                    config.addAllowedOrigin("http://localhost:3001");
                    config.addAllowedOrigin("http://localhost:3002");
                    config.addAllowedOrigin("http://localhost:3003");
                    config.addAllowedOrigin("http://localhost:5173");
                    // 生产环境 - 根据实际部署域名修改
                    config.addAllowedOriginPattern("*"); // 允许所有域名（生产环境建议指定具体域名）
                    config.setAllowedMethods(java.util.Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
                    config.setAllowedHeaders(java.util.Collections.singletonList("*"));
                    config.setAllowCredentials(true);
                    config.setMaxAge(3600L);
                    return config;
                })
            )
            // 配置授权规则
            .authorizeHttpRequests(authorize -> authorize
                // 放行所有OPTIONS预检请求
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // 公开API - 提现账户相关（Vite代理会去掉/api前缀，所以需要同时配置两个路径）
                .requestMatchers(HttpMethod.GET, "/api/withdrawal-accounts/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/withdrawal-accounts/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/withdrawal-accounts/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/withdrawal-accounts/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/withdrawal-accounts/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/withdrawal-accounts/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/withdrawal-accounts/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/withdrawal-accounts/**").authenticated()

                // 公开API - 支付方式相关（Vite代理会去掉/api前缀，所以需要同时配置两个路径）
                .requestMatchers(HttpMethod.GET, "/api/payment-methods/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/payment-methods/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/payment-methods/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/payment-methods/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/payment-methods/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/payment-methods/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/payment-methods/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/payment-methods/**").authenticated()

                // 公开API - 支付宝支付接口
                .requestMatchers("/api/alipay/**").permitAll()
                .requestMatchers("/alipay/**").permitAll()

                // 公开API - 其他
                .requestMatchers("/auth/**").permitAll()
                .requestMatchers("/service/**").permitAll()
                .requestMatchers("/api/service/**").permitAll()
                .requestMatchers("/skill-exchange/admin/**").permitAll()
                .requestMatchers("/api/skill-exchange/admin/**").permitAll()
                .requestMatchers("/skill-exchange").permitAll()
                .requestMatchers("/skill-exchange/**").permitAll()
                .requestMatchers("/api/skill-exchange/**").permitAll()
                .requestMatchers("/statistics/**").permitAll()
                .requestMatchers("/api/statistics/**").permitAll()
                .requestMatchers("/system/**").permitAll()
                .requestMatchers("/api/system/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/merchants/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/merchants/**").permitAll()
                .requestMatchers(HttpMethod.PUT, "/merchants/**").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/merchants/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/merchants/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/merchants/**").permitAll()
                .requestMatchers(HttpMethod.PUT, "/api/merchants/**").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/api/merchants/**").permitAll()
                .requestMatchers("/categories/**").permitAll()
                .requestMatchers("/api/categories/**").permitAll()
                .requestMatchers("/evaluations/**").permitAll()
                .requestMatchers("/api/evaluations/**").permitAll()
                .requestMatchers("/api/files/**").permitAll()
                .requestMatchers("/files/**").permitAll()
                .requestMatchers("/api/finance/**").permitAll()
                .requestMatchers("/finance/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/collections/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/collections/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/user/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/user/**").permitAll()
                .requestMatchers("/coupons/**").permitAll()
                .requestMatchers("/api/coupons/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/user-coupons/**").permitAll()
                .requestMatchers("/api/user-coupons/**").permitAll()
                .requestMatchers("/api/ai/**").permitAll()
                .requestMatchers("/ai/**").permitAll()
                .requestMatchers("/api/badge/**").permitAll()
                .requestMatchers("/badge/**").permitAll()

                // 提现申请API - 管理端需要访问
                .requestMatchers(HttpMethod.GET, "/api/withdrawal-applies/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/withdrawal-applies/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/withdrawal-applies/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/withdrawal-applies/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/withdrawal-applies/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/withdrawal-applies/**").authenticated()

                .requestMatchers(HttpMethod.POST, "/user/change-password").permitAll()
                .requestMatchers(HttpMethod.POST, "/user/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/user/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/user/**").authenticated()
                .requestMatchers("/order/**").authenticated()
                .requestMatchers("/api/order/**").authenticated()
                .requestMatchers("/complaints/**").authenticated()
                .requestMatchers("/api/complaints/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/collections").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/collections").authenticated()

                // 管理员权限
                .requestMatchers("/merchants/status/**").permitAll()
                .requestMatchers("/api/merchants/status/**").permitAll()

                // 其他所有请求需要认证
                .anyRequest().authenticated()
            )
            // 添加JWT过滤器
            .addFilterBefore(jwtFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
