package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.skillon.entity.FinanceRecord;
import com.skillon.entity.Coupon;
import com.skillon.constant.OrderStatus;
import com.skillon.entity.Message;
import com.skillon.entity.Merchant;
import com.skillon.entity.Order;
import com.skillon.entity.ServiceEntity;
import com.skillon.entity.UserCoupon;
import com.skillon.mapper.OrderMapper;
import com.skillon.service.FinanceService;
import com.skillon.service.MessageService;
import com.skillon.service.MerchantService;
import com.skillon.service.OrderService;
import com.skillon.service.ServiceService;
import com.skillon.service.CouponService;
import com.skillon.service.UserCouponService;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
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
    private final MerchantService merchantService;
    private final FinanceService financeService;
    private final CouponService couponService;
    private final UserCouponService userCouponService;

    @Value("${system.user-id}")
    private Long systemUserId;

    public OrderServiceImpl(ServiceService serviceService, MessageService messageService,
                            MerchantService merchantService, FinanceService financeService,
                            CouponService couponService, UserCouponService userCouponService) {
        this.serviceService = serviceService;
        this.messageService = messageService;
        this.merchantService = merchantService;
        this.financeService = financeService;
        this.couponService = couponService;
        this.userCouponService = userCouponService;
    }

    /**
     * 创建订单（带库存检查和乐观锁防超卖）
     * @param order 订单实体
     * @return 创建的订单实体
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Order createOrder(Order order) {
        ServiceEntity service = order.getServiceId() == null ? null : serviceService.getById(order.getServiceId());
        if (service == null || service.getPrice() == null || !Integer.valueOf(1).equals(service.getStatus())) {
            throw new IllegalArgumentException("服务不存在或未上架");
        }
        if (order.getUserId() == null || !service.getMerchantId().equals(order.getMerchantId())) {
            throw new IllegalArgumentException("订单所属用户或商家无效");
        }

        BigDecimal originalPrice = service.getPrice().setScale(2, RoundingMode.HALF_UP);
        BigDecimal discountAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (order.getUserCouponId() != null) {
            UserCoupon userCoupon = userCouponService.getById(order.getUserCouponId());
            Coupon coupon = userCoupon == null ? null : couponService.getById(userCoupon.getCouponId());
            LocalDateTime now = LocalDateTime.now();
            if (userCoupon == null || !order.getUserId().equals(userCoupon.getUserId())
                    || !Integer.valueOf(0).equals(userCoupon.getStatus())
                    || coupon == null || !service.getMerchantId().equals(coupon.getMerchantId())
                    || !Integer.valueOf(2).equals(coupon.getStatus())
                    || (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime()))
                    || (coupon.getEndTime() != null && now.isAfter(coupon.getEndTime()))
                    || (coupon.getMinOrderAmount() != null && originalPrice.compareTo(coupon.getMinOrderAmount()) < 0)) {
                throw new IllegalArgumentException("优惠券不可用于当前订单");
            }
            if (Integer.valueOf(1).equals(coupon.getType())) {
                discountAmount = coupon.getValue().min(originalPrice);
            } else if (Integer.valueOf(2).equals(coupon.getType())) {
                discountAmount = originalPrice.multiply(BigDecimal.ONE.subtract(coupon.getValue()));
            } else {
                throw new IllegalArgumentException("优惠券类型无效");
            }
            discountAmount = discountAmount.max(BigDecimal.ZERO).min(originalPrice).setScale(2, RoundingMode.HALF_UP);
        }
        order.setMerchantId(service.getMerchantId());
        order.setOriginalPrice(originalPrice);
        order.setDiscountAmount(discountAmount);
        order.setPrice(originalPrice.subtract(discountAmount).setScale(2, RoundingMode.HALF_UP));
        // 检查并扣减库存（仅对限量服务生效）
        if (order.getServiceId() != null) {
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
        order.setStatus(OrderStatus.UNPAID);
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        if (!save(order)) {
            throw new IllegalStateException("订单创建失败");
        }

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
        queryWrapper.orderByDesc(Order::getCreateTime);

        if (page != null && size != null) {
            return page(new Page<>(Math.max(page, 1), Math.max(size, 1)), queryWrapper).getRecords();
        }

        return list(queryWrapper);
    }

    @Override
    public long countOrdersByUserId(Long userId, Integer status) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId);
        if (status != null) {
            queryWrapper.eq(Order::getStatus, status);
        }
        return count(queryWrapper);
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
        queryWrapper.orderByDesc(Order::getCreateTime);

        if (page != null && size != null) {
            return page(new Page<>(Math.max(page, 1), Math.max(size, 1)), queryWrapper).getRecords();
        }

        return list(queryWrapper);
    }

    @Override
    public long countOrdersByMerchantId(Long merchantId, Integer status) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId);
        if (status != null) {
            queryWrapper.eq(Order::getStatus, status);
        }
        return count(queryWrapper);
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
        return updateOrderStatus(orderId, status, 1);
    }

    @Override
    public boolean updateOrderStatus(Long orderId, Integer status, Integer operatorRole) {
        Order order = getById(orderId);
        if (order == null || status == null) {
            return false;
        }
        int currentStatus = order.getStatus() == null ? OrderStatus.UNPAID : order.getStatus();
        boolean allowed = Integer.valueOf(1).equals(operatorRole)
                ? OrderStatus.canAdminTransition(currentStatus, status)
                : Integer.valueOf(2).equals(operatorRole)
                    && OrderStatus.canMerchantTransition(currentStatus, status);
        if (!allowed) {
            return false;
        }
        order.setStatus(status);
        order.setUpdateTime(LocalDateTime.now());
        if (status == OrderStatus.IN_SERVICE && order.getServiceTime() == null) {
            order.setServiceTime(LocalDateTime.now());
        }
        if (status == OrderStatus.WAITING_CONFIRMATION) {
            order.setApplyCompleteTime(LocalDateTime.now());
        }
        boolean updated = update(order, new LambdaQueryWrapper<Order>()
                .eq(Order::getId, orderId)
                .eq(Order::getStatus, currentStatus));
        if (updated && (status == OrderStatus.WAITING_SERVICE
                || status == OrderStatus.IN_SERVICE
                || status == OrderStatus.WAITING_CONFIRMATION)) {
            String content = switch (status) {
                case OrderStatus.WAITING_SERVICE -> "订单 " + order.getOrderNo() + " 已接单，商家将按约定时间提供服务。";
                case OrderStatus.IN_SERVICE -> "订单 " + order.getOrderNo() + " 已开始服务。";
                case OrderStatus.WAITING_CONFIRMATION -> "订单 " + order.getOrderNo() + " 已完成服务，请及时验收。";
                default -> null;
            };
            sendOrderMessage(getMerchantUserId(order.getMerchantId()), order.getUserId(), content);
        }
        return updated;
    }

    /**
     * 支付订单
     * @param orderId 订单ID
     * @param paymentMethod 支付方式
     * @return 是否支付成功
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean payOrder(Long orderId, Integer paymentMethod) {
        return markOrderPaid(orderId, paymentMethod, null);
    }

    /**
     * 取消订单
     * @param orderId 订单ID
     * @return 是否取消成功
     */
    @Override
    public boolean cancelOrder(Long orderId) {
        return cancelOrder(orderId, false);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean cancelOrder(Long orderId, boolean admin) {
        Order order = getById(orderId);
        if (order == null || order.getStatus() == null
                || (admin ? !OrderStatus.canCancelBeforeService(order.getStatus())
                          : !OrderStatus.canUserCancel(order.getStatus()))) {
            return false;
        }
        
        // 如果是限量服务，恢复库存
        int currentStatus = order.getStatus();
        order.setStatus(OrderStatus.CANCELLED);
        order.setUpdateTime(LocalDateTime.now());
        boolean updated = update(order, new LambdaQueryWrapper<Order>()
                .eq(Order::getId, orderId)
                .eq(Order::getStatus, currentStatus));
        if (updated && order.getServiceId() != null) {
            ServiceEntity service = serviceService.getById(order.getServiceId());
            if (service != null && Boolean.TRUE.equals(service.getIsLimited())) {
                serviceService.increaseStock(order.getServiceId());
            }
        }
        if (updated && currentStatus != OrderStatus.UNPAID && order.getUserCouponId() != null
                && !userCouponService.releaseCoupon(order.getUserCouponId(), orderId)) {
            throw new IllegalStateException("coupon release failed");
        }
        return updated;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean rejectOrder(Long orderId) {
        Order order = getById(orderId);
        if (order == null || order.getStatus() != OrderStatus.WAITING_ACCEPTANCE) {
            return false;
        }
        boolean updated = cancelOrder(orderId, true);
        if (updated) {
            sendOrderMessage(getMerchantUserId(order.getMerchantId()), order.getUserId(),
                    "订单 " + order.getOrderNo() + " 已被商家拒绝，订单已取消。若已支付，款项将按平台规则处理。");
        }
        return updated;
    }

    /**
     * 完成订单
     * @param orderId 订单ID
     * @return 是否完成成功
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean completeOrder(Long orderId) {
        Order order = getById(orderId);
        if (order == null || order.getStatus() != OrderStatus.WAITING_CONFIRMATION) {
            return false;
        }
        order.setStatus(OrderStatus.COMPLETED);
        order.setUpdateTime(LocalDateTime.now());
        boolean result = update(order, new LambdaQueryWrapper<Order>()
                .eq(Order::getId, orderId)
                .eq(Order::getStatus, OrderStatus.WAITING_CONFIRMATION));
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
            if (!financeService.save(financeRecord)) {
                throw new IllegalStateException("finance record creation failed");
            }
            sendOrderMessage(systemUserId, order.getUserId(), "订单 " + order.getOrderNo() + " 已完成，感谢您的使用。");

            Message message = new Message();
            message.setSenderId(systemUserId);
            message.setReceiverId(getMerchantUserId(order.getMerchantId()));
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
        // 使用 SQL SUM 聚合查询，避免全量加载
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("COALESCE(SUM(price), 0) as total")
                .eq("merchant_id", merchantId)
                .eq("status", OrderStatus.COMPLETED);
        List<Map<String, Object>> result = baseMapper.selectMaps(queryWrapper);
        return result.isEmpty() ? 0 : ((Number) result.get(0).get("total")).doubleValue();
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
                .in(Order::getStatus, OrderStatus.PAID, OrderStatus.WAITING_ACCEPTANCE,
                        OrderStatus.WAITING_SERVICE, OrderStatus.IN_SERVICE, OrderStatus.WAITING_CONFIRMATION);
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
        LocalDateTime startDate = now.minusDays(6).toLocalDate().atStartOfDay();

        // 一条 SQL 按天分组聚合，替代 7 次独立查询
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("DATE(create_time) as date", "COUNT(*) as orders", "COALESCE(SUM(price), 0) as revenue")
                .eq("merchant_id", merchantId)
                .eq("status", OrderStatus.COMPLETED)
                .ge("create_time", startDate)
                .groupBy("DATE(create_time)")
                .orderByAsc("DATE(create_time)");

        List<Map<String, Object>> dbResults = baseMapper.selectMaps(queryWrapper);
        Map<String, Map<String, Object>> resultMap = new HashMap<>();
        for (Map<String, Object> row : dbResults) {
            resultMap.put(row.get("date").toString(), row);
        }

        for (int i = 6; i >= 0; i--) {
            LocalDate date = now.minusDays(i).toLocalDate();
            String dateStr = date.toString();
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", dateStr);

            Map<String, Object> dbRow = resultMap.get(dateStr);
            if (dbRow != null) {
                dayData.put("revenue", ((Number) dbRow.get("revenue")).doubleValue());
                dayData.put("orders", ((Number) dbRow.get("orders")).intValue());
            } else {
                dayData.put("revenue", 0.0);
                dayData.put("orders", 0);
            }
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
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .eq(Order::getStatus, OrderStatus.COMPLETED);
        List<Order> orders = list(queryWrapper);

        Map<Long, Integer> serviceOrderCount = new HashMap<>();
        for (Order order : orders) {
            serviceOrderCount.put(order.getServiceId(), serviceOrderCount.getOrDefault(order.getServiceId(), 0) + 1);
        }

        List<Map.Entry<Long, Integer>> sortedServices = serviceOrderCount.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(limit)
                .collect(Collectors.toList());

        // 批量查询服务信息（修复 N+1 问题）
        List<Long> serviceIds = sortedServices.stream()
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        Map<Long, ServiceEntity> serviceMap = serviceIds.isEmpty() ? Collections.emptyMap() :
                serviceService.listByIds(serviceIds).stream()
                        .collect(Collectors.toMap(ServiceEntity::getId, s -> s));

        List<Object> topServices = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : sortedServices) {
            ServiceEntity service = serviceMap.get(entry.getKey());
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
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime threshold = now.minusDays(3);

        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, OrderStatus.WAITING_CONFIRMATION)
                .isNotNull(Order::getApplyCompleteTime)
                .le(Order::getApplyCompleteTime, threshold);

        List<Order> orders = list(queryWrapper);

        for (Order order : orders) {
            completeOrder(order.getId());
        }
    }

    /**
     * 自动取消未支付订单
     */
    @Override
    public void cancelUnpaidOrders() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime threshold = now.minusMinutes(30);

        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, OrderStatus.UNPAID)
                .isNotNull(Order::getCreateTime)
                .le(Order::getCreateTime, threshold);

        List<Order> orders = list(queryWrapper);

        for (Order order : orders) {
            // 恢复库存（如果是限量服务）
            cancelOrder(order.getId(), true);
        }
    }

    /**
     * 自动取消未接单订单
     */
    @Override
    public void cancelUnacceptedOrders() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime threshold = now.minusHours(24);

        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, OrderStatus.WAITING_ACCEPTANCE)
                .isNotNull(Order::getPaymentTime)
                .le(Order::getPaymentTime, threshold);

        List<Order> orders = list(queryWrapper);

        for (Order order : orders) {
            cancelOrder(order.getId(), true);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean markOrderPaid(Long orderId, Integer paymentMethod, String tradeNo) {
        Order order = getById(orderId);
        if (order == null || order.getStatus() != OrderStatus.UNPAID
                || paymentMethod == null || paymentMethod < 1 || paymentMethod > 3) {
            return false;
        }
        order.setStatus(OrderStatus.WAITING_ACCEPTANCE);
        order.setPaymentMethod(paymentMethod);
        order.setPaymentTime(LocalDateTime.now());
        order.setTradeNo(tradeNo);
        order.setUpdateTime(LocalDateTime.now());
        boolean updated = update(order, new LambdaQueryWrapper<Order>()
                .eq(Order::getId, orderId)
                .eq(Order::getStatus, OrderStatus.UNPAID));
        if (updated) {
            if (order.getUserCouponId() != null
                    && !userCouponService.useCoupon(order.getUserCouponId(), orderId)) {
                throw new IllegalStateException("优惠券已失效，请重新下单");
            }
            ServiceEntity service = serviceService.getById(order.getServiceId());
            if (service != null) {
                service.setOrderCount(service.getOrderCount() == null ? 1 : service.getOrderCount() + 1);
                serviceService.updateById(service);
            }
            Message message = new Message();
            message.setSenderId(systemUserId);
            message.setReceiverId(getMerchantUserId(order.getMerchantId()));
            message.setContent("Order " + order.getOrderNo() + " paid, please accept it");
            message.setType(2);
            messageService.sendMessage(message);
        }
        return updated;
    }

    private Long getMerchantUserId(Long merchantId) {
        if (merchantId == null) {
            return null;
        }
        Merchant merchant = merchantService.getById(merchantId);
        return merchant == null ? null : merchant.getUserId();
    }

    private void sendOrderMessage(Long senderId, Long receiverId, String content) {
        if (senderId == null || receiverId == null || content == null) {
            return;
        }
        Message message = new Message();
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(content);
        message.setType(2);
        messageService.sendMessage(message);
    }
}
