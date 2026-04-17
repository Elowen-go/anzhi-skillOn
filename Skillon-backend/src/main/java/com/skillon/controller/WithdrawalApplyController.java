package com.skillon.controller;

import com.skillon.entity.Response;
import com.skillon.entity.WithdrawalApply;
import com.skillon.service.WithdrawalApplyService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 提现申请控制器
 */
@RestController
@RequestMapping("/api/withdrawal-applies")
public class WithdrawalApplyController {

    private final WithdrawalApplyService withdrawalApplyService;

    public WithdrawalApplyController(WithdrawalApplyService withdrawalApplyService) {
        this.withdrawalApplyService = withdrawalApplyService;
    }

    /**
     * 提交提现申请
     */
    @PostMapping
    public Response<?> submitWithdrawalApply(@RequestBody WithdrawalApply withdrawalApply) {
        try {
            withdrawalApplyService.submitWithdrawalApply(withdrawalApply);
            return Response.success("提现申请提交成功");
        } catch (Exception e) {
            return Response.error("提现申请提交失败: " + e.getMessage());
        }
    }

    /**
     * 获取商家的提现申请列表
     */
    @GetMapping("/merchant")
    public Response<List<WithdrawalApply>> getMerchantWithdrawalApplies(@RequestParam Long merchantId) {
        try {
            List<WithdrawalApply> applies = withdrawalApplyService.getMerchantWithdrawalApplies(merchantId);
            return Response.success(applies);
        } catch (Exception e) {
            return Response.error("获取提现申请列表失败: " + e.getMessage());
        }
    }

    /**
     * 处理提现申请
     */
    @PutMapping("/process/{id}")
    public Response<?> processWithdrawalApply(@PathVariable Long id, 
                                           @RequestParam Integer status, 
                                           @RequestParam(required = false) String processingNotes) {
        try {
            withdrawalApplyService.processWithdrawalApply(id, status, processingNotes);
            return Response.success("提现申请处理成功");
        } catch (Exception e) {
            return Response.error("提现申请处理失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有提现申请（管理员）
     */
    @GetMapping("/all")
    public Response<List<WithdrawalApply>> getAllWithdrawalApplies() {
        try {
            List<WithdrawalApply> applies = withdrawalApplyService.getAllWithdrawalApplies();
            return Response.success(applies);
        } catch (Exception e) {
            return Response.error("获取提现申请列表失败: " + e.getMessage());
        }
    }
}
