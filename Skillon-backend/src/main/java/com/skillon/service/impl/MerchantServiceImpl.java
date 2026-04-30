package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.Merchant;
import com.skillon.mapper.MerchantMapper;
import com.skillon.service.MerchantService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MerchantServiceImpl extends ServiceImpl<MerchantMapper, Merchant> implements MerchantService {

    @Override
    @Cacheable(value = "merchants", key = "'userId:' + #userId")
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
    @CacheEvict(value = "merchants", allEntries = true)
    public boolean updateMerchantStatus(Long id, Integer isEnabled) {
        Merchant merchant = new Merchant();
        merchant.setId(id);
        merchant.setIsEnabled(isEnabled);
        merchant.setUpdateTime(LocalDateTime.now());
        return updateById(merchant);
    }

    @Override
    @CacheEvict(value = "merchants", allEntries = true)
    public boolean updateMerchantInfo(Merchant merchant) {
        merchant.setUpdateTime(LocalDateTime.now());
        return updateById(merchant);
    }
    
    @Override
    @Cacheable(value = "merchants", key = "'id:' + #id")
    public Merchant getById(Serializable id) {
        return super.getById(id);
    }
    
    @Override
    @CacheEvict(value = "merchants", allEntries = true)
    public boolean updateById(Merchant entity) {
        return super.updateById(entity);
    }
}
