package com.skillon.filter;

import com.skillon.service.TokenBlacklistService;
import com.skillon.service.UserService;
import com.skillon.utils.JwtUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT过滤器
 * 用于验证token并设置用户认证信息
 */
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final UserService userService;
    private final TokenBlacklistService tokenBlacklistService;

    public JwtFilter(JwtUtils jwtUtils, UserService userService, TokenBlacklistService tokenBlacklistService) {
        this.jwtUtils = jwtUtils;
        this.userService = userService;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            // 检查token格式是否正确
            if (token != null && !token.isEmpty() && token.split("\\.").length == 3) {
                try {
                    // 检查token是否在黑名单中且未过期
                    if (!tokenBlacklistService.isBlacklisted(token) && !jwtUtils.isTokenExpired(token)) {
                        String username = jwtUtils.getUsernameFromToken(token);
                        var user = userService.getByUsername(username);
                        if (user != null) {
                            // 根据用户角色设置权限
                            java.util.Collection<org.springframework.security.core.GrantedAuthority> authorities = new java.util.ArrayList<>();
                            if (user.getRole() == 1) {
                                authorities.add(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"));
                            } else if (user.getRole() == 2) {
                                authorities.add(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_MERCHANT"));
                            } else {
                                authorities.add(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER"));
                            }
                            
                            // 设置认证信息
                            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                    user, null, authorities
                            );
                            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                            SecurityContextHolder.getContext().setAuthentication(authentication);
                        }
                    }
                } catch (Exception e) {
                    // 忽略token验证异常
                }
            }
        }
        filterChain.doFilter(request, response);
    }
}