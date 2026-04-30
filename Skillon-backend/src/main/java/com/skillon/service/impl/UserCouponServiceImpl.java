package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.Coupon;
import com.skillon.entity.UserCoupon;
import com.skillon.mapper.UserCouponMapper;
import com.skillon.service.CouponService;
import com.skillon.service.UserCouponService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserCouponServiceImpl extends ServiceImpl<UserCouponMapper, UserCoupon> implements UserCouponService {

    private final CouponService couponService;


    public UserCouponServiceImpl(CouponService couponService) {
        this.couponService = couponService;
    }

    /**
     * 更新用户过期优惠券状态
     * @param userId 用户ID
     */
    private void updateExpiredUserCoupons(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        
        // 获取用户未使用的优惠券
        QueryWrapper<UserCoupon> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("status", 0); // 未使用
        queryWrapper.eq("is_deleted", 0);
        
        List<UserCoupon> userCoupons = list(queryWrapper);
        
        for (UserCoupon userCoupon : userCoupons) {
            // 获取关联的优惠券信息
            Coupon coupon = couponService.getById(userCoupon.getCouponId());
            if (coupon != null && coupon.getEndTime() != null && now.isAfter(coupon.getEndTime())) {
                // 更新为已过期状态
                userCoupon.setStatus(2);
                userCoupon.setUpdateTime(now);
                updateById(userCoupon);
            }
        }
    }

    /**
     * 用户领取优惠券
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @return 是否领取成功
     */
    @Override
    @Transactional
    public boolean claimCoupon(Long userId, Long couponId) {
        // 先更新用户过期优惠券的状态
        updateExpiredUserCoupons(userId);
        
        // 检查优惠券是否存在
        Coupon coupon = couponService.getById(couponId);
        if (coupon == null) {
            return false;
        }

        // 检查优惠券状态（必须是进行中）
        if (coupon.getStatus() == null || coupon.getStatus() != 2) {
            return false;
        }

        // 检查优惠券是否在有效期内
        LocalDateTime now = LocalDateTime.now();
        if (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime())) {
            return false;
        }
        if (coupon.getEndTime() != null && now.isAfter(coupon.getEndTime())) {
            return false;
        }

        // 检查优惠券是否还有库存
        if (coupon.getQuantity() != null && coupon.getUsedQuantity() != null) {
            if (coupon.getUsedQuantity() >= coupon.getQuantity()) {
                return false;
            }
        }

        // 检查用户是否已经领取过该优惠券
        if (hasClaimed(userId, couponId)) {
            return false;
        }

        // 创建用户优惠券记录
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setClaimTime(LocalDateTime.now());
        userCoupon.setStatus(0); // 未使用

        // 更新优惠券已发放数量
        Coupon updateCoupon = new Coupon();
        updateCoupon.setId(couponId);
        updateCoupon.setUsedQuantity(coupon.getUsedQuantity() + 1);
        couponService.updateById(updateCoupon);

        return save(userCoupon);
    }
    
    /**
     * 获取用户优惠券列表
     * @param userId 用户ID
     * @return 用户优惠券列表
     */
    @Override
    public List<UserCoupon> getUserCoupons(Long userId) {
        // 先更新用户过期优惠券的状态
        updateExpiredUserCoupons(userId);
        
        QueryWrapper<UserCoupon> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("is_deleted", 0);
        queryWrapper.orderByDesc("claim_time");
        return list(queryWrapper);
    }
    
    /**
     * 用户使用优惠券
     * @param userCouponId 用户优惠券ID
     * @param orderId 订单ID
     * @return 是否使用成功
     */
    @Override
    @Transactional
    public boolean useCoupon(Long userCouponId, Long orderId) {
        UserCoupon userCoupon = getById(userCouponId);
        if (userCoupon == null || userCoupon.getStatus() != 0) {
            return false;
        }

        // 检查优惠券是否已过期
        Coupon coupon = couponService.getById(userCoupon.getCouponId());
        LocalDateTime now = LocalDateTime.now();
        if (coupon != null && coupon.getEndTime() != null && now.isAfter(coupon.getEndTime())) {
            // 更新为已过期状态
            userCoupon.setStatus(2);
            userCoupon.setUpdateTime(now);
            updateById(userCoupon);
            return false;
        }

        userCoupon.setStatus(1); // 已使用
        userCoupon.setUsedTime(LocalDateTime.now());
        userCoupon.setOrderId(orderId);

        return updateById(userCoupon);
    }
    
    /**
     * 检查用户是否已经领取过该优惠券
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @return 是否已经领取
     */
    @Override
    public boolean hasClaimed(Long userId, Long couponId) {
        QueryWrapper<UserCoupon> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("coupon_id", couponId);
        queryWrapper.eq("is_deleted", 0);
        return count(queryWrapper) > 0;
    }
}
