package com.skillon.controller;

import com.skillon.entity.Coupon;
import com.skillon.entity.Response;
import com.skillon.service.CouponService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 优惠券控制器
 */
@RestController
@RequestMapping("/coupons")
public class CouponController {

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    /**
     * 获取商家的优惠券列表
     * @param merchantId 商家ID
     * @return 优惠券列表
     */
    @GetMapping("/merchant/{merchantId}")
    public Response<List<Coupon>> getCouponsByMerchantId(@PathVariable Long merchantId) {
        List<Coupon> coupons = couponService.getCouponsByMerchantId(merchantId);
        return Response.success(coupons);
    }

    /**
     * 创建优惠券
     * @param coupon 优惠券实体
     * @return 创建的优惠券
     */
    @PostMapping
    public Response<Coupon> createCoupon(@RequestBody Coupon coupon) {
        Coupon createdCoupon = couponService.createCoupon(coupon);
        return Response.success(createdCoupon);
    }

    /**
     * 更新优惠券状态
     * @param couponId 优惠券ID
     * @param status 优惠券状态
     * @return 是否更新成功
     */
    @PutMapping("/status/{couponId}")
    public Response<Boolean> updateCouponStatus(@PathVariable Long couponId, @RequestParam Integer status) {
        boolean result = couponService.updateCouponStatus(couponId, status);
        return Response.success(result);
    }

    /**
     * 根据优惠券码查询优惠券
     * @param code 优惠券码
     * @return 优惠券
     */
    @GetMapping("/code/{code}")
    public Response<Coupon> getCouponByCode(@PathVariable String code) {
        Coupon coupon = couponService.getCouponByCode(code);
        return Response.success(coupon);
    }

    /**
     * 更新优惠券
     * @param couponId 优惠券ID
     * @param coupon 优惠券实体
     * @return 是否更新成功
     */
    @PutMapping("/{couponId}")
    public Response<Boolean> updateCoupon(@PathVariable Long couponId, @RequestBody Coupon coupon) {
        coupon.setId(couponId);
        coupon.setUpdateTime(java.time.LocalDateTime.now());
        boolean result = couponService.updateById(coupon);
        return Response.success(result);
    }

    /**
     * 获取优惠券详情
     * @param couponId 优惠券ID
     * @return 优惠券详情
     */
    @GetMapping("/{couponId}")
    public Response<Coupon> getCouponById(@PathVariable Long couponId) {
        Coupon coupon = couponService.getById(couponId);
        return Response.success(coupon);
    }

    /**
     * 删除优惠券
     * @param couponId 优惠券ID
     * @return 是否删除成功
     */
    @DeleteMapping("/{couponId}")
    public Response<Boolean> deleteCoupon(@PathVariable Long couponId) {
        boolean result = couponService.removeById(couponId);
        return Response.success(result);
    }
}