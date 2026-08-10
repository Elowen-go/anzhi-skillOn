package com.skillon.controller;

import com.skillon.entity.Response;
import com.skillon.entity.User;
import com.skillon.service.MerchantService;
import com.skillon.service.OrderService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 仪表盘控制器
 */
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final OrderService orderService;
    private final MerchantService merchantService;

    public DashboardController(OrderService orderService, MerchantService merchantService) {
        this.orderService = orderService;
        this.merchantService = merchantService;
    }

    /**
     * 获取店铺关键指标
     * @param merchantId 商家ID
     * @return 关键指标数据
     */
    @GetMapping("/metrics/{merchantId}")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<java.util.Map<String, Object>> getMetrics(@PathVariable Long merchantId,
                                                              @AuthenticationPrincipal User user) {
        if (!canView(merchantId, user)) throw new AccessDeniedException("No permission to view merchant data");
        java.util.Map<String, Object> metrics = new java.util.HashMap<>();
        metrics.put("totalOrders", orderService.getTotalOrders(merchantId));
        metrics.put("totalRevenue", orderService.getTotalRevenue(merchantId));
        metrics.put("pendingOrders", orderService.getPendingOrders(merchantId));
        return Response.success(metrics);
    }

    /**
     * 获取销售趋势
     * @param merchantId 商家ID
     * @param period 周期：day, week, month
     * @return 销售趋势数据
     */
    @GetMapping("/sales-trend/{merchantId}")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<List<Object>> getSalesTrend(
            @PathVariable Long merchantId,
            @RequestParam(defaultValue = "day") String period,
            @AuthenticationPrincipal User user) {
        if (!canView(merchantId, user)) throw new AccessDeniedException("No permission to view merchant data");
        List<Object> trend = orderService.getSalesTrend(merchantId, period);
        return Response.success(trend);
    }

    /**
     * 获取热门服务
     * @param merchantId 商家ID
     * @param limit 限制数量
     * @return 热门服务列表
     */
    @GetMapping("/top-services/{merchantId}")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<List<Object>> getTopServices(
            @PathVariable Long merchantId,
            @RequestParam(defaultValue = "5") int limit,
            @AuthenticationPrincipal User user) {
        if (!canView(merchantId, user)) throw new AccessDeniedException("No permission to view merchant data");
        List<Object> topServices = orderService.getTopServices(merchantId, limit);
        return Response.success(topServices);
    }

    private boolean canView(Long merchantId, User user) {
        if (merchantId == null || user == null) return false;
        if (Integer.valueOf(1).equals(user.getRole())) return true;
        var merchant = merchantService.getByUserId(user.getId());
        return merchant != null && merchantId.equals(merchant.getId());
    }
}
