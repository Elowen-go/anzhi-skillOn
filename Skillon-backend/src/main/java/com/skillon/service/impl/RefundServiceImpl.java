package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.FinanceRecord;
import com.skillon.entity.Order;
import com.skillon.entity.Refund;
import com.skillon.constant.OrderStatus;
import com.skillon.mapper.RefundMapper;
import com.skillon.service.FinanceService;
import com.skillon.service.OrderService;
import com.skillon.service.RefundService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RefundServiceImpl extends ServiceImpl<RefundMapper, Refund> implements RefundService {

    private final OrderService orderService;
    private final FinanceService financeService;

    public RefundServiceImpl(OrderService orderService, FinanceService financeService) {
        this.orderService = orderService;
        this.financeService = financeService;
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
        return saved;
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

        refund.setStatus(status);
        refund.setProcessingNotes(processingNotes);
        refund.setUpdateTime(LocalDateTime.now());
        boolean updated = updateById(refund);

        if (updated && status == 1) {
            Order order = orderService.getById(refund.getOrderId());
            if (order != null) {
                order.setStatus(OrderStatus.REFUNDED);
                order.setUpdateTime(LocalDateTime.now());
                boolean orderUpdated = orderService.update(order, new LambdaUpdateWrapper<Order>()
                        .eq(Order::getId, order.getId())
                        .eq(Order::getStatus, OrderStatus.AFTER_SALE));
                if (!orderUpdated) {
                    throw new IllegalStateException("退款订单状态更新失败");
                }

                FinanceRecord financeRecord = new FinanceRecord();
                financeRecord.setMerchantId(order.getMerchantId());
                financeRecord.setType(3);
                financeRecord.setAmount(order.getPrice());
                financeRecord.setStatus(2);
                financeRecord.setOrderNo(order.getOrderNo());
                financeRecord.setRemark("订单退款");
                financeRecord.setCreateTime(LocalDateTime.now());
                financeRecord.setUpdateTime(LocalDateTime.now());
                if (!financeService.save(financeRecord)) {
                    throw new IllegalStateException("refund finance record creation failed");
                }
            }
        }

        if (updated && status == 2) {
            Order order = orderService.getById(refund.getOrderId());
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

        return updated;
    }
}
