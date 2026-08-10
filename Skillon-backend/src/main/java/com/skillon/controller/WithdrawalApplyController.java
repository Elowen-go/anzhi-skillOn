package com.skillon.controller;

import com.skillon.entity.Response;
import com.skillon.entity.User;
import com.skillon.entity.WithdrawalApply;
import com.skillon.service.MerchantService;
import com.skillon.service.WithdrawalApplyService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
@RequestMapping("/withdrawal-applies")
public class WithdrawalApplyController {

    private final WithdrawalApplyService withdrawalApplyService;
    private final MerchantService merchantService;

    public WithdrawalApplyController(WithdrawalApplyService withdrawalApplyService, MerchantService merchantService) {
        this.withdrawalApplyService = withdrawalApplyService;
        this.merchantService = merchantService;
    }

    @PostMapping
    @PreAuthorize("hasRole('MERCHANT')")
    public Response<String> submitWithdrawalApply(@RequestBody WithdrawalApply withdrawalApply,
                                                  @AuthenticationPrincipal User user) {
        var merchant = merchantService.getByUserId(user.getId());
        if (merchant == null) return Response.error(403, "merchant is not linked");
        withdrawalApply.setId(null);
        withdrawalApply.setMerchantId(merchant.getId());
        withdrawalApplyService.submitWithdrawalApply(withdrawalApply);
        return Response.success("withdrawal application submitted");
    }

    @GetMapping("/merchant")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<List<WithdrawalApply>> getMerchantWithdrawalApplies(
            @RequestParam Long merchantId, @AuthenticationPrincipal User user) {
        if (!isAdmin(user) && !isMerchantOwner(merchantId, user)) {
            return Response.error(403, "not allowed to access withdrawal records");
        }
        return Response.success(withdrawalApplyService.getMerchantWithdrawalApplies(merchantId));
    }

    @PutMapping("/process/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<String> processWithdrawalApply(@PathVariable Long id,
                                                    @RequestParam Integer status,
                                                    @RequestParam(required = false) String processingNotes) {
        withdrawalApplyService.processWithdrawalApply(id, status, processingNotes);
        return Response.success("withdrawal application processed");
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<List<WithdrawalApply>> getAllWithdrawalApplies() {
        return Response.success(withdrawalApplyService.getAllWithdrawalApplies());
    }

    private boolean isAdmin(User user) {
        return user != null && Integer.valueOf(1).equals(user.getRole());
    }

    private boolean isMerchantOwner(Long merchantId, User user) {
        if (user == null || merchantId == null) return false;
        var merchant = merchantService.getByUserId(user.getId());
        return merchant != null && merchantId.equals(merchant.getId());
    }
}
