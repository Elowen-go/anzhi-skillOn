package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.User;
import com.skillon.entity.UserCredit;
import com.skillon.mapper.UserCreditMapper;
import com.skillon.mapper.UserMapper;
import com.skillon.service.UserService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final PasswordEncoder passwordEncoder;
    
    @Autowired
    private UserCreditMapper userCreditMapper;

    public UserServiceImpl(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 登录
     */
    @Override
    public User login(String username, String password) {
        User user = getByUsername(username);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            return null;
        }
        // 获取积分信息
        loadUserCredit(user);
        return user;
    }

    /**
     * 注册
     */
    @Override
    public User register(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        // 使用前端传入的角色，如果为null则默认为普通用户
        if (user.getRole() == null) {
            user.setRole(0);
        }
        user.setStatus(1); // 正常状态
        user.setCreditScore(0);
        user.setExchangeCount(0);
        user.setRating(0.0);
        save(user);
        return user;
    }

    /**
     * 根据用户名获取用户（缓存）
     */
    @Override
    @Cacheable(value = "users", key = "'username:' + #username", unless = "#result == null")
    public User getByUsername(String username) {
        User user = getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user != null) {
            // 获取积分信息
            loadUserCredit(user);
        }
        return user;
    }

    /**
     * 根据邮箱获取用户（缓存）
     */
    @Override
    @Cacheable(value = "users", key = "'email:' + #email", unless = "#result == null")
    public User getByEmail(String email) {
        User user = getOne(new LambdaQueryWrapper<User>().eq(User::getEmail, email));
        if (user != null) {
            // 获取积分信息
            loadUserCredit(user);
        }
        return user;
    }

    /**
     * 根据手机号获取用户（缓存）
     */
    @Override
    @Cacheable(value = "users", key = "'phone:' + #phone", unless = "#result == null")
    public User getByPhone(String phone) {
        User user = getOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        if (user != null) {
            // 获取积分信息
            loadUserCredit(user);
        }
        return user;
    }
    /**
     * 根据ID获取用户（缓存）
     */
    @Override
    @Cacheable(value = "users", key = "'id:' + #id", unless = "#result == null")
    public User getById(Serializable id) {
        User user = super.getById(id);
        if (user != null) {
            // 获取积分信息
            loadUserCredit(user);
        }
        return user;
    }
    /**
     * 修改密码
     */
    @Override
    @CacheEvict(value = "users", allEntries = true)
    public boolean changePassword(String oldPassword, String newPassword) {
        // 从SecurityContextHolder获取当前用户
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof User) {
            User user = (User) principal;
            // 验证旧密码
            if (passwordEncoder.matches(oldPassword, user.getPassword())) {
                // 更新密码
                user.setPassword(passwordEncoder.encode(newPassword));
                return updateById(user);
            }
        }
        return false;
    }
    
    /**
     * 根据ID更新用户（清除缓存）
     */
    @Override
    @CacheEvict(value = "users", allEntries = true)
    public boolean updateById(User entity) {
        return super.updateById(entity);
    }
    
    /**
     * 加载用户积分信息
     * @param user 用户对象
     */
    private void loadUserCredit(User user) {
        UserCredit userCredit = userCreditMapper.selectOne(
            new LambdaQueryWrapper<UserCredit>()
                .eq(UserCredit::getUserId, user.getId())
        );
        if (userCredit != null) {
            user.setCreditScore(userCredit.getCreditScore());
        }
    }
}