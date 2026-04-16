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
        // 生成订单号
        order.setOrderNo("ORDER" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setStatus(0); // 待支付
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        save(order);
        
        // 发送消息通知给商家
        Message message = new Message();
        message.setSenderId(1L); // 系统发送
        message.setReceiverId(order.getMerchantId());
        message.setContent("您有一个新的订单 " + order.getOrderNo() + " 待处理");
        message.setType(2); // 订单消息
        messageService.sendMessage(message);
        
        return order;
    }

    /**
     * 根据用户ID查询订单
     * @param userId 用户ID
     * @param page 分页参数
     * @param size 分页参数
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
     * 根据商户ID查询订单
     * @param merchantId 商户ID
     * @param page 分页参数
     * @param size 分页参数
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
     * 根据订单ID查询订单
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
        // 如果是申请完成（状态5），记录申请时间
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
        order.setStatus(1); // 已支付
        order.setPaymentMethod(paymentMethod);
        order.setPaymentTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        boolean result = updateById(order);
        if (result) {
            // 更新服务的订单次数
            ServiceEntity service = serviceService.getById(order.getServiceId());
            if (service != null) {
                service.setOrderCount(service.getOrderCount() + 1);
                serviceService.updateById(service);
            }
            
            // 发送消息通知给商家
            Message message = new Message();
            message.setSenderId(1L); // 系统发送
            message.setReceiverId(order.getMerchantId());
            message.setContent("订单 " + order.getOrderNo() + " 已支付，请及时处理");
            message.setType(2); // 订单消息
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
        order.setStatus(9); // 已取消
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
        if (order.getStatus() != 1 && order.getStatus() != 5) {
            System.out.println("订单状态不满足条件，当前状态: " + order.getStatus());
            return false;
        }
        order.setStatus(6); // 已完成
        order.setUpdateTime(LocalDateTime.now());
        boolean result = updateById(order);
        System.out.println("更新订单结果: " + result);
        if (result) {
            // 创建财务记录
            FinanceRecord financeRecord = new FinanceRecord();
            financeRecord.setMerchantId(order.getMerchantId());
            financeRecord.setType(1); // 收入
            financeRecord.setAmount(order.getPrice());
            financeRecord.setStatus(2); // 已完成
            financeRecord.setOrderNo(order.getOrderNo());
            financeRecord.setRemark("订单收入");
            financeRecord.setCreateTime(LocalDateTime.now());
            financeRecord.setUpdateTime(LocalDateTime.now());
            financeService.save(financeRecord);
            
            // 发送消息通知给商家
            Message message = new Message();
            message.setSenderId(1L); // 系统发送
            message.setReceiverId(order.getMerchantId());
            message.setContent("订单 " + order.getOrderNo() + " 已完成");
            message.setType(2); // 订单消息
            messageService.sendMessage(message);
        }
        return result;
    }
    
    /**
     * 获取商家总订单数
     * @param merchantId 商家ID
     * @return 总订单数
     */
    @Override
    public long getTotalOrders(Long merchantId) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId);
        return count(queryWrapper);
    }
    
    /**
     * 获取商家总收入
     * @param merchantId 商家ID
     * @return 总收入
     */
    @Override
    public double getTotalRevenue(Long merchantId) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .in(Order::getStatus, 1, 6); // 已支付和已完成的订单
        List<Order> orders = list(queryWrapper);
        return orders.stream().mapToDouble(order -> order.getPrice().doubleValue()).sum();
    }
    
    /**
     * 获取商家待处理订单数
     * @param merchantId 商家ID
     * @return 待处理订单数
     */
    @Override
    public long getPendingOrders(Long merchantId) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .in(Order::getStatus, 1, 2); // 已支付和待接单的订单
        return count(queryWrapper);
    }
    
    /**
     * 获取销售趋势
     * @param merchantId 商家ID
     * @param period 周期：day, week, month
     * @return 销售趋势数据
     */
    @Override
    public List<Object> getSalesTrend(Long merchantId, String period) {
        // 这里简化实现，实际应该根据period参数进行不同的时间分组
        // 目前返回最近7天的数据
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
     * 获取热门服务
     * @param merchantId 商家ID
     * @param limit 限制数量
     * @return 热门服务列表
     */
    @Override
    public List<Object> getTopServices(Long merchantId, int limit) {
        // 这里简化实现，实际应该使用更复杂的查询
        // 目前返回订单数最多的服务
        Map<Long, Integer> serviceOrderCount = new HashMap<>();
        
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .in(Order::getStatus, 1, 6);
        List<Order> orders = list(queryWrapper);
        
        for (Order order : orders) {
            serviceOrderCount.put(order.getServiceId(), serviceOrderCount.getOrDefault(order.getServiceId(), 0) + 1);
        }
        
        // 按订单数排序
        List<Map.Entry<Long, Integer>> sortedServices = serviceOrderCount.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(limit)
                .collect(Collectors.toList());
        
        // 转换为返回格式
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
     * 自动完成超时订单（申请完成后超过3天自动完成）
     */
    @Override
    public void autoCompleteOverdueOrders() {
        System.out.println("开始检查超时订单...");
        
        // 查找状态为待验收（5）且申请完成时间超过3天的订单
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 5)
                .isNotNull(Order::getApplyCompleteTime);
        
        List<Order> orders = list(queryWrapper);
        
        int autoCompletedCount = 0;
        LocalDateTime now = LocalDateTime.now();
        
        for (Order order : orders) {
            if (order.getApplyCompleteTime() != null) {
                // 计算申请完成到现在的天数
                long days = java.time.Duration.between(order.getApplyCompleteTime(), now).toDays();
                
                if (days >= 3) {
                    // 超过3天，自动完成订单
                    System.out.println("自动完成订单: " + order.getOrderNo() + "，申请时间: " + order.getApplyCompleteTime());
                    
                    // 使用completeOrder方法完成订单，这样会创建财务记录和发送消息
                    completeOrder(order.getId());
                    autoCompletedCount++;
                }
            }
        }
        
        System.out.println("检查完成，自动完成订单数: " + autoCompletedCount);
    }
}