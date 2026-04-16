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

    @Override
    public List<Coupon> getCouponsByMerchantId(Long merchantId) {
        QueryWrapper<Coupon> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("merchant_id", merchantId);
        queryWrapper.orderByDesc("create_time");
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public Coupon createCoupon(Coupon coupon) {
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

    @Override
    public boolean updateCouponStatus(Long couponId, Integer status) {
        Coupon coupon = new Coupon();
        coupon.setId(couponId);
        coupon.setStatus(status);
        coupon.setUpdateTime(LocalDateTime.now());
        return updateById(coupon);
    }

    @Override
    public Coupon getCouponByCode(String code) {
        QueryWrapper<Coupon> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("code", code);
        queryWrapper.eq("status", 2); // 只查询进行中的优惠券
        return baseMapper.selectOne(queryWrapper);
    }
}