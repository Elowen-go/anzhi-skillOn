package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.skillon.entity.Coupon;
import com.skillon.entity.Merchant;
import com.skillon.entity.Promotion;
import com.skillon.entity.dto.ActivityDTO;
import com.skillon.service.ActivityService;
import com.skillon.service.CouponService;
import com.skillon.service.MerchantService;
import com.skillon.service.PromotionService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ActivityServiceImpl implements ActivityService {

    @Resource
    private PromotionService promotionService;

    @Resource
    private CouponService couponService;

    @Resource
    private MerchantService merchantService;

    @Override
    public List<ActivityDTO> getAllActivities() {
        List<ActivityDTO> result = new ArrayList<>();

        // 先更新过期的促销活动状态
        if (promotionService instanceof com.skillon.service.impl.PromotionServiceImpl) {
            ((com.skillon.service.impl.PromotionServiceImpl) promotionService).updateExpiredPromotions();
        }

        // 获取进行中的促销活动
        QueryWrapper<Promotion> promotionQuery = new QueryWrapper<>();
        promotionQuery.eq("status", 2);
        List<Promotion> promotions = promotionService.list(promotionQuery);

        // 转换为DTO
        for (Promotion promotion : promotions) {
            ActivityDTO dto = new ActivityDTO();
            BeanUtils.copyProperties(promotion, dto);
            dto.setType("promotion");
            dto.setHotScore(calculateHotScore(promotion));
            setMerchantInfo(dto, promotion.getMerchantId());
            result.add(dto);
        }

        // 先更新过期的优惠券状态
        if (couponService instanceof com.skillon.service.impl.CouponServiceImpl) {
            ((com.skillon.service.impl.CouponServiceImpl) couponService).updateExpiredCoupons();
        }

        // 获取进行中的优惠券
        QueryWrapper<Coupon> couponQuery = new QueryWrapper<>();
        couponQuery.eq("status", 2);
        List<Coupon> coupons = couponService.list(couponQuery);

        // 转换为DTO
        for (Coupon coupon : coupons) {
            ActivityDTO dto = new ActivityDTO();
            BeanUtils.copyProperties(coupon, dto);
            dto.setType("coupon");
            // The activity API uses coverImage for both promotion and coupon cards.
            dto.setCoverImage(coupon.getImageUrl());
            dto.setHotScore(calculateHotScore(coupon));
            setMerchantInfo(dto, coupon.getMerchantId());
            result.add(dto);
        }

        // 按热度排序
        result.sort(Comparator.comparing(ActivityDTO::getHotScore).reversed());

        return result;
    }

    @Override
    public List<ActivityDTO> getHotActivities() {
        List<ActivityDTO> allActivities = getAllActivities();

        // 取前6个作为热门活动
        return allActivities.stream()
                .limit(6)
                .collect(Collectors.toList());
    }

    @Override
    public void incrementViewCount(Long id, String type) {
        if ("promotion".equals(type)) {
            Promotion promotion = promotionService.getById(id);
            if (promotion != null) {
                promotion.setViewCount(promotion.getViewCount() == null ? 1L : promotion.getViewCount() + 1);
                promotionService.updateById(promotion);
            }
        } else if ("coupon".equals(type)) {
            Coupon coupon = couponService.getById(id);
            if (coupon != null) {
                coupon.setViewCount(coupon.getViewCount() == null ? 1L : coupon.getViewCount() + 1);
                couponService.updateById(coupon);
            }
        }
    }

    private Double calculateHotScore(Promotion promotion) {
        long viewCount = promotion.getViewCount() == null ? 0L : promotion.getViewCount();
        long days = ChronoUnit.DAYS.between(promotion.getCreateTime(), LocalDateTime.now());

        double discountScore = 0;
        if (promotion.getDiscount() != null) {
            discountScore = (1 - promotion.getDiscount().doubleValue()) * 100;
        }

        return viewCount * 0.4 + 
               0 * 0.35 + // 促销暂时没有参与人数
               Math.max(0, (10 - days)) * 0.15 + 
               discountScore * 0.1;
    }

    private Double calculateHotScore(Coupon coupon) {
        long viewCount = coupon.getViewCount() == null ? 0L : coupon.getViewCount();
        long usedCount = coupon.getUsedQuantity() == null ? 0L : coupon.getUsedQuantity();
        long days = ChronoUnit.DAYS.between(coupon.getCreateTime(), LocalDateTime.now());

        double discountScore = 0;
        if (coupon.getType() == 2 && coupon.getValue() != null) {
            discountScore = (1 - coupon.getValue().doubleValue()) * 100;
        } else if (coupon.getValue() != null) {
            discountScore = coupon.getValue().doubleValue();
        }

        return viewCount * 0.4 + 
               usedCount * 0.35 + 
               Math.max(0, (10 - days)) * 0.15 + 
               discountScore * 0.1;
    }

    private void setMerchantInfo(ActivityDTO dto, Long merchantId) {
        Merchant merchant = merchantService.getById(merchantId);
        if (merchant != null) {
            dto.setMerchantId(merchant.getId());
            dto.setMerchantName(merchant.getMerchantName());
            dto.setMerchantAvatar(merchant.getLogo());
        }
    }
}
