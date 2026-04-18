package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.PaymentMethod;
import com.skillon.mapper.PaymentMethodMapper;
import com.skillon.service.PaymentMethodService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 支付方式服务实现
 */
@Service
public class PaymentMethodServiceImpl extends ServiceImpl<PaymentMethodMapper, PaymentMethod> implements PaymentMethodService {

    @Override
    public List<PaymentMethod> getByMerchantId(Long merchantId) {
        return getList(new LambdaQueryWrapper<PaymentMethod>()
                .eq(PaymentMethod::getMerchantId, merchantId)
                .orderByDesc(PaymentMethod::getCreateTime));
    }

    @Override
    public PaymentMethod getByIdAndMerchantId(Long id, Long merchantId) {
        return getOne(new LambdaQueryWrapper<PaymentMethod>()
                .eq(PaymentMethod::getId, id)
                .eq(PaymentMethod::getMerchantId, merchantId));
    }

    private List<PaymentMethod> getList(LambdaQueryWrapper<PaymentMethod> queryWrapper) {
        return baseMapper.selectList(queryWrapper);
    }
}
