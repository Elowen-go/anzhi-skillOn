package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.Merchant;

import java.util.List;

public interface MerchantService extends IService<Merchant> {
    Merchant getByUserId(Long userId);
    List<Merchant> getByStatus(Integer status);
    boolean applyForMerchant(Merchant merchant);
    boolean updateMerchantStatus(Long id, Integer status);
    boolean updateMerchantInfo(Merchant merchant);
}
