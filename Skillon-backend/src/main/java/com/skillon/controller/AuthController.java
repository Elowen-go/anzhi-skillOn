package com.skillon.controller;

import com.skillon.entity.Response;
import com.skillon.entity.User;
import com.skillon.service.UserService;
import com.skillon.utils.JwtUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtils jwtUtils;

    public AuthController(UserService userService, JwtUtils jwtUtils) {
        this.userService = userService;
        this.jwtUtils = jwtUtils;
    }

    /**
     * 用户登录
     * @param request 登录请求参数，包含用户名和密码
     * @return 登录成功后的响应实体，包含token和用户信息
     */
    @PostMapping("/login")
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
    public Response<?> register(@RequestBody User user) {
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
}