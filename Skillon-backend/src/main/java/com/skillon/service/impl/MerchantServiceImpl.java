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
    
    /**
     * 根据用户ID获取商户信息
     * @param userId 用户ID
     * @return 商户信息
     */
    @Override
    @Cacheable(value = "merchants", key = "'userId:' + #userId", unless = "#result == null")
    public Merchant getByUserId(Long userId) {
        return getOne(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getUserId, userId));
    }
    
    /**
     * 根据状态获取所有商户
     * @param status 状态（0-待审核，1-已审核，2-已拒绝）
     * @return 商户列表
     */
    @Override
    public List<Merchant> getByStatus(Integer status) {
        return list(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getStatus, status));
    }
    
    /**
     * 提交商户申请
     * @param merchant 商户信息
     * @return 是否成功
     */
    @Override
    public boolean applyForMerchant(Merchant merchant) {
        merchant.setStatus(0);
        merchant.setCreateTime(LocalDateTime.now());
        merchant.setUpdateTime(LocalDateTime.now());
        return save(merchant);
    }
    
    /**
     * 更新商户状态
     * @param id 商户ID
     * @param isEnabled 是否启用（1-启用，0-禁用）
     * @return 是否成功
     */
    @Override
    @CacheEvict(value = "merchants", allEntries = true)
    public boolean updateMerchantStatus(Long id, Integer isEnabled) {
        Merchant merchant = new Merchant();
        merchant.setId(id);
        merchant.setIsEnabled(isEnabled);
        merchant.setUpdateTime(LocalDateTime.now());
        return updateById(merchant);
    }
    
    /**
     * 更新商户信息
     * @param merchant 商户信息
     * @return 是否成功
     */
    @Override
    @CacheEvict(value = "merchants", allEntries = true)
    public boolean updateMerchantInfo(Merchant merchant) {
        merchant.setUpdateTime(LocalDateTime.now());
        return updateById(merchant);
    }
    
    /**
     * 根据商户ID获取商户信息
     * @param id 商户ID
     * @return 商户信息
     */
    @Override
    @Cacheable(value = "merchants", key = "'id:' + #id", unless = "#result == null")
    public Merchant getById(Serializable id) {
        return super.getById(id);
    }
    
    /**
     * 更新商户信息
     * @param entity 商户信息
     * @return 是否成功
     */
    @Override
    @CacheEvict(value = "merchants", allEntries = true)
    public boolean updateById(Merchant entity) {
        return super.updateById(entity);
    }
}
