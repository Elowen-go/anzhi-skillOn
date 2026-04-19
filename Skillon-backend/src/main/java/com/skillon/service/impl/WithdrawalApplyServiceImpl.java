package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.WithdrawalApply;
import com.skillon.mapper.WithdrawalApplyMapper;
import com.skillon.service.WithdrawalApplyService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 提现申请服务实现
 */
@Service
public class WithdrawalApplyServiceImpl extends ServiceImpl<WithdrawalApplyMapper, WithdrawalApply> implements WithdrawalApplyService {

    /**
     * 提交提现申请
     */
    @Override
    public void submitWithdrawalApply(WithdrawalApply withdrawalApply) {
        withdrawalApply.setStatus(0); // 0-待处理
        withdrawalApply.setCreateTime(LocalDateTime.now());
        save(withdrawalApply);
    }

    /**
     * 根据商家ID获取所有提现申请
     */
    @Override
    public List<WithdrawalApply> getMerchantWithdrawalApplies(Long merchantId) {
        return list(new LambdaQueryWrapper<WithdrawalApply>()
                .eq(WithdrawalApply::getMerchantId, merchantId)
                .orderByDesc(WithdrawalApply::getCreateTime));
    }

    /**
     * 处理提现申请
     */
    @Override
    public void processWithdrawalApply(Long id, Integer status, String processingNotes) {
        WithdrawalApply withdrawalApply = getById(id);
        if (withdrawalApply != null) {
            withdrawalApply.setStatus(status);
            withdrawalApply.setProcessingNotes(processingNotes);
            withdrawalApply.setUpdateTime(LocalDateTime.now());
            updateById(withdrawalApply);
        }
    }

    /**
     * 获取所有提现申请
     */
    @Override
    public List<WithdrawalApply> getAllWithdrawalApplies() {
        return list(new LambdaQueryWrapper<WithdrawalApply>()
                .orderByDesc(WithdrawalApply::getCreateTime));
    }
}
