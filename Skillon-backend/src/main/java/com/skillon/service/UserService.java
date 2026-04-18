package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.User;

public interface UserService extends IService<User> {
    User login(String username, String password);
    User register(User user);
    User getByUsername(String username);
    User getByEmail(String email);
    User getByPhone(String phone);
    boolean changePassword(String oldPassword, String newPassword);
}