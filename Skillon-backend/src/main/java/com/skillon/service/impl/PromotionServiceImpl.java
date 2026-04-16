package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.Promotion;
import com.skillon.mapper.PromotionMapper;
import com.skillon.mapper.PromotionServiceMapper;
import com.skillon.service.PromotionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PromotionServiceImpl extends ServiceImpl<PromotionMapper, Promotion> implements PromotionService {

    private final PromotionServiceMapper promotionServiceMapper;

    public PromotionServiceImpl(PromotionServiceMapper promotionServiceMapper) {
        this.promotionServiceMapper = promotionServiceMapper;
    }

    @Override
    public List<Promotion> getPromotionsByMerchantId(Long merchantId) {
        QueryWrapper<Promotion> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("merchant_id", merchantId);
        queryWrapper.orderByDesc("create_time");
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public Promotion createPromotion(Promotion promotion, List<Long> serviceIds) {
        promotion.setCreateTime(LocalDateTime.now());
        promotion.setUpdateTime(LocalDateTime.now());
        
        // 设置初始状态
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(promotion.getStartTime())) {
            promotion.setStatus(1); // 未开始
        } else if (now.isAfter(promotion.getEndTime())) {
            promotion.setStatus(3); // 已结束
        } else {
            promotion.setStatus(2); // 进行中
        }
        
        baseMapper.insert(promotion);
        
        // 关联服务
        if (serviceIds != null && !serviceIds.isEmpty()) {
            for (Long serviceId : serviceIds) {
                com.skillon.entity.PromotionService promotionService = new com.skillon.entity.PromotionService();
                promotionService.setPromotionId(promotion.getId());
                promotionService.setServiceId(serviceId);
                promotionServiceMapper.insert(promotionService);
            }
        }
        
        return promotion;
    }

    @Override
    public boolean updatePromotionStatus(Long promotionId, Integer status) {
        Promotion promotion = new Promotion();
        promotion.setId(promotionId);
        promotion.setStatus(status);
        promotion.setUpdateTime(LocalDateTime.now());
        return updateById(promotion);
    }

    @Override
    public List<Long> getServiceIdsByPromotionId(Long promotionId) {
        QueryWrapper<com.skillon.entity.PromotionService> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("promotion_id", promotionId);
        List<com.skillon.entity.PromotionService> promotionServices = promotionServiceMapper.selectList(queryWrapper);
        return promotionServices.stream()
                .map(com.skillon.entity.PromotionService::getServiceId)
                .collect(Collectors.toList());
    }
}