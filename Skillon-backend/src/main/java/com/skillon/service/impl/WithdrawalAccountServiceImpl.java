package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.WithdrawalAccount;
import com.skillon.mapper.WithdrawalAccountMapper;
import com.skillon.service.WithdrawalAccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 提现账户服务实现
 */
@Service
public class WithdrawalAccountServiceImpl extends ServiceImpl<WithdrawalAccountMapper, WithdrawalAccount> implements WithdrawalAccountService {

    @Override
    public List<WithdrawalAccount> getByMerchantId(Long merchantId) {
        return getList(new LambdaQueryWrapper<WithdrawalAccount>()
                .eq(WithdrawalAccount::getMerchantId, merchantId)
                .orderByDesc(WithdrawalAccount::getIsDefault)
                .orderByDesc(WithdrawalAccount::getCreateTime));
    }

    @Override
    public WithdrawalAccount getByIdAndMerchantId(Long id, Long merchantId) {
        return getOne(new LambdaQueryWrapper<WithdrawalAccount>()
                .eq(WithdrawalAccount::getId, id)
                .eq(WithdrawalAccount::getMerchantId, merchantId));
    }

    @Override
    @Transactional
    public void setDefault(Long id, Long merchantId) {
        // 先将该商家所有账户设为非默认
        WithdrawalAccount account = new WithdrawalAccount();
        account.setIsDefault(0);
        update(account, new LambdaQueryWrapper<WithdrawalAccount>()
                .eq(WithdrawalAccount::getMerchantId, merchantId));
        // 再将指定账户设为默认
        WithdrawalAccount defaultAccount = new WithdrawalAccount();
        defaultAccount.setId(id);
        defaultAccount.setIsDefault(1);
        updateById(defaultAccount);
    }

    private List<WithdrawalAccount> getList(LambdaQueryWrapper<WithdrawalAccount> queryWrapper) {
        return baseMapper.selectList(queryWrapper);
    }
}
