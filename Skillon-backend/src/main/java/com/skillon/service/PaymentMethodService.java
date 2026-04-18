package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.PaymentMethod;

import java.util.List;

/**
 * 支付方式服务
 */
public interface PaymentMethodService extends IService<PaymentMethod> {
    List<PaymentMethod> getByMerchantId(Long merchantId);
    PaymentMethod getByIdAndMerchantId(Long id, Long merchantId);
}
