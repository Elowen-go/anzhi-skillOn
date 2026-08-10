package com.skillon.controller;

import com.skillon.entity.PaymentMethod;
import com.skillon.entity.Response;
import com.skillon.entity.User;
import com.skillon.service.MerchantService;
import com.skillon.service.PaymentMethodService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/payment-methods")
public class PaymentMethodController {

    private final PaymentMethodService paymentMethodService;
    private final MerchantService merchantService;

    public PaymentMethodController(PaymentMethodService paymentMethodService, MerchantService merchantService) {
        this.paymentMethodService = paymentMethodService;
        this.merchantService = merchantService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<List<PaymentMethod>> getPaymentMethods(
            @RequestParam(required = false) Long merchantId,
            @AuthenticationPrincipal User user) {
        Long targetMerchantId = resolveMerchantId(merchantId, user);
        if (targetMerchantId == null) return Response.error(400, "merchantId is required");
        return Response.success(paymentMethodService.getByMerchantId(targetMerchantId));
    }

    @GetMapping("/merchant/{merchantId}")
    public Response<List<PaymentMethod>> getPaymentMethodsByMerchantId(@PathVariable Long merchantId) {
        List<PaymentMethod> methods = paymentMethodService.getByMerchantId(merchantId).stream()
                .filter(method -> Integer.valueOf(1).equals(method.getStatus()))
                .toList();
        return Response.success(methods);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<PaymentMethod> addPaymentMethod(@RequestBody PaymentMethod paymentMethod,
                                                    @AuthenticationPrincipal User user) {
        Long merchantId = resolveMerchantId(paymentMethod.getMerchantId(), user);
        if (merchantId == null) return Response.error(403, "not allowed to manage payment methods");
        paymentMethod.setId(null);
        paymentMethod.setMerchantId(merchantId);
        if (paymentMethod.getStatus() == null) paymentMethod.setStatus(1);
        paymentMethodService.save(paymentMethod);
        return Response.success(paymentMethod);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<PaymentMethod> updatePaymentMethod(@PathVariable Long id,
                                                       @RequestBody PaymentMethod paymentMethod,
                                                       @AuthenticationPrincipal User user) {
        PaymentMethod existing = paymentMethodService.getById(id);
        if (existing == null || !canManage(existing.getMerchantId(), user)) {
            return Response.error(403, "not allowed to update this payment method");
        }
        paymentMethod.setId(id);
        paymentMethod.setMerchantId(existing.getMerchantId());
        paymentMethodService.updateById(paymentMethod);
        return Response.success(paymentMethodService.getById(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<Boolean> deletePaymentMethod(@PathVariable Long id,
                                                 @AuthenticationPrincipal User user) {
        PaymentMethod existing = paymentMethodService.getById(id);
        if (existing == null || !canManage(existing.getMerchantId(), user)) {
            return Response.error(403, "not allowed to delete this payment method");
        }
        return Response.success(paymentMethodService.removeById(id));
    }

    private Long resolveMerchantId(Long requestedMerchantId, User user) {
        if (user == null) return null;
        if (isAdmin(user)) return requestedMerchantId;
        return getMerchantIdFromUser(user);
    }

    private boolean canManage(Long merchantId, User user) {
        if (merchantId == null || user == null) return false;
        return isAdmin(user) || merchantId.equals(getMerchantIdFromUser(user));
    }

    private boolean isAdmin(User user) {
        return Integer.valueOf(1).equals(user.getRole());
    }

    private Long getMerchantIdFromUser(User user) {
        if (user == null) return null;
        var merchant = merchantService.getByUserId(user.getId());
        return merchant == null ? null : merchant.getId();
    }
}
