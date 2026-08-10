package com.skillon.controller;

import com.skillon.entity.Response;
import com.skillon.entity.User;
import com.skillon.entity.WithdrawalAccount;
import com.skillon.service.MerchantService;
import com.skillon.service.WithdrawalAccountService;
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
@RequestMapping("/withdrawal-accounts")
public class WithdrawalAccountController {

    private final WithdrawalAccountService withdrawalAccountService;
    private final MerchantService merchantService;

    public WithdrawalAccountController(WithdrawalAccountService withdrawalAccountService,
                                       MerchantService merchantService) {
        this.withdrawalAccountService = withdrawalAccountService;
        this.merchantService = merchantService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<List<WithdrawalAccount>> getWithdrawalAccounts(
            @RequestParam(required = false) Long merchantId,
            @AuthenticationPrincipal User user) {
        Long targetMerchantId = resolveMerchantId(merchantId, user);
        if (targetMerchantId == null) return Response.error(400, "merchantId is required");
        return Response.success(withdrawalAccountService.getByMerchantId(targetMerchantId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<WithdrawalAccount> addWithdrawalAccount(@RequestBody WithdrawalAccount account,
                                                             @AuthenticationPrincipal User user) {
        Long merchantId = resolveMerchantId(account.getMerchantId(), user);
        if (merchantId == null) return Response.error(403, "not allowed to manage withdrawal accounts");
        account.setId(null);
        account.setMerchantId(merchantId);
        if (account.getAccountType() == null || account.getAccountType() < 1 || account.getAccountType() > 3
                || account.getAccountName() == null || account.getAccountName().isBlank()
                || account.getAccountNumber() == null || account.getAccountNumber().isBlank()
                || (account.getAccountType() == 1 && (account.getBankName() == null || account.getBankName().isBlank()))) {
            return Response.error(400, "invalid withdrawal account fields");
        }
        if (account.getStatus() == null) account.setStatus(1);
        if (account.getIsDefault() == null) account.setIsDefault(0);
        withdrawalAccountService.save(account);
        if (Integer.valueOf(1).equals(account.getIsDefault())) {
            withdrawalAccountService.setDefault(account.getId(), merchantId);
        }
        return Response.success(account);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<WithdrawalAccount> updateWithdrawalAccount(@PathVariable Long id,
                                                                @RequestBody WithdrawalAccount account,
                                                                @AuthenticationPrincipal User user) {
        WithdrawalAccount existing = withdrawalAccountService.getById(id);
        if (existing == null || account == null || !canManage(existing.getMerchantId(), user)) {
            return Response.error(403, "not allowed to update this withdrawal account");
        }
        if (account.getAccountType() == null) account.setAccountType(existing.getAccountType());
        if (account.getAccountName() == null) account.setAccountName(existing.getAccountName());
        if (account.getAccountNumber() == null) account.setAccountNumber(existing.getAccountNumber());
        if (account.getBankName() == null) account.setBankName(existing.getBankName());
        if (account.getStatus() == null) account.setStatus(existing.getStatus());
        if (account.getIsDefault() == null) account.setIsDefault(existing.getIsDefault());
        if (account.getAccountType() < 1 || account.getAccountType() > 3
                || account.getAccountName().isBlank() || account.getAccountNumber().isBlank()
                || (account.getAccountType() == 1 && account.getBankName().isBlank())
                || (account.getStatus() != 0 && account.getStatus() != 1)
                || (account.getIsDefault() != 0 && account.getIsDefault() != 1)) {
            return Response.error(400, "invalid withdrawal account fields");
        }
        account.setId(id);
        account.setMerchantId(existing.getMerchantId());
        withdrawalAccountService.updateById(account);
        if (Integer.valueOf(1).equals(account.getIsDefault())) {
            withdrawalAccountService.setDefault(id, existing.getMerchantId());
        }
        return Response.success(withdrawalAccountService.getById(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<Boolean> deleteWithdrawalAccount(@PathVariable Long id,
                                                      @AuthenticationPrincipal User user) {
        WithdrawalAccount existing = withdrawalAccountService.getById(id);
        if (existing == null || !canManage(existing.getMerchantId(), user)) {
            return Response.error(403, "not allowed to delete this withdrawal account");
        }
        boolean removed = withdrawalAccountService.removeById(id);
        if (removed && Integer.valueOf(1).equals(existing.getIsDefault())) {
            withdrawalAccountService.getByMerchantId(existing.getMerchantId()).stream()
                    .filter(account -> Integer.valueOf(1).equals(account.getStatus()))
                    .findFirst()
                    .ifPresent(account -> withdrawalAccountService.setDefault(account.getId(), existing.getMerchantId()));
        }
        return Response.success(removed);
    }

    @PutMapping("/{id}/default")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<Boolean> setDefaultWithdrawalAccount(@PathVariable Long id,
                                                          @AuthenticationPrincipal User user) {
        WithdrawalAccount existing = withdrawalAccountService.getById(id);
        if (existing == null || !canManage(existing.getMerchantId(), user)) {
            return Response.error(403, "not allowed to set this withdrawal account");
        }
        withdrawalAccountService.setDefault(id, existing.getMerchantId());
        return Response.success(true);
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
        var merchant = merchantService.getByUserId(user.getId());
        return merchant == null ? null : merchant.getId();
    }
}
