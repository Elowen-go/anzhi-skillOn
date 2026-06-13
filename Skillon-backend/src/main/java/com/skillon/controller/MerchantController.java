package com.skillon.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.skillon.entity.Merchant;
import com.skillon.entity.Response;
import com.skillon.entity.User;
import com.skillon.service.MerchantService;
import com.skillon.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 商户控制器
 */
@RestController
@RequestMapping("/merchants")
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    @Autowired
    private UserService userService;

    /**
     * 商户申请
     * @param merchant 商户实体
     * @return 是否申请成功
     */
    @PostMapping("/apply")
    public Response<Boolean> applyForMerchant(@RequestBody Merchant merchant) {
        boolean result = merchantService.applyForMerchant(merchant);
        return Response.success(result);
    }

    /**
     * 获取用户商户信息
     * @param userId 用户ID或错误信息
     * @return 商户实体或错误信息
     */
    @GetMapping("/user/{userId}")
    public Response<Merchant> getByUserId(@PathVariable Long userId) {
        Merchant merchant = merchantService.getByUserId(userId);
        return Response.success(merchant);
    }

    /**
     * 获取商户列表
     * @param status 商户状态或错误信息
     * @return 商户实体列表或错误信息
     */
    @GetMapping("/status/{status}")
    public Response<List<Merchant>> getByStatus(@PathVariable Integer status) {
        List<Merchant> merchants = merchantService.getByStatus(status);
        return Response.success(merchants);
    }

    /**
     * 获取商户列表（管理端）
     * @param page 页码
     * @param size 每页大小
     * @param name 商家名称
     * @param phone 手机号
     * @param status 状态
     * @return 商户分页列表
     */
    @GetMapping("/list")
    public Response<Map<String, Object>> getMerchantList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status) {

        IPage<Merchant> merchantPage = new Page<>(page, size);
        QueryWrapper<Merchant> queryWrapper = new QueryWrapper<>();

        if (name != null && !name.isEmpty()) {
            queryWrapper.like("name", name);
        }
        if (phone != null && !phone.isEmpty()) {
            queryWrapper.eq("phone", phone);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }

        queryWrapper.orderByDesc("create_time");
        IPage<Merchant> result = merchantService.page(merchantPage, queryWrapper);

        return Response.success(Map.of(
                "data", result.getRecords(),
                "total", result.getTotal()
        ));
    }

    /**
     * 更新商户状态
     * @param id 商户ID或错误信息
     * @param isEnabled 是否启用
     * @return 是否更新成功
     */
    @PutMapping("/status/{id}")
    public Response<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer isEnabled) {
        boolean result = merchantService.updateMerchantStatus(id, isEnabled);
        return Response.success(result);
    }
    
    /**
     * 审核商家通过
     * @param id 商户ID
     * @return 是否审核成功
     */
    @PutMapping("/audit/{id}/approve")
    public Response<Boolean> approveMerchant(@PathVariable Long id) {
        Merchant merchant = merchantService.getById(id);
        if (merchant == null) {
            return Response.error("商家不存在");
        }
        merchant.setStatus(1); // 1-已通过
        merchant.setUpdateTime(LocalDateTime.now());
        boolean result = merchantService.updateById(merchant);
        
        // 审核通过时同步更新用户的 role 为商家
        if (result && merchant.getUserId() != null) {
            User user = userService.getById(merchant.getUserId());
            if (user != null) {
                user.setRole(2); // 2-商家
                userService.updateById(user);
            }
        }
        
        return Response.success(result);
    }
    
    /**
     * 审核商家拒绝
     * @param id 商户ID
     * @param reason 拒绝原因
     * @return 是否审核成功
     */
    @PutMapping("/audit/{id}/reject")
    public Response<Boolean> rejectMerchant(@PathVariable Long id, @RequestParam String reason) {
        Merchant merchant = merchantService.getById(id);
        if (merchant == null) {
            return Response.error("商家不存在");
        }
        merchant.setStatus(2); // 2-已拒绝
        // 这里可以添加拒绝原因字段，需要在Merchant实体中添加
        merchant.setUpdateTime(LocalDateTime.now());
        boolean result = merchantService.updateById(merchant);
        return Response.success(result);
    }

    /**
     * 获取商户详情
     * @param id 商户ID或错误信息
     * @return 商户实体或错误信息
     */
    @GetMapping("/{id}")
    public Response<Merchant> getById(@PathVariable Long id) {
        Merchant merchant = merchantService.getById(id);
        return Response.success(merchant);
    }

    /**
     * 更新商户信息
     * @param id 商户ID或错误信息
     * @param merchant 商户实体
     * @return 是否更新成功
     */
    @PutMapping("/{id}")
    public Response<Boolean> update(@PathVariable Long id, @RequestBody Merchant merchant) {
        merchant.setId(id);
        boolean result = merchantService.updateMerchantInfo(merchant);
        return Response.success(result);
    }

    /**
     * 删除商户
     * @param id 商户ID或错误信息
     * @return 是否删除成功
     */
    @DeleteMapping("/{id}")
    public Response<Boolean> delete(@PathVariable Long id) {
        boolean result = merchantService.removeById(id);
        return Response.success(result);
    }

    /**
     * 获取商家总数
     * @return 商家总数
     */
    @GetMapping("/count")
    public Response<Long> getMerchantCount() {
        long count = merchantService.count();
        return Response.success(count);
    }
}