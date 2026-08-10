package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.FinanceRecord;

import java.util.List;
import java.util.Map;

public interface FinanceService extends IService<FinanceRecord> {
    // 获取商家财务记录
    List<FinanceRecord> getFinanceRecordsByMerchantId(Long merchantId, Integer page, Integer size, Integer type, Integer status);

    long countFinanceRecordsByMerchantId(Long merchantId, Integer type, Integer status);
    
    // 创建提现申请
    FinanceRecord createWithdrawal(Long merchantId, double amount, String remark);
    
    // 获取财务统计
    Map<String, Object> getFinanceStats(Long merchantId, String period); // period: day, week, month, year
    
    // 获取商家总余额
    double getMerchantBalance(Long merchantId);
}
