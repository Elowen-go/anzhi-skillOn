package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.Merchant;
import com.skillon.mapper.MerchantMapper;
import com.skillon.service.MerchantService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MerchantServiceImpl extends ServiceImpl<MerchantMapper, Merchant> implements MerchantService {

    @Override
    public Merchant getByUserId(Long userId) {
        return getOne(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getUserId, userId));
    }

    @Override
    public List<Merchant> getByStatus(Integer status) {
        return list(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getStatus, status));
    }

    @Override
    public boolean applyForMerchant(Merchant merchant) {
        merchant.setStatus(0);
        merchant.setCreateTime(LocalDateTime.now());
        merchant.setUpdateTime(LocalDateTime.now());
        return save(merchant);
    }

    @Override
    public boolean updateMerchantStatus(Long id, Integer isEnabled) {
        Merchant merchant = new Merchant();
        merchant.setId(id);
        merchant.setIsEnabled(isEnabled);
        merchant.setUpdateTime(LocalDateTime.now());
        return updateById(merchant);
    }

    @Override
    public boolean updateMerchantInfo(Merchant merchant) {
        merchant.setUpdateTime(LocalDateTime.now());
        return updateById(merchant);
    }
}
