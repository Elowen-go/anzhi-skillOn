package com.skillon.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.skillon.entity.Promotion;
import com.skillon.entity.Response;
import com.skillon.mapper.PromotionServiceMapper;
import com.skillon.service.PromotionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 促销活动控制器
 */
@RestController
@RequestMapping("/promotions")
public class PromotionController {

    private final PromotionService promotionService;
    private final com.skillon.mapper.PromotionServiceMapper promotionServiceMapper;

    public PromotionController(PromotionService promotionService, com.skillon.mapper.PromotionServiceMapper promotionServiceMapper) {
        this.promotionService = promotionService;
        this.promotionServiceMapper = promotionServiceMapper;
    }

    /**
     * 获取商家的促销活动列表
     * @param merchantId 商家ID
     * @return 促销活动列表
     */
    @GetMapping("/merchant/{merchantId}")
    public Response<List<Promotion>> getPromotionsByMerchantId(@PathVariable Long merchantId) {
        List<Promotion> promotions = promotionService.getPromotionsByMerchantId(merchantId);
        return Response.success(promotions);
    }

    /**
     * 创建促销活动
     * @param request 包含促销活动信息和关联服务ID的请求体
     * @return 创建的促销活动
     */
    @PostMapping
    public Response<Promotion> createPromotion(@RequestBody PromotionRequest request) {
        Promotion createdPromotion = promotionService.createPromotion(request.getPromotion(), request.getServiceIds());
        return Response.success(createdPromotion);
    }

    // 内部类，用于接收创建促销活动的请求参数
    public static class PromotionRequest {
        private Promotion promotion;
        private List<Long> serviceIds;

        public Promotion getPromotion() {
            return promotion;
        }

        public void setPromotion(Promotion promotion) {
            this.promotion = promotion;
        }

        public List<Long> getServiceIds() {
            return serviceIds;
        }

        public void setServiceIds(List<Long> serviceIds) {
            this.serviceIds = serviceIds;
        }
    }

    /**
     * 更新促销活动状态
     * @param promotionId 促销活动ID
     * @param status 促销活动状态
     * @return 是否更新成功
     */
    @PutMapping("/status/{promotionId}")
    public Response<Boolean> updatePromotionStatus(@PathVariable Long promotionId, @RequestParam Integer status) {
        boolean result = promotionService.updatePromotionStatus(promotionId, status);
        return Response.success(result);
    }

    /**
     * 获取促销活动关联的服务列表
     * @param promotionId 促销活动ID
     * @return 服务ID列表
     */
    @GetMapping("/services/{promotionId}")
    public Response<List<Long>> getServiceIdsByPromotionId(@PathVariable Long promotionId) {
        List<Long> serviceIds = promotionService.getServiceIdsByPromotionId(promotionId);
        return Response.success(serviceIds);
    }

    /**
     * 更新促销活动
     * @param promotionId 促销活动ID
     * @param request 包含促销活动信息和关联服务ID的请求体
     * @return 是否更新成功
     */
    @PutMapping("/{promotionId}")
    public Response<Boolean> updatePromotion(@PathVariable Long promotionId, @RequestBody PromotionRequest request) {
        Promotion promotion = request.getPromotion();
        promotion.setId(promotionId);
        promotion.setUpdateTime(java.time.LocalDateTime.now());
        boolean result = promotionService.updateById(promotion);
        
        // 更新关联服务
        if (result && request.getServiceIds() != null) {
            // 删除旧的关联
            com.skillon.entity.PromotionService promotionServiceEntity = new com.skillon.entity.PromotionService();
            promotionServiceEntity.setPromotionId(promotionId);
            promotionServiceMapper.delete(new QueryWrapper<>(promotionServiceEntity));
            
            // 添加新的关联
            for (Long serviceId : request.getServiceIds()) {
                com.skillon.entity.PromotionService newPromotionService = new com.skillon.entity.PromotionService();
                newPromotionService.setPromotionId(promotionId);
                newPromotionService.setServiceId(serviceId);
                promotionServiceMapper.insert(newPromotionService);
            }
        }
        
        return Response.success(result);
    }

    /**
     * 删除促销活动
     * @param promotionId 促销活动ID
     * @return 是否删除成功
     */
    @DeleteMapping("/{promotionId}")
    public Response<Boolean> deletePromotion(@PathVariable Long promotionId) {
        boolean result = promotionService.removeById(promotionId);
        return Response.success(result);
    }
}