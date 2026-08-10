package com.skillon.controller;

import com.skillon.entity.Coupon;
import com.skillon.entity.Response;
import com.skillon.service.CouponService;
import com.skillon.service.MerchantService;
import com.skillon.entity.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * 优惠券控制器
 */
@RestController
@RequestMapping("/coupons")
public class CouponController {

    private final CouponService couponService;
    private final MerchantService merchantService;

    public CouponController(CouponService couponService, MerchantService merchantService) {
        this.couponService = couponService;
        this.merchantService = merchantService;
    }

    /**
     * 获取商家的优惠券列表
     * @param merchantId 商家ID
     * @return 优惠券列表
     */
    @GetMapping("/merchant/{merchantId}")
    public Response<List<Coupon>> getCouponsByMerchantId(@PathVariable Long merchantId,
                                                          @AuthenticationPrincipal User user) {
        List<Coupon> coupons = couponService.getCouponsByMerchantId(merchantId);
        if (!canManage(merchantId, user)) {
            LocalDateTime now = LocalDateTime.now();
            coupons = coupons.stream()
                    .filter(coupon -> Integer.valueOf(2).equals(coupon.getStatus()))
                    .filter(coupon -> coupon.getStartTime() == null || !now.isBefore(coupon.getStartTime()))
                    .filter(coupon -> coupon.getEndTime() == null || !now.isAfter(coupon.getEndTime()))
                    .filter(coupon -> coupon.getQuantity() == null || coupon.getUsedQuantity() == null
                            || coupon.getUsedQuantity() < coupon.getQuantity())
                    .collect(Collectors.toList());
        }
        return Response.success(coupons);
    }

    /**
     * 创建优惠券
     * @param coupon 优惠券实体
     * @return 创建的优惠券
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<Coupon> createCoupon(@RequestBody Coupon coupon, @AuthenticationPrincipal User user) {
        if (!canManage(coupon.getMerchantId(), user)) return Response.error(403, "无权操作该商家优惠券");
        if (!isValidStatus(coupon.getStatus())) return Response.error(400, "优惠券状态不合法");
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
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<Boolean> updateCouponStatus(@PathVariable Long couponId, @RequestParam Integer status,
                                                @AuthenticationPrincipal User user) {
        Coupon coupon = couponService.getById(couponId);
        if (coupon == null || !canManage(coupon.getMerchantId(), user)) return Response.error(403, "无权操作该商家优惠券");
        if (!isValidStatus(status)) return Response.error(400, "优惠券状态不合法");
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
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<Boolean> updateCoupon(@PathVariable Long couponId, @RequestBody Coupon coupon,
                                          @AuthenticationPrincipal User user) {
        Coupon existing = couponService.getById(couponId);
        if (existing == null || !canManage(existing.getMerchantId(), user)) return Response.error(403, "无权操作该商家优惠券");
        if (coupon.getStatus() != null && !isValidStatus(coupon.getStatus())) return Response.error(400, "优惠券状态不合法");
        coupon.setId(couponId);
        coupon.setMerchantId(existing.getMerchantId());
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
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<Boolean> deleteCoupon(@PathVariable Long couponId, @AuthenticationPrincipal User user) {
        Coupon coupon = couponService.getById(couponId);
        if (coupon == null || !canManage(coupon.getMerchantId(), user)) return Response.error(403, "无权操作该商家优惠券");
        boolean result = couponService.removeById(couponId);
        return Response.success(result);
    }

    private boolean canManage(Long merchantId, User user) {
        if (user == null) return false;
        if (Integer.valueOf(1).equals(user.getRole())) return true;
        var merchant = merchantService.getByUserId(user.getId());
        return merchantId != null && merchant != null && merchantId.equals(merchant.getId());
    }

    private boolean isValidStatus(Integer status) {
        return status == null || status == 1 || status == 2 || status == 3;
    }
}
