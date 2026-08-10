package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.FinanceRecord;
import com.skillon.entity.Merchant;
import com.skillon.entity.WithdrawalApply;
import com.skillon.mapper.WithdrawalApplyMapper;
import com.skillon.service.FinanceService;
import com.skillon.service.MerchantService;
import com.skillon.service.WithdrawalApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 提现申请服务实现
 */
@Service
public class WithdrawalApplyServiceImpl extends ServiceImpl<WithdrawalApplyMapper, WithdrawalApply> implements WithdrawalApplyService {

    @Autowired
    @Lazy
    private FinanceService financeService;

    @Autowired
    private MerchantService merchantService;

    /**
     * 提交提现申请
     */
    @Override
    @Transactional
    public void submitWithdrawalApply(WithdrawalApply withdrawalApply) {
        if (withdrawalApply == null || withdrawalApply.getMerchantId() == null
                || withdrawalApply.getAmount() == null
                || withdrawalApply.getAmount().compareTo(BigDecimal.ZERO) <= 0
                || isBlank(withdrawalApply.getBankName())
                || isBlank(withdrawalApply.getBankAccount())
                || isBlank(withdrawalApply.getAccountName())) {
            throw new IllegalArgumentException("invalid withdrawal fields");
        }
        // 检查余额是否足够
        double balance = financeService.getMerchantBalance(withdrawalApply.getMerchantId());
        double amount = withdrawalApply.getAmount().doubleValue();
        if (balance < amount) {
            throw new RuntimeException("余额不足");
        }

        // 检查是否有待处理的申请，避免重复提现
        long pendingCount = count(new LambdaQueryWrapper<WithdrawalApply>()
                .eq(WithdrawalApply::getMerchantId, withdrawalApply.getMerchantId())
                .eq(WithdrawalApply::getStatus, 0)); // 0-待处理
        if (pendingCount > 0) {
            throw new RuntimeException("有待处理的提现申请，请等待审核后再提交");
        }

        withdrawalApply.setStatus(0); // 0-待处理
        withdrawalApply.setCreateTime(LocalDateTime.now());
        if (!save(withdrawalApply)) {
            throw new IllegalStateException("failed to save withdrawal application");
        }
    }

    /**
     * 根据商家ID获取所有提现申请
     */
    @Override
    public List<WithdrawalApply> getMerchantWithdrawalApplies(Long merchantId) {
        List<WithdrawalApply> list = list(new LambdaQueryWrapper<WithdrawalApply>()
                .eq(WithdrawalApply::getMerchantId, merchantId)
                .orderByDesc(WithdrawalApply::getCreateTime));
        fillMerchantNames(list);
        return list;
    }

    /**
     * 处理提现申请
     */
    @Override
    @Transactional
    public void processWithdrawalApply(Long id, Integer status, String processingNotes) {
        WithdrawalApply withdrawalApply = getById(id);
        if (withdrawalApply == null) {
            throw new IllegalArgumentException("withdrawal application not found");
        }
        if (status == null || (status != 2 && status != 3)) {
            throw new IllegalArgumentException("提现状态只能为已完成或已拒绝");
        }
        if (withdrawalApply != null && withdrawalApply.getStatus() == 0) { // 只有待处理的可以审核
            withdrawalApply.setStatus(status);
            withdrawalApply.setProcessingNotes(processingNotes);
            withdrawalApply.setUpdateTime(LocalDateTime.now());
            updateById(withdrawalApply);

            // 如果审核通过，创建财务记录
            if (status == 2) { // 2-已完成
                FinanceRecord record = new FinanceRecord();
                record.setMerchantId(withdrawalApply.getMerchantId());
                record.setType(2); // 2-提现
                record.setAmount(withdrawalApply.getAmount());
                record.setStatus(2); // 2-已完成
                record.setRemark("提现申请 # " + id + "：" + (processingNotes != null ? processingNotes : "审核通过"));
                record.setCreateTime(LocalDateTime.now());
                record.setUpdateTime(LocalDateTime.now());
                financeService.save(record);
            }
        }
    }

    /**
     * 获取所有提现申请
     */
    @Override
    public List<WithdrawalApply> getAllWithdrawalApplies() {
        List<WithdrawalApply> list = list(new LambdaQueryWrapper<WithdrawalApply>()
                .orderByDesc(WithdrawalApply::getCreateTime));
        fillMerchantNames(list);
        return list;
    }

    /**
     * 填充商家名称
     */
    private void fillMerchantNames(List<WithdrawalApply> list) {
        if (list.isEmpty()) {
            return;
        }
        List<Long> merchantIds = list.stream()
                .map(WithdrawalApply::getMerchantId)
                .distinct()
                .collect(Collectors.toList());
        List<Merchant> merchants = merchantService.listByIds(merchantIds);
        Map<Long, String> merchantNameMap = merchants.stream()
                .collect(Collectors.toMap(Merchant::getId, Merchant::getMerchantName, (a, b) -> a));
        list.forEach(apply -> {
            apply.setMerchantName(merchantNameMap.get(apply.getMerchantId()));
        });
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
