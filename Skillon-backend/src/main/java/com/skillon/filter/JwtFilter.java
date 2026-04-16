package com.skillon.filter;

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

public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final UserService userService;

    public JwtFilter(JwtUtils jwtUtils, UserService userService) {
        this.jwtUtils = jwtUtils;
        this.userService = userService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            // 检查token是否为空或者格式不正确
            if (token != null && !token.isEmpty() && token.split("\\.").length == 3) {
                try {
                    if (!jwtUtils.isTokenExpired(token)) {
                        String username = jwtUtils.getUsernameFromToken(token);
                        var user = userService.getByUsername(username);
                        if (user != null) {
                            // 创建权限集合，这里简单处理，实际项目中可能需要从数据库获取角色对应的权限
                            java.util.Collection<org.springframework.security.core.GrantedAuthority> authorities = new java.util.ArrayList<>();
                            if (user.getRole() == 1) { // 假设1是管理员角色
                                authorities.add(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"));
                            } else if (user.getRole() == 2) { // 假设2是商家角色
                                authorities.add(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_MERCHANT"));
                            } else { // 普通用户（包括角色0）
                                authorities.add(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER"));
                            }
                            
                            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                    user, null, authorities
                            );
                            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                            SecurityContextHolder.getContext().setAuthentication(authentication);
                        }
                    }
                } catch (Exception e) {
                    // 忽略无效的token，继续处理请求
                    System.out.println("Invalid token: " + e.getMessage());
                }
            }
        }
        filterChain.doFilter(request, response);
    }
}