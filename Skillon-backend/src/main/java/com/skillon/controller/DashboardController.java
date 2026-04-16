package com.skillon.controller;

import com.skillon.entity.Response;
import com.skillon.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 仪表盘控制器
 */
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final OrderService orderService;

    public DashboardController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * 获取店铺关键指标
     * @param merchantId 商家ID
     * @return 关键指标数据
     */
    @GetMapping("/metrics/{merchantId}")
    public Response<java.util.Map<String, Object>> getMetrics(@PathVariable Long merchantId) {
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
    public Response<List<Object>> getSalesTrend(
            @PathVariable Long merchantId,
            @RequestParam(defaultValue = "day") String period) {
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
    public Response<List<Object>> getTopServices(
            @PathVariable Long merchantId,
            @RequestParam(defaultValue = "5") int limit) {
        List<Object> topServices = orderService.getTopServices(merchantId, limit);
        return Response.success(topServices);
    }
}
