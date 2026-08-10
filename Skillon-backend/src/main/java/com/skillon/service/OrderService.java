package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.Order;

import java.util.List;

public interface OrderService extends IService<Order> {
    Order createOrder(Order order);
    List<Order> getOrdersByUserId(Long userId, Integer page, Integer size, Integer status);
    long countOrdersByUserId(Long userId, Integer status);
    List<Order> getOrdersByMerchantId(Long merchantId, Integer page, Integer size, Integer status);
    long countOrdersByMerchantId(Long merchantId, Integer status);
    Order getOrderById(Long orderId);
    Order getByOrderNo(String orderNo);
    boolean updateOrderStatus(Long orderId, Integer status);
    boolean updateOrderStatus(Long orderId, Integer status, Integer operatorRole);
    boolean payOrder(Long orderId, Integer paymentMethod);
    boolean markOrderPaid(Long orderId, Integer paymentMethod, String tradeNo);
    boolean cancelOrder(Long orderId);
    boolean cancelOrder(Long orderId, boolean admin);
    boolean rejectOrder(Long orderId);
    boolean completeOrder(Long orderId);

    // 仪表盘统计方法
    long getTotalOrders(Long merchantId);
    double getTotalRevenue(Long merchantId);
    long getPendingOrders(Long merchantId);
    List<Object> getSalesTrend(Long merchantId, String period); // period: day, week, month
    List<Object> getTopServices(Long merchantId, int limit);

    // 自动完成超时订单
    void autoCompleteOverdueOrders();

    // 取消超时未支付订单（30分钟）
    void cancelUnpaidOrders();

    // 取消超时未接单订单（24小时）
    void cancelUnacceptedOrders();
}
