package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.UserCoupon;

import java.util.List;

public interface UserCouponService extends IService<UserCoupon> {
    
    /**
     * 领取优惠券
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @return 领取是否成功
     */
    boolean claimCoupon(Long userId, Long couponId);
    
    /**
     * 获取用户已领取的优惠券列表
     * @param userId 用户ID
     * @return 用户优惠券列表
     */
    List<UserCoupon> getUserCoupons(Long userId);
    
    /**
     * 使用优惠券
     * @param userCouponId 用户优惠券ID
     * @param orderId 订单ID
     * @return 使用是否成功
     */
    boolean useCoupon(Long userCouponId, Long orderId);

    boolean releaseCoupon(Long userCouponId, Long orderId);
    
    /**
     * 检查用户是否已领取过该优惠券
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @return 是否已领取
     */
    boolean hasClaimed(Long userId, Long couponId);
}
