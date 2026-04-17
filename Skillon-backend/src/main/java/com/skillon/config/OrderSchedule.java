package com.skillon.config;

import com.skillon.service.OrderService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderSchedule {

    private final OrderService orderService;

    public OrderSchedule(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * 每10分钟检查一次超时订单
     */
    @Scheduled(cron = "0 */10 * * * ?")
    public void checkOverdueOrders() {
        System.out.println("定时任务：开始检查超时订单...");
        // 1. 待验收订单超3天自动完成
        orderService.autoCompleteOverdueOrders();
        // 2. 待支付订单超30分钟自动取消
        orderService.cancelUnpaidOrders();
        // 3. 待接单订单超24小时自动取消
        orderService.cancelUnacceptedOrders();
    }
}
