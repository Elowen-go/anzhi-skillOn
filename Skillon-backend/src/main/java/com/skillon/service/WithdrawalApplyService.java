package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.WithdrawalApply;
import java.util.List;

/**
 * 提现申请服务
 */
public interface WithdrawalApplyService extends IService<WithdrawalApply> {

    /**
     * 提交提现申请
     */
    void submitWithdrawalApply(WithdrawalApply withdrawalApply);

    /**
     * 获取商家的提现申请列表
     */
    List<WithdrawalApply> getMerchantWithdrawalApplies(Long merchantId);

    /**
     * 处理提现申请
     */
    void processWithdrawalApply(Long id, Integer status, String processingNotes);

    /**
     * 获取所有提现申请（管理员）
     */
    List<WithdrawalApply> getAllWithdrawalApplies();
}
