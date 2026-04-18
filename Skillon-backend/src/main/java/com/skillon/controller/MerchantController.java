package com.skillon.controller;

import com.skillon.entity.Merchant;
import com.skillon.entity.Response;
import com.skillon.service.MerchantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商户控制器
 */
@RestController
@RequestMapping("/merchants")
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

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
     * 更新商户状态
     * @param id 商户ID或错误信息
     * @param status 商户状态或错误信息
     * @return 是否更新成功
     */
    @PutMapping("/status/{id}")
    public Response<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean result = merchantService.updateMerchantStatus(id, status);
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
