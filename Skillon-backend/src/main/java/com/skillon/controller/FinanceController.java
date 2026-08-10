package com.skillon.controller;

import com.skillon.entity.FinanceRecord;
import com.skillon.entity.Response;
import com.skillon.service.FinanceService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.skillon.entity.User;
import com.skillon.service.MerchantService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

/**
 * 财务控制器
 */
@RestController
@RequestMapping("/finance")
public class FinanceController {

    private final FinanceService financeService;
    private final MerchantService merchantService;

    public FinanceController(FinanceService financeService, MerchantService merchantService) {
        this.financeService = financeService;
        this.merchantService = merchantService;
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
    public Response<Map<String, Object>> getFinanceRecordsByMerchantId(
            @PathVariable Long merchantId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status,
            @AuthenticationPrincipal User user) {
        if (page != null && page < 1 || size != null && (size < 1 || size > 100)) {
            return Response.error(400, "invalid pagination");
        }
        if (!isOwnerOrAdmin(merchantId, user)) return Response.error(403, "无权访问该商家财务");
        List<FinanceRecord> records = financeService.getFinanceRecordsByMerchantId(merchantId, page, size, type, status);
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", financeService.countFinanceRecordsByMerchantId(merchantId, type, status));
        return Response.success(result);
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
            @RequestParam(required = false) String remark,
            @AuthenticationPrincipal User user) {
        if (!isOwnerOrAdmin(merchantId, user) || !Double.isFinite(amount) || amount <= 0) {
            return Response.error(400, "提现金额或商家身份无效");
        }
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
            @RequestParam String period,
            @AuthenticationPrincipal User user) {
        if (!java.util.Set.of("day", "week", "month", "year").contains(period)) {
            return Response.error(400, "invalid period");
        }
        if (!isOwnerOrAdmin(merchantId, user)) return Response.error(403, "无权访问该商家财务");
        Map<String, Object> stats = financeService.getFinanceStats(merchantId, period);
        return Response.success(stats);
    }

    /**
     * 获取商家余额
     * @param merchantId 商家ID
     * @return 商家余额
     */
    @GetMapping("/balance/{merchantId}")
    public Response<Double> getMerchantBalance(@PathVariable Long merchantId, @AuthenticationPrincipal User user) {
        if (!isOwnerOrAdmin(merchantId, user)) return Response.error(403, "无权访问该商家财务");
        double balance = financeService.getMerchantBalance(merchantId);
        return Response.success(balance);
    }

    private boolean isOwnerOrAdmin(Long merchantId, User user) {
        if (user == null) return false;
        if (Integer.valueOf(1).equals(user.getRole())) return true;
        var merchant = merchantService.getByUserId(user.getId());
        return merchant != null && merchant.getId().equals(merchantId);
    }
}
