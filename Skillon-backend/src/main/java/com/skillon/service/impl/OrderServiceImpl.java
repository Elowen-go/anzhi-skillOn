package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.FinanceRecord;
import com.skillon.entity.Message;
import com.skillon.entity.Order;
import com.skillon.entity.ServiceEntity;
import com.skillon.mapper.OrderMapper;
import com.skillon.service.FinanceService;
import com.skillon.service.MessageService;
import com.skillon.service.OrderService;
import com.skillon.service.ServiceService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final ServiceService serviceService;
    private final MessageService messageService;
    private final FinanceService financeService;

    public OrderServiceImpl(ServiceService serviceService, MessageService messageService, FinanceService financeService) {
        this.serviceService = serviceService;
        this.messageService = messageService;
        this.financeService = financeService;
    }

    /**
     * 创建订单
     * @param order 订单实体
     * @return 创建的订单实体
     */
    @Override
    public Order createOrder(Order order) {
        order.setOrderNo("ORDER" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setStatus(0);
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        save(order);

        Message message = new Message();
        message.setSenderId(1L);
        message.setReceiverId(order.getMerchantId());
        message.setContent("您有一个新的订单 " + order.getOrderNo() + " 待处理");
        message.setType(2);
        messageService.sendMessage(message);

        return order;
    }

    /**
     * 获取用户订单列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @param status 订单状态
     * @return 订单列表
     */
    @Override
    public List<Order> getOrdersByUserId(Long userId, Integer page, Integer size, Integer status) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId);

        if (status != null) {
            queryWrapper.eq(Order::getStatus, status);
        }

        if (page != null && size != null) {
            int offset = (page - 1) * size;
            queryWrapper.last("LIMIT " + offset + ", " + size);
        }

        return list(queryWrapper);
    }

    /**
     * 获取商户订单列表
     * @param merchantId 商户ID
     * @param page 页码
     * @param size 每页数量
     * @param status 订单状态
     * @return 订单列表
     */
    @Override
    public List<Order> getOrdersByMerchantId(Long merchantId, Integer page, Integer size, Integer status) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId);

        if (status != null) {
            queryWrapper.eq(Order::getStatus, status);
        }

        if (page != null && size != null) {
            int offset = (page - 1) * size;
            queryWrapper.last("LIMIT " + offset + ", " + size);
        }

        return list(queryWrapper);
    }

    /**
     * 获取订单详情
     * @param orderId 订单ID
     * @return 订单实体
     */
    @Override
    public Order getOrderById(Long orderId) {
        return getById(orderId);
    }

    /**
     * 更新订单状态
     * @param orderId 订单ID
     * @param status 订单状态
     * @return 是否更新成功
     */
    @Override
    public boolean updateOrderStatus(Long orderId, Integer status) {
        Order order = getById(orderId);
        if (order == null) {
            return false;
        }
        order.setStatus(status);
        order.setUpdateTime(LocalDateTime.now());
        if (status == 5) {
            order.setApplyCompleteTime(LocalDateTime.now());
        }
        return updateById(order);
    }

    /**
     * 支付订单
     * @param orderId 订单ID
     * @param paymentMethod 支付方式
     * @return 是否支付成功
     */
    @Override
    public boolean payOrder(Long orderId, Integer paymentMethod) {
        Order order = getById(orderId);
        if (order == null || order.getStatus() != 0) {
            return false;
        }
        order.setStatus(2); // 支付后状态为待接单
        order.setPaymentMethod(paymentMethod);
        order.setPaymentTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        boolean result = updateById(order);
        if (result) {
            ServiceEntity service = serviceService.getById(order.getServiceId());
            if (service != null) {
                service.setOrderCount(service.getOrderCount() + 1);
                serviceService.updateById(service);
            }

            Message message = new Message();
            message.setSenderId(1L);
            message.setReceiverId(order.getMerchantId());
            message.setContent("订单 " + order.getOrderNo() + " 已支付，请及时处理");
            message.setType(2);
            messageService.sendMessage(message);
        }
        return result;
    }

    /**
     * 取消订单
     * @param orderId 订单ID
     * @return 是否取消成功
     */
    @Override
    public boolean cancelOrder(Long orderId) {
        Order order = getById(orderId);
        if (order == null || order.getStatus() > 5) {
            return false;
        }
        order.setStatus(9);
        order.setUpdateTime(LocalDateTime.now());
        return updateById(order);
    }

    /**
     * 完成订单
     * @param orderId 订单ID
     * @return 是否完成成功
     */
    @Override
    public boolean completeOrder(Long orderId) {
        System.out.println("开始完成订单，orderId: " + orderId);
        Order order = getById(orderId);
        if (order == null) {
            System.out.println("订单不存在，orderId: " + orderId);
            return false;
        }
        System.out.println("找到订单，当前状态: " + order.getStatus());
        if (order.getStatus() != 1 && order.getStatus() != 2 && order.getStatus() != 5) {
            System.out.println("订单状态不满足条件，当前状态: " + order.getStatus());
            return false;
        }
        order.setStatus(6);
        order.setUpdateTime(LocalDateTime.now());
        boolean result = updateById(order);
        System.out.println("更新订单结果: " + result);
        if (result) {
            FinanceRecord financeRecord = new FinanceRecord();
            financeRecord.setMerchantId(order.getMerchantId());
            financeRecord.setType(1);
            financeRecord.setAmount(order.getPrice());
            financeRecord.setStatus(2);
            financeRecord.setOrderNo(order.getOrderNo());
            financeRecord.setRemark("订单收入");
            financeRecord.setCreateTime(LocalDateTime.now());
            financeRecord.setUpdateTime(LocalDateTime.now());
            financeService.save(financeRecord);

            Message message = new Message();
            message.setSenderId(1L);
            message.setReceiverId(order.getMerchantId());
            message.setContent("订单 " + order.getOrderNo() + " 已完成");
            message.setType(2);
            messageService.sendMessage(message);
        }
        return result;
    }

    /**
     * 获取商户订单总数
     * @param merchantId 商户ID
     * @return 订单总数
     */
    @Override
    public long getTotalOrders(Long merchantId) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId);
        return count(queryWrapper);
    }

    /**
     * 获取商户订单总金额
     * @param merchantId 商户ID
     * @return 订单总金额
     */
    @Override
    public double getTotalRevenue(Long merchantId) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .in(Order::getStatus, 1, 6);
        List<Order> orders = list(queryWrapper);
        return orders.stream().mapToDouble(order -> order.getPrice().doubleValue()).sum();
    }

    /**
     * 获取商户待处理订单总数
     * @param merchantId 商户ID
     * @return 待处理订单总数
     */
    @Override
    public long getPendingOrders(Long merchantId) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .in(Order::getStatus, 1, 2);
        return count(queryWrapper);
    }

    /**
     * 获取商户销售趋势
     * @param merchantId 商户ID
     * @param period 时间周期，"7d"或"30d"
     * @return 销售趋势数据
     */
    @Override
    public List<Object> getSalesTrend(Long merchantId, String period) {
        List<Object> trend = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (int i = 6; i >= 0; i--) {
            LocalDateTime date = now.minusDays(i);
            LocalDateTime startOfDay = date.toLocalDate().atStartOfDay();
            LocalDateTime endOfDay = date.toLocalDate().atTime(23, 59, 59);

            LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                    .eq(Order::getMerchantId, merchantId)
                    .in(Order::getStatus, 1, 6)
                    .ge(Order::getCreateTime, startOfDay)
                    .le(Order::getCreateTime, endOfDay);

            List<Order> orders = list(queryWrapper);
            double dayRevenue = orders.stream().mapToDouble(order -> order.getPrice().doubleValue()).sum();

            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.toLocalDate().toString());
            dayData.put("revenue", dayRevenue);
            dayData.put("orders", orders.size());
            trend.add(dayData);
        }

        return trend;
    }

    /**
     * 获取商户热门服务
     * @param merchantId 商户ID
     * @param limit 返回数量限制
     * @return 热门服务数据
     */
    @Override
    public List<Object> getTopServices(Long merchantId, int limit) {
        Map<Long, Integer> serviceOrderCount = new HashMap<>();

        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .in(Order::getStatus, 1, 6);
        List<Order> orders = list(queryWrapper);

        for (Order order : orders) {
            serviceOrderCount.put(order.getServiceId(), serviceOrderCount.getOrDefault(order.getServiceId(), 0) + 1);
        }

        List<Map.Entry<Long, Integer>> sortedServices = serviceOrderCount.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(limit)
                .collect(Collectors.toList());

        List<Object> topServices = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : sortedServices) {
            ServiceEntity service = serviceService.getById(entry.getKey());
            if (service != null) {
                Map<String, Object> serviceData = new HashMap<>();
                serviceData.put("serviceId", service.getId());
                serviceData.put("serviceName", service.getTitle());
                serviceData.put("orderCount", entry.getValue());
                topServices.add(serviceData);
            }
        }

        return topServices;
    }

    /**
     * 自动完成超时订单
     */
    @Override
    public void autoCompleteOverdueOrders() {
        System.out.println("开始检查超时订单...");

        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 5)
                .isNotNull(Order::getApplyCompleteTime);

        List<Order> orders = list(queryWrapper);

        int autoCompletedCount = 0;
        LocalDateTime now = LocalDateTime.now();

        for (Order order : orders) {
            if (order.getApplyCompleteTime() != null) {
                long days = java.time.Duration.between(order.getApplyCompleteTime(), now).toDays();

                if (days >= 3) {
                    System.out.println("自动完成订单: " + order.getOrderNo() + "，申请时间: " + order.getApplyCompleteTime());
                    completeOrder(order.getId());
                    autoCompletedCount++;
                }
            }
        }

        System.out.println("检查完成，自动完成订单数: " + autoCompletedCount);
    }

    /**
     * 自动取消未支付订单
     */
    @Override
    public void cancelUnpaidOrders() {
        System.out.println("开始检查未支付订单超时...");

        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 0);

        List<Order> orders = list(queryWrapper);

        int cancelledCount = 0;
        LocalDateTime now = LocalDateTime.now();

        for (Order order : orders) {
            if (order.getCreateTime() != null) {
                long minutes = java.time.Duration.between(order.getCreateTime(), now).toMinutes();

                if (minutes >= 30) {
                    System.out.println("自动取消未支付订单: " + order.getOrderNo() + "，下单时间: " + order.getCreateTime());

                    order.setStatus(9);
                    order.setUpdateTime(now);
                    updateById(order);
                    cancelledCount++;
                }
            }
        }

        System.out.println("检查完成，自动取消未支付订单数: " + cancelledCount);
    }

    /**
     * 自动取消未接单订单
     */
    @Override
    public void cancelUnacceptedOrders() {
        System.out.println("开始检查未接单订单超时...");

        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 2);

        List<Order> orders = list(queryWrapper);

        int cancelledCount = 0;
        LocalDateTime now = LocalDateTime.now();

        for (Order order : orders) {
            if (order.getPaymentTime() != null) {
                long hours = java.time.Duration.between(order.getPaymentTime(), now).toHours();

                if (hours >= 24) {
                    System.out.println("自动取消未接单订单: " + order.getOrderNo() + "，支付时间: " + order.getPaymentTime());

                    order.setStatus(9);
                    order.setUpdateTime(now);
                    updateById(order);
                    cancelledCount++;
                }
            }
        }

        System.out.println("检查完成，自动取消未接单订单数: " + cancelledCount);
    }
}
