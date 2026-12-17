package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.Order;
import com.skillon.entity.Refund;
import com.skillon.entity.Merchant;
import com.skillon.entity.ServiceEntity;
import com.skillon.entity.User;
import com.skillon.constant.OrderStatus;
import com.skillon.mapper.RefundMapper;
import com.skillon.service.MerchantService;
import com.skillon.service.MessageService;
import com.skillon.service.OrderService;
import com.skillon.service.RefundService;
import com.skillon.service.ServiceService;
import com.skillon.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class RefundServiceImpl extends ServiceImpl<RefundMapper, Refund> implements RefundService {

    private final OrderService orderService;
    private final MerchantService merchantService;
    private final ServiceService serviceService;
    private final UserService userService;
    private final MessageService messageService;

    public RefundServiceImpl(OrderService orderService, MerchantService merchantService, ServiceService serviceService,
                             UserService userService, MessageService messageService) {
        this.orderService = orderService;
        this.merchantService = merchantService;
        this.serviceService = serviceService;
        this.userService = userService;
        this.messageService = messageService;
    }
    
    /**
     * 根据订单ID获取退款信息
     * @param orderId 订单ID
     * @return 退款实体或null
     */
    @Override
    public Refund getByOrderId(Long orderId) {
        return getOne(new LambdaQueryWrapper<Refund>()
                .eq(Refund::getOrderId, orderId));
    }
    
    /**
     * 根据用户ID获取退款列表
     * @param userId 用户ID
     * @return 退款列表
     */
    @Override
    public List<Refund> getByUserId(Long userId) {
        return list(new LambdaQueryWrapper<Refund>()
                .eq(Refund::getUserId, userId)
                .orderByDesc(Refund::getCreateTime));
    }
    
    /**
     * 根据退款状态获取退款列表
     * @param status 退款状态（0-待处理，1-已处理，2-已拒绝）
     * @return 退款列表
     */
    @Override
    public List<Refund> getByStatus(Integer status) {
        return list(new LambdaQueryWrapper<Refund>()
                .eq(Refund::getStatus, status)
                .orderByDesc(Refund::getCreateTime));
    }

    @Override
    public List<Refund> getByMerchantUserId(Long userId) {
        Merchant merchant = merchantService.getByUserId(userId);
        if (merchant == null) return List.of();
        List<Order> orders = orderService.list(new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchant.getId()));
        if (orders.isEmpty()) return List.of();
        List<Long> orderIds = orders.stream().map(Order::getId).toList();
        List<Refund> refunds = list(new LambdaQueryWrapper<Refund>()
                .in(Refund::getOrderId, orderIds).orderByDesc(Refund::getCreateTime));
        var orderMap = orders.stream().collect(Collectors.toMap(Order::getId, order -> order));
        for (Refund refund : refunds) {
            Order order = orderMap.get(refund.getOrderId());
            if (order == null) continue;
            refund.setOrderNo(order.getOrderNo());
            refund.setOrderAmount(order.getPrice());
            ServiceEntity service = serviceService.getById(order.getServiceId());
            refund.setServiceName(service == null ? "服务订单" : service.getTitle());
            User customer = userService.getById(order.getUserId());
            refund.setCustomerName(customer == null ? "用户" :
                    (customer.getNickname() == null || customer.getNickname().isBlank()
                            ? customer.getUsername() : customer.getNickname()));
        }
        return refunds;
    }
    
    /**
     * 申请退款
     * @param refund 退款实体
     * @return 是否申请成功
     */
    @Override
    @Transactional
    public boolean applyForRefund(Refund refund) {
        Order order = orderService.getById(refund.getOrderId());
        if (order == null || !OrderStatus.isRefundable(order.getStatus()) || getByOrderId(order.getId()) != null) {
            return false;
        }
        refund.setStatus(0);
        refund.setMerchantStatus(0);
        refund.setCreateTime(LocalDateTime.now());
        refund.setUpdateTime(LocalDateTime.now());
        boolean saved = save(refund);

        if (saved) {
            order.setStatus(OrderStatus.AFTER_SALE);
            order.setUpdateTime(LocalDateTime.now());
            boolean orderUpdated = orderService.update(order, new LambdaUpdateWrapper<Order>()
                    .eq(Order::getId, order.getId())
                    .eq(Order::getStatus, OrderStatus.COMPLETED));
            if (!orderUpdated) {
                throw new IllegalStateException("订单状态更新失败");
            }
        }
        if (saved) {
            Merchant merchant = merchantService.getById(order.getMerchantId());
            if (merchant != null) {
                messageService.sendSystemMessage(merchant.getUserId(),
                        "订单 " + order.getOrderNo() + " 收到退款申请，请及时查看并反馈。", 0);
            }
        }
        return saved;
    }

    @Override
    @Transactional
    public boolean respondToRefund(Long id, Long merchantUserId, Integer merchantStatus, String merchantNotes) {
        if (merchantStatus == null || (merchantStatus != 1 && merchantStatus != 2)) return false;
        Refund refund = getById(id);
        if (refund == null || refund.getStatus() != 0 || !Objects.equals(refund.getMerchantStatus(), 0)) return false;
        Order order = orderService.getById(refund.getOrderId());
        Merchant merchant = order == null ? null : merchantService.getById(order.getMerchantId());
        if (merchant == null || !Objects.equals(merchant.getUserId(), merchantUserId)
                || !Objects.equals(order.getStatus(), OrderStatus.AFTER_SALE)) return false;

        refund.setMerchantStatus(merchantStatus);
        refund.setMerchantNotes(merchantNotes == null ? "" : merchantNotes.trim());
        refund.setMerchantRespondedAt(LocalDateTime.now());
        refund.setUpdateTime(LocalDateTime.now());
        if (!updateById(refund)) return false;

        List<User> admins = userService.list(new LambdaQueryWrapper<User>().eq(User::getRole, 1));
        String opinion = merchantStatus == 1 ? "同意退款" : "对退款申请有异议";
        for (User admin : admins) {
            messageService.sendSystemMessage(admin.getId(), "订单 " + order.getOrderNo() + " 的商家已" + opinion + "，请审核。", 0);
        }
        messageService.sendSystemMessage(refund.getUserId(), "订单 " + order.getOrderNo() + " 的商家已反馈退款申请，平台正在审核。", 0);
        return true;
    }

    /**
     * 处理退款
     * @param id 退款ID
     * @param status 退款状态（1-已处理，2-已拒绝）
     * @param processingNotes 处理备注
     * @return 是否处理成功
     */
    @Override
    @Transactional
    public boolean processRefund(Long id, Integer status, String processingNotes) {
        Refund refund = getById(id);
        if (refund == null || (status != 1 && status != 2) || refund.getStatus() != 0) {
            return false;
        }

        Order order = orderService.getById(refund.getOrderId());
        if (order == null || !Objects.equals(order.getStatus(), OrderStatus.AFTER_SALE)) return false;
        boolean merchantResponded = refund.getMerchantStatus() != null && refund.getMerchantStatus() != 0;
        boolean responseTimedOut = refund.getCreateTime() != null
                && !refund.getCreateTime().plusHours(24).isAfter(LocalDateTime.now());
        if (!merchantResponded && !responseTimedOut) return false;

        refund.setStatus(status);
        refund.setProcessingNotes(processingNotes);
        refund.setUpdateTime(LocalDateTime.now());
        boolean updated = updateById(refund);

        if (updated && status == 1) {
            if (order != null) {
                order.setStatus(OrderStatus.REFUNDED);
                order.setUpdateTime(LocalDateTime.now());
                boolean orderUpdated = orderService.update(order, new LambdaUpdateWrapper<Order>()
                        .eq(Order::getId, order.getId())
                        .eq(Order::getStatus, OrderStatus.AFTER_SALE));
                if (!orderUpdated) {
                    throw new IllegalStateException("退款订单状态更新失败");
                }

            }
        }

        if (updated && status == 2) {
            if (order != null) {
                order.setStatus(OrderStatus.COMPLETED);
                order.setUpdateTime(LocalDateTime.now());
                boolean orderUpdated = orderService.update(order, new LambdaUpdateWrapper<Order>()
                        .eq(Order::getId, order.getId())
                        .eq(Order::getStatus, OrderStatus.AFTER_SALE));
                if (!orderUpdated) {
                    throw new IllegalStateException("退款驳回后的订单状态更新失败");
                }

            }
        }

        if (updated && order != null) {
            String result = status == 1 ? "平台已同意退款申请，订单状态已更新为已退款。"
                    : "平台已驳回退款申请，订单状态已恢复为已完成。";
            messageService.sendSystemMessage(refund.getUserId(), "订单 " + order.getOrderNo() + "：" + result, 0);
            Merchant merchant = merchantService.getById(order.getMerchantId());
            if (merchant != null) {
                messageService.sendSystemMessage(merchant.getUserId(), "订单 " + order.getOrderNo() + "：" + result, 0);
            }
        }

        return updated;
    }
}
