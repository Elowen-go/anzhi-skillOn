package com.skillon.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.skillon.entity.Promotion;
import com.skillon.entity.Response;
import com.skillon.entity.User;
import com.skillon.service.MerchantService;
import com.skillon.service.PromotionService;
import com.skillon.service.ServiceService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/promotions")
public class PromotionController {

    private final PromotionService promotionService;
    private final com.skillon.mapper.PromotionServiceMapper promotionServiceMapper;
    private final MerchantService merchantService;
    private final ServiceService serviceService;

    public PromotionController(PromotionService promotionService,
                               com.skillon.mapper.PromotionServiceMapper promotionServiceMapper,
                               MerchantService merchantService,
                               ServiceService serviceService) {
        this.promotionService = promotionService;
        this.promotionServiceMapper = promotionServiceMapper;
        this.merchantService = merchantService;
        this.serviceService = serviceService;
    }

    @GetMapping("/merchant/{merchantId}")
    public Response<List<Promotion>> getPromotionsByMerchantId(@PathVariable Long merchantId) {
        return Response.success(promotionService.getPromotionsByMerchantId(merchantId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<Promotion> createPromotion(@RequestBody PromotionRequest request,
                                                @AuthenticationPrincipal User user) {
        if (request == null || request.getPromotion() == null) {
            return Response.error(400, "promotion is required");
        }
        Promotion promotion = request.getPromotion();
        if (!canManage(promotion.getMerchantId(), user)) {
            return Response.error(403, "not allowed to manage this promotion");
        }
        String validationError = validatePromotion(promotion, request.getServiceIds());
        if (validationError != null) return Response.error(400, validationError);
        return Response.success(promotionService.createPromotion(promotion, request.getServiceIds()));
    }

    @GetMapping("/services/{promotionId}")
    public Response<List<Long>> getServiceIdsByPromotionId(@PathVariable Long promotionId) {
        return Response.success(promotionService.getServiceIdsByPromotionId(promotionId));
    }

    @PutMapping("/status/{promotionId}")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<Boolean> updatePromotionStatus(@PathVariable Long promotionId,
                                                    @RequestParam Integer status,
                                                    @AuthenticationPrincipal User user) {
        Promotion promotion = promotionService.getById(promotionId);
        if (promotion == null || !canManage(promotion.getMerchantId(), user)) {
            return Response.error(403, "not allowed to manage this promotion");
        }
        if (!isValidStatus(status)) return Response.error(400, "invalid promotion status");
        return Response.success(promotionService.updatePromotionStatus(promotionId, status));
    }

    @PutMapping("/{promotionId}")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    @Transactional
    public Response<Boolean> updatePromotion(@PathVariable Long promotionId,
                                              @RequestBody PromotionRequest request,
                                              @AuthenticationPrincipal User user) {
        Promotion existing = promotionService.getById(promotionId);
        if (existing == null || !canManage(existing.getMerchantId(), user)
                || request == null || request.getPromotion() == null) {
            return Response.error(403, "not allowed to update this promotion");
        }
        Promotion promotion = request.getPromotion();
        promotion.setId(promotionId);
        promotion.setMerchantId(existing.getMerchantId());
        String validationError = validatePromotion(promotion, request.getServiceIds());
        if (validationError != null) return Response.error(400, validationError);
        promotion.setStatus(calculateStatus(promotion.getStartTime(), promotion.getEndTime(), LocalDateTime.now()));
        promotion.setUpdateTime(LocalDateTime.now());
        boolean result = promotionService.updateById(promotion);
        if (result && request.getServiceIds() != null) {
            com.skillon.entity.PromotionService condition = new com.skillon.entity.PromotionService();
            condition.setPromotionId(promotionId);
            promotionServiceMapper.delete(new QueryWrapper<>(condition));
            for (Long serviceId : request.getServiceIds().stream().distinct().toList()) {
                com.skillon.entity.PromotionService relation = new com.skillon.entity.PromotionService();
                relation.setPromotionId(promotionId);
                relation.setServiceId(serviceId);
                promotionServiceMapper.insert(relation);
            }
        }
        return Response.success(result);
    }

    @DeleteMapping("/{promotionId}")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<Boolean> deletePromotion(@PathVariable Long promotionId,
                                             @AuthenticationPrincipal User user) {
        Promotion promotion = promotionService.getById(promotionId);
        if (promotion == null || !canManage(promotion.getMerchantId(), user)) {
            return Response.error(403, "not allowed to delete this promotion");
        }
        return Response.success(promotionService.removeById(promotionId));
    }

    public static class PromotionRequest {
        private Promotion promotion;
        private List<Long> serviceIds;

        public Promotion getPromotion() { return promotion; }
        public void setPromotion(Promotion promotion) { this.promotion = promotion; }
        public List<Long> getServiceIds() { return serviceIds; }
        public void setServiceIds(List<Long> serviceIds) { this.serviceIds = serviceIds; }
    }

    private String validatePromotion(Promotion promotion, List<Long> serviceIds) {
        if (promotion.getName() == null || promotion.getName().isBlank()
                || promotion.getType() == null || promotion.getType() < 1 || promotion.getType() > 3
                || promotion.getDiscount() == null || promotion.getDiscount().signum() < 0
                || promotion.getStartTime() == null || promotion.getEndTime() == null
                || !promotion.getStartTime().isBefore(promotion.getEndTime())) {
            return "invalid promotion fields";
        }
        if (promotion.getType() == 1 && (promotion.getDiscount().signum() <= 0
                || promotion.getDiscount().compareTo(BigDecimal.ONE) > 0)) {
            return "discount must be greater than 0 and at most 1";
        }
        if (promotion.getMinSpend() != null && promotion.getMinSpend().signum() < 0) {
            return "minSpend cannot be negative";
        }
        if (promotion.getMaxDiscount() != null && promotion.getMaxDiscount().signum() < 0) {
            return "maxDiscount cannot be negative";
        }
        if (serviceIds != null && !serviceIds.isEmpty()) {
            long distinctCount = serviceIds.stream().filter(java.util.Objects::nonNull).distinct().count();
            if (distinctCount != serviceIds.size()) return "serviceIds contains null or duplicate values";
            var services = serviceService.listByIds(serviceIds);
            boolean allOwned = services.size() == distinctCount
                    && services.stream().allMatch(service -> promotion.getMerchantId().equals(service.getMerchantId()));
            if (!allOwned) return "promotion services must belong to the same merchant";
        }
        return null;
    }

    private Integer calculateStatus(LocalDateTime start, LocalDateTime end, LocalDateTime now) {
        if (now.isBefore(start)) return 1;
        if (now.isAfter(end)) return 3;
        return 2;
    }

    private boolean canManage(Long merchantId, User user) {
        if (user == null || merchantId == null) return false;
        if (Integer.valueOf(1).equals(user.getRole())) return true;
        var merchant = merchantService.getByUserId(user.getId());
        return merchant != null && merchantId.equals(merchant.getId());
    }

    private boolean isValidStatus(Integer status) {
        return status != null && status >= 1 && status <= 3;
    }
}
