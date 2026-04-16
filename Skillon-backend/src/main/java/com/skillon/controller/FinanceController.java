package com.skillon.controller;

import com.skillon.entity.FinanceRecord;
import com.skillon.entity.Response;
import com.skillon.service.FinanceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 财务控制器
 */
@RestController
@RequestMapping("/finance")
@CrossOrigin
public class FinanceController {

    private final FinanceService financeService;

    public FinanceController(FinanceService financeService) {
        this.financeService = financeService;
    }

    /**
     * 获取商家财务记录
     * @param merchantId 商家ID
     * @param page 页码
     * @param size 每页大小
     * @param type 记录类型
     * @param status 记录状态
     * @return 财务记录列表
     */
    @GetMapping("/merchant/{merchantId}")
    public Response<List<FinanceRecord>> getFinanceRecordsByMerchantId(
            @PathVariable Long merchantId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status) {
        List<FinanceRecord> records = financeService.getFinanceRecordsByMerchantId(merchantId, page, size, type, status);
        return Response.success(records);
    }

    /**
     * 创建提现申请
     * @param merchantId 商家ID
     * @param amount 提现金额
     * @param remark 备注
     * @return 提现记录
     */
    @PostMapping("/withdrawal/{merchantId}")
    public Response<FinanceRecord> createWithdrawal(
            @PathVariable Long merchantId,
            @RequestParam double amount,
            @RequestParam(required = false) String remark) {
        FinanceRecord record = financeService.createWithdrawal(merchantId, amount, remark);
        return Response.success(record);
    }

    /**
     * 获取财务统计
     * @param merchantId 商家ID
     * @param period 统计周期
     * @return 财务统计数据
     */
    @GetMapping("/stats/{merchantId}")
    public Response<Map<String, Object>> getFinanceStats(
            @PathVariable Long merchantId,
            @RequestParam String period) {
        Map<String, Object> stats = financeService.getFinanceStats(merchantId, period);
        return Response.success(stats);
    }

    /**
     * 获取商家余额
     * @param merchantId 商家ID
     * @return 商家余额
     */
    @GetMapping("/balance/{merchantId}")
    public Response<Double> getMerchantBalance(@PathVariable Long merchantId) {
        double balance = financeService.getMerchantBalance(merchantId);
        return Response.success(balance);
    }
}