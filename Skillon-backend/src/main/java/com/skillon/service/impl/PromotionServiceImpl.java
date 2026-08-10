package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.Promotion;
import com.skillon.mapper.PromotionMapper;
import com.skillon.mapper.PromotionServiceMapper;
import com.skillon.service.PromotionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PromotionServiceImpl extends ServiceImpl<PromotionMapper, Promotion> implements PromotionService {

    private final PromotionServiceMapper promotionServiceMapper;

    public PromotionServiceImpl(PromotionServiceMapper promotionServiceMapper) {
        this.promotionServiceMapper = promotionServiceMapper;
    }
    
    /**
     * 更新过期的促销状态
     */
    public void updateExpiredPromotions() {
        LocalDateTime now = LocalDateTime.now();
        QueryWrapper<Promotion> queryWrapper = new QueryWrapper<>();
        queryWrapper.and(wrapper -> 
            wrapper.eq("status", 1) // 未开始但已过开始时间
                  .le("start_time", now)
        ).or(wrapper -> 
            wrapper.eq("status", 2) // 进行中但已过结束时间
                  .le("end_time", now)
        );
        
        List<Promotion> promotionsToUpdate = baseMapper.selectList(queryWrapper);
        for (Promotion promotion : promotionsToUpdate) {
            Integer newStatus = calculateStatus(promotion.getStartTime(), promotion.getEndTime(), now);
            if (!newStatus.equals(promotion.getStatus())) {
                promotion.setStatus(newStatus);
                promotion.setUpdateTime(now);
                updateById(promotion);
            }
        }
    }
    
    /**
     * 计算促销状态
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param now 当前时间
     * @return 促销状态（1-未开始，2-进行中，3-已结束）
     */
    public Integer calculateStatus(LocalDateTime startTime, LocalDateTime endTime, LocalDateTime now) {
        if (now.isBefore(startTime)) {
            return 1; // 未开始
        } else if (now.isAfter(endTime)) {
            return 3; // 已结束
        } else {
            return 2; // 进行中
        }
    }
    
    /**
     * 根据商户ID获取促销列表
     * @param merchantId 商户ID
     * @return 促销列表
     */
    @Override
    public List<Promotion> getPromotionsByMerchantId(Long merchantId) {
        updateExpiredPromotions();
        QueryWrapper<Promotion> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("merchant_id", merchantId);
        queryWrapper.orderByDesc("create_time");
        return baseMapper.selectList(queryWrapper);
    }
    
    /**
     * 创建促销
     * @param promotion 促销实体
     * @param serviceIds 关联的服务ID列表
     * @return 创建的促销实体
     */
    @Override
    @Transactional
    public Promotion createPromotion(Promotion promotion, List<Long> serviceIds) {
        if (promotion == null || promotion.getStartTime() == null || promotion.getEndTime() == null
                || !promotion.getStartTime().isBefore(promotion.getEndTime())) {
            throw new IllegalArgumentException("invalid promotion time range");
        }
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
            for (Long serviceId : serviceIds.stream().distinct().toList()) {
                com.skillon.entity.PromotionService promotionService = new com.skillon.entity.PromotionService();
                promotionService.setPromotionId(promotion.getId());
                promotionService.setServiceId(serviceId);
                promotionServiceMapper.insert(promotionService);
            }
        }
        
        return promotion;
    }
    
    /**
     * 更新促销状态
     * @param promotionId 促销ID
     * @param status 新促销状态（1-未开始，2-进行中，3-已结束）
     * @return 是否更新成功
     */
    @Override
    public boolean updatePromotionStatus(Long promotionId, Integer status) {
        Promotion promotion = new Promotion();
        promotion.setId(promotionId);
        promotion.setStatus(status);
        promotion.setUpdateTime(LocalDateTime.now());
        return updateById(promotion);
    }
    
    /**
     * 根据促销ID获取关联的服务ID列表
     * @param promotionId 促销ID
     * @return 关联的服务ID列表
     */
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
