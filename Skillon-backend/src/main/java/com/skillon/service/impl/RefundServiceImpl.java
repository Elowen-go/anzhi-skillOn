package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.Refund;
import com.skillon.mapper.RefundMapper;
import com.skillon.service.RefundService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RefundServiceImpl extends ServiceImpl<RefundMapper, Refund> implements RefundService {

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
    public boolean applyForRefund(Refund refund) {
        refund.setStatus(0);
        refund.setCreateTime(LocalDateTime.now());
        refund.setUpdateTime(LocalDateTime.now());
        return save(refund);
    }

    @Override
    public boolean processRefund(Long id, Integer status, String processingNotes) {
        Refund refund = new Refund();
        refund.setId(id);
        refund.setStatus(status);
        refund.setProcessingNotes(processingNotes);
        refund.setUpdateTime(LocalDateTime.now());
        return updateById(refund);
    }
}
