package com.skillon.controller;

import com.skillon.entity.Response;
import com.skillon.entity.User;
import com.skillon.service.TokenBlacklistService;
import com.skillon.service.UserService;
import com.skillon.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.skillon.annotation.RateLimit;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 * 处理用户登录、注册和登出
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtils jwtUtils;
    private final TokenBlacklistService tokenBlacklistService;

    public AuthController(UserService userService, JwtUtils jwtUtils, TokenBlacklistService tokenBlacklistService) {
        this.userService = userService;
        this.jwtUtils = jwtUtils;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    /**
     * 用户登录
     * @param request 登录请求参数，包含用户名和密码
     * @return 登录成功后的响应实体，包含token和用户信息
     */
    @PostMapping("/login")
    @RateLimit(window = 60, limit = 10)
    public Response<?> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        User user = userService.login(username, password);
        if (user == null) {
            return Response.error(401, "用户名或密码错误");
        }

        // 确保role不为null，默认为0（普通用户）
        Integer role = user.getRole() != null ? user.getRole() : 0;
        String token = jwtUtils.generateToken(user.getUsername(), role);
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", user);
        return Response.success(response);
    }

    /**
     * 用户注册
     * @param user 注册用户实体
     * @return 注册后的用户实体或错误信息
     */
    @PostMapping("/register")
    @RateLimit(window = 60, limit = 5)
    public Response<?> register(@RequestBody User user) {
        if (user.getUsername() == null || user.getUsername().isBlank()
                || user.getPassword() == null || user.getPassword().length() < 6) {
            return Response.error(400, "用户名不能为空且密码至少6位");
        }
        user.setId(null);
        user.setRole(0);
        user.setStatus(1);
        user.setIsDeleted(0);
        if (userService.getByUsername(user.getUsername()) != null) {
            return Response.error(400, "用户名已存在");
        }
        if (userService.getByEmail(user.getEmail()) != null) {
            return Response.error(400, "邮箱已存在");
        }
        if (userService.getByPhone(user.getPhone()) != null) {
            return Response.error(400, "手机号已存在");
        }

        User registeredUser = userService.register(user);
        return Response.success(registeredUser);
    }

    /**
     * 用户登出
     * 将token加入黑名单，使其失效
     * @param request HTTP请求
     * @return 登出结果
     */
    @PostMapping("/logout")
    public Response<?> logout(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            try {
                // 检查token是否过期
                if (!JwtUtils.isTokenExpired(token)) {
                    long remainingTime = JwtUtils.getRemainingTimeMillis(token);
                    if (remainingTime > 0) {
                        // 将token加入黑名单，过期时间与token剩余有效时间一致
                        tokenBlacklistService.addToBlacklist(token, remainingTime);
                    }
                }
            } catch (Exception e) {
                // 忽略无效token的处理
            }
        }
        return Response.success();
    }
}
