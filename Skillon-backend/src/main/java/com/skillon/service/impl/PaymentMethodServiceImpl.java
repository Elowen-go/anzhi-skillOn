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
    
    /**
     * 根据商户ID获取支付方式列表
     * @param merchantId 商户ID
     * @return 支付方式列表
     */
    @Override
    public List<PaymentMethod> getByMerchantId(Long merchantId) {
        return getList(new LambdaQueryWrapper<PaymentMethod>()
                .eq(PaymentMethod::getMerchantId, merchantId)
                .orderByDesc(PaymentMethod::getCreateTime));
    }
    
    /**
     * 根据ID和商户ID获取支付方式
     * @param id 支付方式ID
     * @param merchantId 商户ID
     * @return 支付方式
     */
    @Override
    public PaymentMethod getByIdAndMerchantId(Long id, Long merchantId) {
        return getOne(new LambdaQueryWrapper<PaymentMethod>()
                .eq(PaymentMethod::getId, id)
                .eq(PaymentMethod::getMerchantId, merchantId));
    }
    
    /**
     * 根据查询条件获取支付方式列表
     * @param queryWrapper 查询条件
     * @return 支付方式列表
     */
    private List<PaymentMethod> getList(LambdaQueryWrapper<PaymentMethod> queryWrapper) {
        return baseMapper.selectList(queryWrapper);
    }
}
