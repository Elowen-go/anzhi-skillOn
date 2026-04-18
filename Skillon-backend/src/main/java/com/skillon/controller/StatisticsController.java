package com.skillon.controller;

import com.skillon.entity.Response;
import com.skillon.service.StatisticsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 统计控制器
 */
@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    /**
     * 获取基础统计数据
     */
    @GetMapping("/basic")
    public Response<Map<String, Object>> getBasicStats() {
        return Response.success(statisticsService.getBasicStats());
    }

    /**
     * 获取技能交换统计
     */
    @GetMapping("/skill-exchange")
    public Response<Map<String, Object>> getSkillExchangeStats() {
        return Response.success(statisticsService.getSkillExchangeStats());
    }

    /**
     * 获取订单趋势
     */
    @GetMapping("/order-trend")
    public Response<Map<String, Object>> getOrderTrend(@RequestParam(defaultValue = "7") int days) {
        return Response.success(statisticsService.getOrderTrend(days));
    }

    /**
     * 获取收入趋势
     */
    @GetMapping("/revenue-trend")
    public Response<Map<String, Object>> getRevenueTrend(@RequestParam(defaultValue = "7") int days) {
        return Response.success(statisticsService.getRevenueTrend(days));
    }

    /**
     * 获取技能交换状态分布
     */
    @GetMapping("/skill-exchange-status")
    public Response<List<Map<String, Object>>> getSkillExchangeStatusDistribution() {
        return Response.success(statisticsService.getSkillExchangeStatusDistribution());
    }

    /**
     * 获取热门城市
     */
    @GetMapping("/top-cities")
    public Response<Map<String, Object>> getTopCities(@RequestParam(defaultValue = "10") int limit) {
        return Response.success(statisticsService.getTopCities(limit));
    }
}
