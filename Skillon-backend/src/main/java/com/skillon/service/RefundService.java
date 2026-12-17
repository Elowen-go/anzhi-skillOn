package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.Refund;

import java.util.List;

public interface RefundService extends IService<Refund> {
    Refund getByOrderId(Long orderId);
    List<Refund> getByUserId(Long userId);
    List<Refund> getByStatus(Integer status);
    List<Refund> getByMerchantUserId(Long userId);
    boolean applyForRefund(Refund refund);
    boolean respondToRefund(Long id, Long merchantUserId, Integer merchantStatus, String merchantNotes);
    boolean processRefund(Long id, Integer status, String processingNotes);
}
