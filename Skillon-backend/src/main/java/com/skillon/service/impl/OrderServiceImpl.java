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
     * 创建订单（带库存检查和乐观锁防超卖）
     * @param order 订单实体
     * @return 创建的订单实体
     */
    @Override
    public Order createOrder(Order order) {
        // 检查并扣减库存（仅对限量服务生效）
        if (order.getServiceId() != null) {
            ServiceEntity service = serviceService.getById(order.getServiceId());
            
            if (service != null && Boolean.TRUE.equals(service.getIsLimited())) {
                // 限量服务：检查库存是否充足
                if (service.getStock() == null || service.getStock() <= 0) {
                    throw new RuntimeException("该服务已售罄，无法下单");
                }
                
                // 使用乐观锁扣减库存（防止并发超卖）
                boolean stockUpdated = serviceService.decreaseStock(service.getId());
                if (!stockUpdated) {
                    throw new RuntimeException("库存扣减失败，请稍后重试");
                }
            }
        }

        // 创建订单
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
     * 根据订单号获取订单
     * @param orderNo 订单号
     * @return 订单实体
     */
    @Override
    public Order getByOrderNo(String orderNo) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderNo, orderNo);
        return getOne(queryWrapper);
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
        
        // 如果是限量服务，恢复库存
        if (order.getServiceId() != null) {
            ServiceEntity service = serviceService.getById(order.getServiceId());
            if (service != null && Boolean.TRUE.equals(service.getIsLimited())) {
                serviceService.increaseStock(order.getServiceId());
            }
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
        Order order = getById(orderId);
        if (order == null) {
            return false;
        }
        if (order.getStatus() != 1 && order.getStatus() != 2 && order.getStatus() != 5) {
            return false;
        }
        order.setStatus(6);
        order.setUpdateTime(LocalDateTime.now());
        boolean result = updateById(order);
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
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 5)
                .isNotNull(Order::getApplyCompleteTime);

        List<Order> orders = list(queryWrapper);

        LocalDateTime now = LocalDateTime.now();

        for (Order order : orders) {
            if (order.getApplyCompleteTime() != null) {
                long days = java.time.Duration.between(order.getApplyCompleteTime(), now).toDays();

                if (days >= 3) {
                    completeOrder(order.getId());
                }
            }
        }
    }

    /**
     * 自动取消未支付订单
     */
    @Override
    public void cancelUnpaidOrders() {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 0);

        List<Order> orders = list(queryWrapper);

        LocalDateTime now = LocalDateTime.now();

        for (Order order : orders) {
            if (order.getCreateTime() != null) {
                long minutes = java.time.Duration.between(order.getCreateTime(), now).toMinutes();

                if (minutes >= 30) {
                    // 恢复库存（如果是限量服务）
                    if (order.getServiceId() != null) {
                        ServiceEntity service = serviceService.getById(order.getServiceId());
                        if (service != null && Boolean.TRUE.equals(service.getIsLimited())) {
                            serviceService.increaseStock(order.getServiceId());
                        }
                    }
                    
                    order.setStatus(9);
                    order.setUpdateTime(now);
                    updateById(order);
                }
            }
        }
    }

    /**
     * 自动取消未接单订单
     */
    @Override
    public void cancelUnacceptedOrders() {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 2);

        List<Order> orders = list(queryWrapper);

        LocalDateTime now = LocalDateTime.now();

        for (Order order : orders) {
            if (order.getPaymentTime() != null) {
                long hours = java.time.Duration.between(order.getPaymentTime(), now).toHours();

                if (hours >= 24) {
                    order.setStatus(9);
                    order.setUpdateTime(now);
                    updateById(order);
                }
            }
        }
    }
}
