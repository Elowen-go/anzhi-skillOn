package com.skillon.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.skillon.entity.Response;
import com.skillon.entity.User;
import com.skillon.entity.dto.ChangePasswordRequest;
import com.skillon.service.UserService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.HashMap;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 根据用户ID获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    @GetMapping("/{userId}")
    public Response<?> getUserById(@PathVariable String userId,
                                   @AuthenticationPrincipal User currentUser) {
        Long id = Long.parseLong(userId);
        User user = userService.getById(id);
        if (user == null) {
            return Response.error(404, "User not found");
        }
        boolean isSelf = currentUser != null && id.equals(currentUser.getId());
        boolean isAdmin = currentUser != null && Integer.valueOf(1).equals(currentUser.getRole());
        if (isSelf || isAdmin) {
            return Response.success(user);
        }

        // Public profile responses contain only presentation fields.
        Map<String, Object> profile = new HashMap<>();
        profile.put("id", user.getId());
        profile.put("username", user.getUsername());
        profile.put("nickname", user.getNickname());
        profile.put("avatar", user.getAvatar());
        profile.put("bio", user.getBio());
        profile.put("city", user.getCity());
        profile.put("rating", user.getRating());
        profile.put("exchangeCount", user.getExchangeCount());
        return Response.success(profile);
    }

    /**
     * 更新用户个人资料
     * @param user 用户信息
     * @return 更新结果
     */
    @PutMapping("/profile")
    public Response<User> updateProfile(@RequestBody User user, @AuthenticationPrincipal User currentUser) {
        User patch = new User();
        patch.setId(currentUser.getId());
        patch.setNickname(user.getNickname());
        patch.setAvatar(user.getAvatar());
        patch.setBio(user.getBio());
        patch.setCity(user.getCity());
        patch.setEmail(user.getEmail());
        patch.setPhone(user.getPhone());
        userService.updateById(patch);
        return Response.success(userService.getById(currentUser.getId()));
    }

    /**
     * 修改密码
     * @param request 修改密码请求
     * @return 修改结果
     */
    @PostMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> changePassword(@RequestBody ChangePasswordRequest request) {
        boolean result = userService.changePassword(request.getOldPassword(), request.getNewPassword());
        return Response.success(result);
    }
    
    /**
     * 获取用户总数
     * @return 用户总数
     */
    @GetMapping("/count")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Long> getUserCount() {
        long count = userService.count();
        return Response.success(count);
    }
    
    /**
     * 获取用户列表（管理端）
     * @param page 页码
     * @param size 每页大小
     * @param username 用户名
     * @param phone 手机号
     * @param status 状态
     * @return 用户列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Map<String, Object>> getUserList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status) {
        
        IPage<User> userPage = new Page<>(page, size);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        
        if (username != null && !username.isEmpty()) {
            queryWrapper.like("username", username);
        }
        if (phone != null && !phone.isEmpty()) {
            queryWrapper.like("phone", phone);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        IPage<User> result = userService.page(userPage, queryWrapper);
        
        Map<String, Object> data = Map.of(
                "data", result.getRecords(),
                "total", result.getTotal(),
                "current", result.getCurrent(),
                "size", result.getSize()
        );
        
        return Response.success(data);
    }
    
    /**
     * 新增用户（管理端）
     * @param user 用户信息
     * @return 新增结果
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Response<User> addUser(@RequestBody User user) {
        user.setId(null);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRole() == null) {
            user.setRole(0);
        }
        user.setStatus(1);
        userService.save(user);
        return Response.success(user);
    }
    
    /**
     * 更新用户（管理端）
     * @param user 用户信息
     * @return 更新结果
     */
    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Response<User> updateUser(@RequestBody User user) {
        userService.updateById(user);
        return Response.success(user);
    }
    
    /**
     * 删除用户（管理端）
     * @param id 用户ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Boolean> deleteUser(@PathVariable Long id) {
        boolean result = userService.removeById(id);
        return Response.success(result);
    }
    
    /**
     * 修改用户状态（管理端）
     * @param id 用户ID
     * @param status 状态
     * @return 修改结果
     */
    @PutMapping("/status/{id}/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Boolean> updateUserStatus(@PathVariable Long id, @PathVariable Integer status) {
        User user = new User();
        user.setId(id);
        user.setStatus(status);
        boolean result = userService.updateById(user);
        return Response.success(result);
    }
}
