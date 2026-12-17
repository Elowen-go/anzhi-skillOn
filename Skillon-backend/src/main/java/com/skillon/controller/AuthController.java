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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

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
    private final RestTemplate restTemplate;

    @Value("${wechat.mini-program.app-id:}")
    private String wechatAppId;

    @Value("${wechat.mini-program.app-secret:}")
    private String wechatAppSecret;

    public AuthController(UserService userService, JwtUtils jwtUtils, TokenBlacklistService tokenBlacklistService,
                          RestTemplate restTemplate) {
        this.userService = userService;
        this.jwtUtils = jwtUtils;
        this.tokenBlacklistService = tokenBlacklistService;
        this.restTemplate = restTemplate;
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
        return Response.success(createSession(user));
    }

    /**
     * Exchange a WeChat mini-program login code for a local user session.
     * The OpenID is represented by a deterministic internal username so no
     * WeChat identifier is exposed to clients or added to the existing schema.
     */
    @PostMapping("/wechat")
    @RateLimit(window = 60, limit = 20)
    public Response<?> wechatLogin(@RequestBody Map<String, String> request) {
        String code = request.get("code");
        if (code == null || code.isBlank()) {
            return Response.error(400, "微信登录凭证不能为空");
        }
        if (wechatAppId.isBlank() || wechatAppSecret.isBlank()) {
            return Response.error(HttpStatus.SERVICE_UNAVAILABLE.value(), "微信登录尚未配置，请使用账号登录");
        }

        String url = UriComponentsBuilder
                .fromHttpUrl("https://api.weixin.qq.com/sns/jscode2session")
                .queryParam("appid", wechatAppId)
                .queryParam("secret", wechatAppSecret)
                .queryParam("js_code", code)
                .queryParam("grant_type", "authorization_code")
                .build()
                .toUriString();

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> wechatResponse = restTemplate.getForObject(url, Map.class);
            if (wechatResponse == null || wechatResponse.get("openid") == null) {
                Object message = wechatResponse == null ? null : wechatResponse.get("errmsg");
                return Response.error(401, message == null ? "微信登录失败" : String.valueOf(message));
            }

            String openId = String.valueOf(wechatResponse.get("openid"));
            String username = "wx_" + sha256(openId).substring(0, 24);
            User user = userService.getByUsername(username);
            if (user == null) {
                user = new User();
                user.setUsername(username);
                user.setPassword(UUID.randomUUID().toString());
                user.setNickname("微信用户");
                user = userService.register(user);
            }
            if (Integer.valueOf(0).equals(user.getStatus())) {
                return Response.error(403, "账号已被停用");
            }
            return Response.success(createSession(user));
        } catch (RestClientException exception) {
            return Response.error(502, "微信服务暂时不可用，请稍后重试");
        }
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

    private Map<String, Object> createSession(User user) {
        Integer role = user.getRole() != null ? user.getRole() : 0;
        String token = jwtUtils.generateToken(user.getUsername(), role);
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", user);
        return response;
    }

    private String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte part : digest) {
                builder.append(String.format("%02x", part));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
