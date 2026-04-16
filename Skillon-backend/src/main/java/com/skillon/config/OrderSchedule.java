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
     * 每小时检查一次超时订单
     * cron表达式：0 0 * * * ?  表示每小时的第0分钟执行
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void checkOverdueOrders() {
        System.out.println("定时任务：开始检查超时订单...");
        orderService.autoCompleteOverdueOrders();
    }
}
