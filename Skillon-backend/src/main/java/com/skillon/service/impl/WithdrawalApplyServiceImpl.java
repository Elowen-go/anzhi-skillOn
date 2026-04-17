package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.skillon.entity.WithdrawalApply;
import com.skillon.mapper.WithdrawalApplyMapper;
import com.skillon.service.WithdrawalApplyService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 提现申请服务实现
 */
@Service
public class WithdrawalApplyServiceImpl implements WithdrawalApplyService {

    private final WithdrawalApplyMapper withdrawalApplyMapper;

    public WithdrawalApplyServiceImpl(WithdrawalApplyMapper withdrawalApplyMapper) {
        this.withdrawalApplyMapper = withdrawalApplyMapper;
    }

    @Override
    public void submitWithdrawalApply(WithdrawalApply withdrawalApply) {
        withdrawalApplyMapper.save(withdrawalApply);
    }

    @Override
    public List<WithdrawalApply> getMerchantWithdrawalApplies(Long merchantId) {
        LambdaQueryWrapper<WithdrawalApply> queryWrapper = new LambdaQueryWrapper<WithdrawalApply>()
                .eq(WithdrawalApply::getMerchantId, merchantId)
                .orderByDesc(WithdrawalApply::getCreateTime);
        return withdrawalApplyMapper.list(queryWrapper);
    }

    @Override
    public void processWithdrawalApply(Long id, Integer status, String processingNotes) {
        WithdrawalApply withdrawalApply = withdrawalApplyMapper.getById(id);
        if (withdrawalApply != null) {
            withdrawalApply.setStatus(status);
            withdrawalApply.setProcessingNotes(processingNotes);
            withdrawalApplyMapper.updateById(withdrawalApply);
        }
    }

    @Override
    public List<WithdrawalApply> getAllWithdrawalApplies() {
        LambdaQueryWrapper<WithdrawalApply> queryWrapper = new LambdaQueryWrapper<WithdrawalApply>()
                .orderByDesc(WithdrawalApply::getCreateTime);
        return withdrawalApplyMapper.list(queryWrapper);
    }
}
