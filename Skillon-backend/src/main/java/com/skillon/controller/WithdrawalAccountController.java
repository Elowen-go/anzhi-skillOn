package com.skillon.controller;

import com.skillon.entity.Response;
import com.skillon.entity.WithdrawalAccount;
import com.skillon.service.WithdrawalAccountService;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 提现账户控制器
 */
@RestController
@RequestMapping("/api/withdrawal-accounts")
public class WithdrawalAccountController {

    private final WithdrawalAccountService withdrawalAccountService;

    public WithdrawalAccountController(WithdrawalAccountService withdrawalAccountService) {
        this.withdrawalAccountService = withdrawalAccountService;
    }

    /**
     * 获取商家的提现账户列表
     */
    @GetMapping
    public Response<List<WithdrawalAccount>> getWithdrawalAccounts(HttpServletRequest request) {
        Long merchantId = getMerchantIdFromRequest(request);
        List<WithdrawalAccount> accounts = withdrawalAccountService.getByMerchantId(merchantId);
        return Response.success(accounts);
    }

    /**
     * 添加提现账户
     */
    @PostMapping
    public Response<WithdrawalAccount> addWithdrawalAccount(@RequestBody WithdrawalAccount account, HttpServletRequest request) {
        Long merchantId = getMerchantIdFromRequest(request);
        account.setMerchantId(merchantId);
        withdrawalAccountService.save(account);
        return Response.success(account);
    }

    /**
     * 更新提现账户
     */
    @PutMapping("/{id}")
    public Response<WithdrawalAccount> updateWithdrawalAccount(@PathVariable Long id, @RequestBody WithdrawalAccount account, HttpServletRequest request) {
        Long merchantId = getMerchantIdFromRequest(request);
        WithdrawalAccount existing = withdrawalAccountService.getByIdAndMerchantId(id, merchantId);
        if (existing == null) {
            return Response.error("提现账户不存在");
        }
        account.setId(id);
        account.setMerchantId(merchantId);
        withdrawalAccountService.updateById(account);
        return Response.success(account);
    }

    /**
     * 删除提现账户
     */
    @DeleteMapping("/{id}")
    public Response<Boolean> deleteWithdrawalAccount(@PathVariable Long id, HttpServletRequest request) {
        Long merchantId = getMerchantIdFromRequest(request);
        WithdrawalAccount existing = withdrawalAccountService.getByIdAndMerchantId(id, merchantId);
        if (existing == null) {
            return Response.error("提现账户不存在");
        }
        withdrawalAccountService.removeById(id);
        return Response.success(true);
    }

    /**
     * 设置默认提现账户
     */
    @PutMapping("/{id}/default")
    public Response<Boolean> setDefaultWithdrawalAccount(@PathVariable Long id, HttpServletRequest request) {
        Long merchantId = getMerchantIdFromRequest(request);
        WithdrawalAccount existing = withdrawalAccountService.getByIdAndMerchantId(id, merchantId);
        if (existing == null) {
            return Response.error("提现账户不存在");
        }
        withdrawalAccountService.setDefault(id, merchantId);
        return Response.success(true);
    }

    /**
     * 从请求中获取商家ID
     */
    private Long getMerchantIdFromRequest(HttpServletRequest request) {
        // 这里需要从用户信息中获取关联的商家ID
        // 暂时返回固定值1，实际应该从用户信息中获取
        return 1L;
    }
}
