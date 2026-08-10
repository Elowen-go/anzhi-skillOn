package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.Coupon;
import com.skillon.mapper.CouponMapper;
import com.skillon.service.CouponService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements CouponService {
    
    /**
     * 更新过期优惠券状态
     */
    public void updateExpiredCoupons() {
        LocalDateTime now = LocalDateTime.now();
        QueryWrapper<Coupon> queryWrapper = new QueryWrapper<>();
        queryWrapper.and(wrapper -> 
            wrapper.eq("status", 1) // 未开始但已过开始时间
                  .le("start_time", now)
        ).or(wrapper -> 
            wrapper.eq("status", 2) // 进行中但已过结束时间
                  .le("end_time", now)
        );
        
        List<Coupon> couponsToUpdate = baseMapper.selectList(queryWrapper);
        for (Coupon coupon : couponsToUpdate) {
            Integer newStatus = calculateStatus(coupon.getStartTime(), coupon.getEndTime(), now);
            if (!newStatus.equals(coupon.getStatus())) {
                coupon.setStatus(newStatus);
                coupon.setUpdateTime(now);
                updateById(coupon);
            }
        }
    }

    /**
     * 计算优惠券状态
     * @param startTime 优惠券开始时间
     * @param endTime 优惠券结束时间
     * @param now 当前时间
     * @return 优惠券状态：1-未开始，2-进行中，3-已结束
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
     * 根据商户ID获取所有优惠券
     * @param merchantId 商户ID
     * @return 优惠券列表
     */
    @Override
    public List<Coupon> getCouponsByMerchantId(Long merchantId) {
        updateExpiredCoupons();
        QueryWrapper<Coupon> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("merchant_id", merchantId);
        queryWrapper.orderByDesc("create_time");
        return baseMapper.selectList(queryWrapper);
    }

    /**
     * 创建优惠券
     * @param coupon 优惠券信息
     * @return 创建的优惠券
     */
    @Override
    public Coupon createCoupon(Coupon coupon) {
        if (coupon == null || coupon.getMerchantId() == null || coupon.getType() == null
                || (coupon.getType() != 1 && coupon.getType() != 2)
                || coupon.getValue() == null || coupon.getValue().signum() < 0
                || coupon.getQuantity() == null || coupon.getQuantity() <= 0
                || coupon.getStartTime() == null || coupon.getEndTime() == null
                || !coupon.getStartTime().isBefore(coupon.getEndTime())) {
            throw new IllegalArgumentException("invalid coupon fields");
        }
        if (coupon.getType() == 2 && (coupon.getValue().signum() <= 0
                || coupon.getValue().compareTo(java.math.BigDecimal.ONE) > 0)) {
            throw new IllegalArgumentException("discount must be greater than 0 and at most 1");
        }
        coupon.setUsedQuantity(0);
        coupon.setCreateTime(LocalDateTime.now());
        coupon.setUpdateTime(LocalDateTime.now());
        
        // 设置初始状态
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.getStartTime())) {
            coupon.setStatus(1); // 未开始
        } else if (now.isAfter(coupon.getEndTime())) {
            coupon.setStatus(3); // 已结束
        } else {
            coupon.setStatus(2); // 进行中
        }
        
        baseMapper.insert(coupon);
        return coupon;
    }

    /**
     * 更新优惠券状态
     * @param couponId 优惠券ID
     * @param status 新状态
     * @return 是否更新成功
     */
    @Override
    public boolean updateCouponStatus(Long couponId, Integer status) {
        Coupon coupon = new Coupon();
        coupon.setId(couponId);
        coupon.setStatus(status);
        coupon.setUpdateTime(LocalDateTime.now());
        return updateById(coupon);
    }

    /**
     * 根据优惠券代码获取优惠券
     * @param code 优惠券代码
     * @return 优惠券实体或null
     */
    @Override
    public Coupon getCouponByCode(String code) {
        QueryWrapper<Coupon> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("code", code);
        queryWrapper.eq("status", 2); // 只查询进行中的优惠券
        return baseMapper.selectOne(queryWrapper);
    }
}
