package com.skillon.controller;

import com.skillon.entity.Response;
import com.skillon.entity.UserCoupon;
import com.skillon.service.UserCouponService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user-coupons")
public class UserCouponController {

    private final UserCouponService userCouponService;

    public UserCouponController(UserCouponService userCouponService) {
        this.userCouponService = userCouponService;
    }

    /**
     * 领取优惠券
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @return 领取结果
     */
    @PostMapping("/claim/{couponId}")
    public Response<Map<String, Object>> claimCoupon(@RequestParam Long userId, @PathVariable Long couponId) {
        boolean success = userCouponService.claimCoupon(userId, couponId);

        Map<String, Object> result = new HashMap<>();
        result.put("success", success);

        if (success) {
            return Response.success(result);
        } else {
            result.put("message", "领取失败，可能的原因：优惠券不存在、已过期、库存不足或已领取过");
            Response<Map<String, Object>> errorResponse = new Response<>();
            errorResponse.setCode(400);
            errorResponse.setMessage("领取失败");
            errorResponse.setData(result);
            return errorResponse;
        }
    }

    /**
     * 获取用户已领取的优惠券列表
     * @param userId 用户ID
     * @return 用户优惠券列表
     */
    @GetMapping("/user/{userId}")
    public Response<List<UserCoupon>> getUserCoupons(@PathVariable Long userId) {
        List<UserCoupon> userCoupons = userCouponService.getUserCoupons(userId);
        return Response.success(userCoupons);
    }

    /**
     * 使用优惠券
     * @param userCouponId 用户优惠券ID
     * @param orderId 订单ID
     * @return 使用结果
     */
    @PostMapping("/use/{userCouponId}")
    public Response<Map<String, Object>> useCoupon(@PathVariable Long userCouponId, @RequestParam Long orderId) {
        boolean success = userCouponService.useCoupon(userCouponId, orderId);

        Map<String, Object> result = new HashMap<>();
        result.put("success", success);

        if (success) {
            return Response.success(result);
        } else {
            result.put("message", "使用失败，优惠券可能不存在或已使用");
            Response<Map<String, Object>> errorResponse = new Response<>();
            errorResponse.setCode(400);
            errorResponse.setMessage("使用失败");
            errorResponse.setData(result);
            return errorResponse;
        }
    }

    /**
     * 检查用户是否已领取某优惠券
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @return 检查结果
     */
    @GetMapping("/check")
    public Response<Map<String, Object>> checkClaim(@RequestParam Long userId, @RequestParam Long couponId) {
        boolean hasClaimed = userCouponService.hasClaimed(userId, couponId);

        Map<String, Object> result = new HashMap<>();
        result.put("hasClaimed", hasClaimed);

        return Response.success(result);
    }
}
