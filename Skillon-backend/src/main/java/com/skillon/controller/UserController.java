package com.skillon.controller;

import com.skillon.entity.Response;
import com.skillon.entity.User;
import com.skillon.service.UserService;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 根据用户ID获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    @GetMapping("/{userId}")
    public Response<User> getUserById(@PathVariable String userId) {
        Long id = Long.parseLong(userId);
        User user = userService.getById(id);
        return Response.success(user);
    }

    /**
     * 更新用户个人资料
     * @param user 用户信息
     * @return 更新结果
     */
    @PutMapping("/profile")
    public Response<User> updateProfile(@RequestBody User user) {
        userService.updateById(user);
        return Response.success(user);
    }

    /**
     * 修改密码
     * @param request 修改密码请求
     * @return 修改结果
     */
    @PostMapping("/change-password")
    public Response<Boolean> changePassword(@RequestBody ChangePasswordRequest request) {
        boolean result = userService.changePassword(request.getOldPassword(), request.getNewPassword());
        return Response.success(result);
    }
    
    /**
     * 获取用户总数
     * @return 用户总数
     */
    @GetMapping("/count")
    public Response<Long> getUserCount() {
        long count = userService.count();
        return Response.success(count);
    }
}
