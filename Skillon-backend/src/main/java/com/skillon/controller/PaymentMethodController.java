package com.skillon.controller;

import com.skillon.entity.PaymentMethod;
import com.skillon.entity.Response;
import com.skillon.service.PaymentMethodService;
import com.skillon.service.UserService;
import com.skillon.utils.JwtUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 支付方式控制器
 */
@RestController
@RequestMapping("/payment-methods")
public class PaymentMethodController {

    private final PaymentMethodService paymentMethodService;
    private final UserService userService;

    public PaymentMethodController(PaymentMethodService paymentMethodService, UserService userService) {
        this.paymentMethodService = paymentMethodService;
        this.userService = userService;
    }

    /**
     * 获取商家的支付方式列表
     */
    @GetMapping
    public Response<List<PaymentMethod>> getPaymentMethods(HttpServletRequest request) {
        Long merchantId = getMerchantIdFromRequest(request);
        List<PaymentMethod> paymentMethods = paymentMethodService.getByMerchantId(merchantId);
        return Response.success(paymentMethods);
    }

    /**
     * 根据商家ID获取支付方式列表
     */
    @GetMapping("/merchant/{merchantId}")
    public Response<List<PaymentMethod>> getPaymentMethodsByMerchantId(@PathVariable Long merchantId) {
        List<PaymentMethod> paymentMethods = paymentMethodService.getByMerchantId(merchantId);
        return Response.success(paymentMethods);
    }

    /**
     * 添加支付方式
     */
    @PostMapping
    public Response<PaymentMethod> addPaymentMethod(@RequestBody PaymentMethod paymentMethod, HttpServletRequest request) {
        Long merchantId = getMerchantIdFromRequest(request);
        paymentMethod.setMerchantId(merchantId);
        paymentMethodService.save(paymentMethod);
        return Response.success(paymentMethod);
    }

    /**
     * 更新支付方式
     */
    @PutMapping("/{id}")
    public Response<PaymentMethod> updatePaymentMethod(@PathVariable Long id, @RequestBody PaymentMethod paymentMethod, HttpServletRequest request) {
        Long merchantId = getMerchantIdFromRequest(request);
        PaymentMethod existing = paymentMethodService.getByIdAndMerchantId(id, merchantId);
        if (existing == null) {
            return Response.error("支付方式不存在");
        }
        paymentMethod.setId(id);
        paymentMethod.setMerchantId(merchantId);
        paymentMethodService.updateById(paymentMethod);
        return Response.success(paymentMethod);
    }

    /**
     * 删除支付方式
     */
    @DeleteMapping("/{id}")
    public Response<Boolean> deletePaymentMethod(@PathVariable Long id, HttpServletRequest request) {
        Long merchantId = getMerchantIdFromRequest(request);
        PaymentMethod existing = paymentMethodService.getByIdAndMerchantId(id, merchantId);
        if (existing == null) {
            return Response.error("支付方式不存在");
        }
        paymentMethodService.removeById(id);
        return Response.success(true);
    }

    /**
     * 从请求中获取商家ID
     */
    private Long getMerchantIdFromRequest(HttpServletRequest request) {
        // 这里需要从用户信息中获取关联的商家ID
        // 暂时返回固定值1，实际应该从用户信息中获取
        return 1L;
    }
}
