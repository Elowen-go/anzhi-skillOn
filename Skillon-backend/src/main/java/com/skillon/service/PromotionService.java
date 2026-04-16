package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.Promotion;

import java.util.List;

public interface PromotionService extends IService<Promotion> {
    // 获取商家的促销活动列表
    List<Promotion> getPromotionsByMerchantId(Long merchantId);
    
    // 创建促销活动
    Promotion createPromotion(Promotion promotion, List<Long> serviceIds);
    
    // 更新促销活动状态
    boolean updatePromotionStatus(Long promotionId, Integer status);
    
    // 获取促销活动关联的服务列表
    List<Long> getServiceIdsByPromotionId(Long promotionId);
}