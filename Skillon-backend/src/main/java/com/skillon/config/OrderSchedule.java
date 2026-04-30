package com.skillon.config;

import com.skillon.service.OrderService;
import com.skillon.utils.RedisLockUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderSchedule {

    private final OrderService orderService;

    @Autowired
    private RedisLockUtil redisLockUtil;

    public OrderSchedule(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * 每10分钟检查一次超时订单
     */
    @Scheduled(cron = "0 */10 * * * ?")
    public void checkOverdueOrders() {
        String lockKey = "schedule:order";
        // 尝试获取锁，锁过期时间3分钟，防止死锁
        boolean locked = redisLockUtil.tryLock(lockKey, 180);
        if (!locked) {
            // 没获取到锁，直接返回，说明其他实例正在执行
            return;
        }
        try {
            // 1. 待验收订单超3天自动完成
            orderService.autoCompleteOverdueOrders();
            // 2. 待支付订单超30分钟自动取消
            orderService.cancelUnpaidOrders();
            // 3. 待接单订单超24小时自动取消
            orderService.cancelUnacceptedOrders();
        } finally {
            // 执行完释放锁
            redisLockUtil.unlock(lockKey);
        }
    }
}
