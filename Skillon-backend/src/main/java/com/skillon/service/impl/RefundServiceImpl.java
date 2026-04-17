package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.FinanceRecord;
import com.skillon.entity.Order;
import com.skillon.entity.Refund;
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

    @Override
    public Refund getByOrderId(Long orderId) {
        return getOne(new LambdaQueryWrapper<Refund>()
                .eq(Refund::getOrderId, orderId));
    }

    @Override
    public List<Refund> getByUserId(Long userId) {
        return list(new LambdaQueryWrapper<Refund>()
                .eq(Refund::getUserId, userId)
                .orderByDesc(Refund::getCreateTime));
    }

    @Override
    public List<Refund> getByStatus(Integer status) {
        return list(new LambdaQueryWrapper<Refund>()
                .eq(Refund::getStatus, status)
                .orderByDesc(Refund::getCreateTime));
    }

    @Override
    @Transactional
    public boolean applyForRefund(Refund refund) {
        Order order = orderService.getById(refund.getOrderId());
        if (order == null) {
            return false;
        }
        refund.setStatus(0);
        refund.setCreateTime(LocalDateTime.now());
        refund.setUpdateTime(LocalDateTime.now());
        boolean saved = save(refund);

        if (saved) {
            order.setStatus(7);
            order.setUpdateTime(LocalDateTime.now());
            orderService.updateById(order);
        }
        return saved;
    }

    @Override
    @Transactional
    public boolean processRefund(Long id, Integer status, String processingNotes) {
        Refund refund = getById(id);
        if (refund == null) {
            return false;
        }

        refund.setStatus(status);
        refund.setProcessingNotes(processingNotes);
        refund.setUpdateTime(LocalDateTime.now());
        boolean updated = updateById(refund);

        if (updated && status == 1) {
            Order order = orderService.getById(refund.getOrderId());
            if (order != null) {
                order.setStatus(8);
                order.setUpdateTime(LocalDateTime.now());
                orderService.updateById(order);

                FinanceRecord financeRecord = new FinanceRecord();
                financeRecord.setMerchantId(order.getMerchantId());
                financeRecord.setType(3);
                financeRecord.setAmount(order.getPrice());
                financeRecord.setStatus(2);
                financeRecord.setOrderNo(order.getOrderNo());
                financeRecord.setRemark("订单退款");
                financeRecord.setCreateTime(LocalDateTime.now());
                financeRecord.setUpdateTime(LocalDateTime.now());
                financeService.save(financeRecord);
            }
        }

        if (updated && status == 2) {
            Order order = orderService.getById(refund.getOrderId());
            if (order != null) {
                order.setStatus(6);
                order.setUpdateTime(LocalDateTime.now());
                orderService.updateById(order);

                FinanceRecord financeRecord = new FinanceRecord();
                financeRecord.setMerchantId(order.getMerchantId());
                financeRecord.setType(1);
                financeRecord.setAmount(order.getPrice());
                financeRecord.setStatus(2);
                financeRecord.setOrderNo(order.getOrderNo());
                financeRecord.setRemark("订单收入（驳回退款）");
                financeRecord.setCreateTime(LocalDateTime.now());
                financeRecord.setUpdateTime(LocalDateTime.now());
                financeService.save(financeRecord);
            }
        }

        return updated;
    }
}