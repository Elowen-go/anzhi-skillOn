package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.WithdrawalAccount;

import java.util.List;

/**
 * 提现账户服务
 */
public interface WithdrawalAccountService extends IService<WithdrawalAccount> {
    List<WithdrawalAccount> getByMerchantId(Long merchantId);
    WithdrawalAccount getByIdAndMerchantId(Long id, Long merchantId);
    void setDefault(Long id, Long merchantId);
}
