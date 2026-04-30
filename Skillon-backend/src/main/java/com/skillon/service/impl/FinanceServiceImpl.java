package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.FinanceRecord;
import com.skillon.entity.WithdrawalApply;
import com.skillon.mapper.FinanceRecordMapper;
import com.skillon.service.FinanceService;
import com.skillon.service.WithdrawalApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FinanceServiceImpl extends ServiceImpl<FinanceRecordMapper, FinanceRecord> implements FinanceService {

    @Autowired
    private WithdrawalApplyService withdrawalApplyService;

    public FinanceServiceImpl() {
    }

    /**
     * 根据商户ID获取所有财务记录
     * @param merchantId 商户ID
     * @param page 页码
     * @param size 每页数量
     * @param type 交易类型（1-充值，2-提现）
     * @param status 状态（1-待处理，2-已处理，3-已拒绝）
     * @return 财务记录列表
     */
    @Override
    public List<FinanceRecord> getFinanceRecordsByMerchantId(Long merchantId, Integer page, Integer size, Integer type, Integer status) {
        QueryWrapper<FinanceRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("merchant_id", merchantId);
        if (type != null) {
            queryWrapper.eq("type", type);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("create_time");
        
        if (page != null && size != null) {
            int offset = (page - 1) * size;
            queryWrapper.last("LIMIT " + offset + ", " + size);
        }
        
        return baseMapper.selectList(queryWrapper);
    }

    /**
     * 创建提现申请
     * @param merchantId 商户ID
     * @param amount 提现金额
     * @param remark 提现备注
     * @return 提现记录
     */
    @Override
    public FinanceRecord createWithdrawal(Long merchantId, double amount, String remark) {
        // 检查余额是否足够
        double balance = getMerchantBalance(merchantId);
        if (balance < amount) {
            throw new RuntimeException("余额不足");
        }
        
        // 创建提现记录
        FinanceRecord record = new FinanceRecord();
        record.setMerchantId(merchantId);
        record.setType(2); // 提现
        record.setAmount(BigDecimal.valueOf(amount));
        record.setStatus(1); // 待处理
        record.setRemark(remark);
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        
        baseMapper.insert(record);
        return record;
    }

    /**
     * 获取商户财务统计
     * @param merchantId 商户ID
     * @param period 时间周期（day、week、month、year）
     * @return 财务统计
     */
    @Override
    public Map<String, Object> getFinanceStats(Long merchantId, String period) {
        Map<String, Object> stats = new HashMap<>();
        
        // 计算时间范围
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now;
        
        switch (period) {
            case "day":
                start = now.minusDays(1);
                break;
            case "week":
                start = now.minusWeeks(1);
                break;
            case "month":
                start = now.minusMonths(1);
                break;
            case "year":
                start = now.minusYears(1);
                break;
        }
        
        // 获取收入统计
        QueryWrapper<FinanceRecord> incomeQuery = new QueryWrapper<>();
        incomeQuery.eq("merchant_id", merchantId);
        incomeQuery.eq("type", 1); // 收入
        incomeQuery.eq("status", 2); // 已完成
        incomeQuery.ge("create_time", start);
        List<FinanceRecord> incomeRecords = baseMapper.selectList(incomeQuery);
        double totalIncome = incomeRecords.stream()
                .mapToDouble(record -> record.getAmount().doubleValue())
                .sum();
        
        // 获取提现统计
        QueryWrapper<FinanceRecord> withdrawalQuery = new QueryWrapper<>();
        withdrawalQuery.eq("merchant_id", merchantId);
        withdrawalQuery.eq("type", 2); // 提现
        withdrawalQuery.eq("status", 2); // 已完成
        withdrawalQuery.ge("create_time", start);
        List<FinanceRecord> withdrawalRecords = baseMapper.selectList(withdrawalQuery);
        double totalWithdrawal = withdrawalRecords.stream()
                .mapToDouble(record -> record.getAmount().doubleValue())
                .sum();
        
        // 获取退款统计
        QueryWrapper<FinanceRecord> refundQuery = new QueryWrapper<>();
        refundQuery.eq("merchant_id", merchantId);
        refundQuery.eq("type", 3); // 退款
        refundQuery.eq("status", 2); // 已完成
        refundQuery.ge("create_time", start);
        List<FinanceRecord> refundRecords = baseMapper.selectList(refundQuery);
        double totalRefund = refundRecords.stream()
                .mapToDouble(record -> record.getAmount().doubleValue())
                .sum();
        
        // 计算净收入
        double netIncome = totalIncome - totalRefund;
        
        // 添加到统计结果
        stats.put("totalIncome", totalIncome);
        stats.put("totalWithdrawal", totalWithdrawal);
        stats.put("totalRefund", totalRefund);
        stats.put("netIncome", netIncome);
        stats.put("balance", getMerchantBalance(merchantId));
        stats.put("frozenAmount", getFrozenAmount(merchantId)); // 添加冻结金额
        
        // 获取收入趋势
        List<Map<String, Object>> incomeTrend = new ArrayList<>();
        
        if (period.equals("day")) {
            // 按小时统计
            for (int i = 0; i < 24; i++) {
                LocalDateTime hourStart = now.minusHours(23 - i).withMinute(0).withSecond(0).withNano(0);
                LocalDateTime hourEnd = hourStart.plusHours(1);
                
                QueryWrapper<FinanceRecord> hourQuery = new QueryWrapper<>();
                hourQuery.eq("merchant_id", merchantId);
                hourQuery.eq("type", 1);
                hourQuery.eq("status", 2);
                hourQuery.between("create_time", hourStart, hourEnd);
                List<FinanceRecord> hourRecords = baseMapper.selectList(hourQuery);
                double hourIncome = hourRecords.stream()
                        .mapToDouble(record -> record.getAmount().doubleValue())
                        .sum();
                
                Map<String, Object> hourData = new HashMap<>();
                hourData.put("time", hourStart.getHour() + "时");
                hourData.put("income", hourIncome);
                incomeTrend.add(hourData);
            }
        } else if (period.equals("week")) {
            // 按天统计
            for (int i = 0; i < 7; i++) {
                LocalDateTime dayStart = now.minusDays(6 - i).withHour(0).withMinute(0).withSecond(0).withNano(0);
                LocalDateTime dayEnd = dayStart.plusDays(1);
                
                QueryWrapper<FinanceRecord> dayQuery = new QueryWrapper<>();
                dayQuery.eq("merchant_id", merchantId);
                dayQuery.eq("type", 1);
                dayQuery.eq("status", 2);
                dayQuery.between("create_time", dayStart, dayEnd);
                List<FinanceRecord> dayRecords = baseMapper.selectList(dayQuery);
                double dayIncome = dayRecords.stream()
                        .mapToDouble(record -> record.getAmount().doubleValue())
                        .sum();
                
                Map<String, Object> dayData = new HashMap<>();
                dayData.put("time", dayStart.getDayOfMonth() + "日");
                dayData.put("income", dayIncome);
                incomeTrend.add(dayData);
            }
        } else if (period.equals("month")) {
            // 按天统计
            int daysInMonth = now.getMonth().length(now.toLocalDate().isLeapYear());
            for (int i = 0; i < daysInMonth; i++) {
                LocalDateTime dayStart = now.withDayOfMonth(i + 1).withHour(0).withMinute(0).withSecond(0).withNano(0);
                LocalDateTime dayEnd = dayStart.plusDays(1);
                
                QueryWrapper<FinanceRecord> dayQuery = new QueryWrapper<>();
                dayQuery.eq("merchant_id", merchantId);
                dayQuery.eq("type", 1);
                dayQuery.eq("status", 2);
                dayQuery.between("create_time", dayStart, dayEnd);
                List<FinanceRecord> dayRecords = baseMapper.selectList(dayQuery);
                double dayIncome = dayRecords.stream()
                        .mapToDouble(record -> record.getAmount().doubleValue())
                        .sum();
                
                Map<String, Object> dayData = new HashMap<>();
                dayData.put("time", dayStart.getDayOfMonth() + "日");
                dayData.put("income", dayIncome);
                incomeTrend.add(dayData);
            }
        } else if (period.equals("year")) {
            // 按月统计
            for (int i = 0; i < 12; i++) {
                LocalDateTime monthStart = now.withMonth(i + 1).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
                LocalDateTime monthEnd = monthStart.plusMonths(1);
                
                QueryWrapper<FinanceRecord> monthQuery = new QueryWrapper<>();
                monthQuery.eq("merchant_id", merchantId);
                monthQuery.eq("type", 1);
                monthQuery.eq("status", 2);
                monthQuery.between("create_time", monthStart, monthEnd);
                List<FinanceRecord> monthRecords = baseMapper.selectList(monthQuery);
                double monthIncome = monthRecords.stream()
                        .mapToDouble(record -> record.getAmount().doubleValue())
                        .sum();
                
                Map<String, Object> monthData = new HashMap<>();
                monthData.put("time", monthStart.getMonth().getValue() + "月");
                monthData.put("income", monthIncome);
                incomeTrend.add(monthData);
            }
        }
        
        stats.put("incomeTrend", incomeTrend);
        return stats;
    }
    
    /**
     * 获取商户可用余额
     * @param merchantId 商户ID
     * @return 可用余额
     */
    @Override
    public double getMerchantBalance(Long merchantId) {
        // 计算总收入
        QueryWrapper<FinanceRecord> incomeQuery = new QueryWrapper<>();
        incomeQuery.eq("merchant_id", merchantId);
        incomeQuery.eq("type", 1); // 收入
        incomeQuery.eq("status", 2); // 已完成
        List<FinanceRecord> incomeRecords = baseMapper.selectList(incomeQuery);
        double totalIncome = incomeRecords.stream()
                .mapToDouble(record -> record.getAmount().doubleValue())
                .sum();
        
        // 计算总支出（提现和退款）
        QueryWrapper<FinanceRecord> expenseQuery = new QueryWrapper<>();
        expenseQuery.eq("merchant_id", merchantId);
        expenseQuery.in("type", 2, 3); // 提现和退款
        expenseQuery.eq("status", 2); // 已完成
        List<FinanceRecord> expenseRecords = baseMapper.selectList(expenseQuery);
        double totalExpense = expenseRecords.stream()
                .mapToDouble(record -> record.getAmount().doubleValue())
                .sum();
        
        // 计算冻结金额（待处理的提现申请）
        double frozenAmount = getFrozenAmount(merchantId);
        
        // 计算可用余额
        return totalIncome - totalExpense - frozenAmount;
    }

    /**
     * 获取商家冻结金额（待处理的提现申请）
     */
    public double getFrozenAmount(Long merchantId) {
        List<WithdrawalApply> pendingList = withdrawalApplyService.list(
                new LambdaQueryWrapper<WithdrawalApply>()
                        .eq(WithdrawalApply::getMerchantId, merchantId)
                        .eq(WithdrawalApply::getStatus, 0)); // 0-待处理
        return pendingList.stream()
                .mapToDouble(record -> record.getAmount().doubleValue())
                .sum();
    }
}