package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.Coupon;

import java.util.List;

public interface CouponService extends IService<Coupon> {
    // 获取商家的优惠券列表
    List<Coupon> getCouponsByMerchantId(Long merchantId);
    
    // 创建优惠券
    Coupon createCoupon(Coupon coupon);
    
    // 更新优惠券状态
    boolean updateCouponStatus(Long couponId, Integer status);
    
    // 根据优惠券码查询优惠券
    Coupon getCouponByCode(String code);
}