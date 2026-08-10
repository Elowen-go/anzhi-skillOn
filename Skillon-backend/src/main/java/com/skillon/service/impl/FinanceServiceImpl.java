package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.FinanceRecord;
import com.skillon.mapper.FinanceRecordMapper;
import com.skillon.mapper.WithdrawalApplyMapper;
import com.skillon.service.FinanceService;
import com.skillon.service.WithdrawalApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FinanceServiceImpl extends ServiceImpl<FinanceRecordMapper, FinanceRecord> implements FinanceService {

    @Autowired
    private WithdrawalApplyService withdrawalApplyService;
    
    @Autowired
    private WithdrawalApplyMapper withdrawalApplyMapper;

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

    @Override
    public long countFinanceRecordsByMerchantId(Long merchantId, Integer type, Integer status) {
        QueryWrapper<FinanceRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("merchant_id", merchantId);
        if (type != null) {
            queryWrapper.eq("type", type);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        return baseMapper.selectCount(queryWrapper);
    }

    /**
     * 创建提现申请
     * @param merchantId 商户ID
     * @param amount 提现金额
     * @param remark 提现备注
     * @return 提现记录
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public FinanceRecord createWithdrawal(Long merchantId, double amount, String remark) {
        if (merchantId == null || !Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("withdrawal amount must be positive");
        }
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
        
        // 一次分组聚合查询替代三次全量查询（修复全量加载问题）
        QueryWrapper<FinanceRecord> statsQuery = new QueryWrapper<>();
        statsQuery.select("type", "COALESCE(SUM(amount), 0) as total")
                .eq("merchant_id", merchantId)
                .in("type", 1, 2, 3)
                .eq("status", 2)
                .ge("create_time", start)
                .groupBy("type");
        List<Map<String, Object>> statsResult = baseMapper.selectMaps(statsQuery);
        
        double totalIncome = 0, totalWithdrawal = 0, totalRefund = 0;
        for (Map<String, Object> row : statsResult) {
            int type = ((Number) row.get("type")).intValue();
            double total = ((Number) row.get("total")).doubleValue();
            if (type == 1) totalIncome = total;
            else if (type == 2) totalWithdrawal = total;
            else if (type == 3) totalRefund = total;
        }
        
        // 计算净收入
        double netIncome = totalIncome - totalRefund;
        
        // 添加到统计结果
        stats.put("totalIncome", totalIncome);
        stats.put("totalWithdrawal", totalWithdrawal);
        stats.put("totalRefund", totalRefund);
        stats.put("netIncome", netIncome);
        stats.put("balance", getMerchantBalance(merchantId));
        stats.put("frozenAmount", getFrozenAmount(merchantId));
        
        // 获取收入趋势（使用SQL聚合，避免全量加载）
        List<Map<String, Object>> incomeTrend = new ArrayList<>();
        
        if (period.equals("day")) {
            // 按小时统计
            for (int i = 0; i < 24; i++) {
                LocalDateTime hourStart = now.minusHours(23 - i).withMinute(0).withSecond(0).withNano(0);
                LocalDateTime hourEnd = hourStart.plusHours(1);
                
                QueryWrapper<FinanceRecord> hourQuery = new QueryWrapper<>();
                hourQuery.select("COALESCE(SUM(amount), 0) as total")
                        .eq("merchant_id", merchantId)
                        .eq("type", 1)
                        .eq("status", 2)
                        .between("create_time", hourStart, hourEnd);
                double hourIncome = aggregateAmount(baseMapper.selectMaps(hourQuery));
                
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
                dayQuery.select("COALESCE(SUM(amount), 0) as total")
                        .eq("merchant_id", merchantId)
                        .eq("type", 1)
                        .eq("status", 2)
                        .between("create_time", dayStart, dayEnd);
                double dayIncome = aggregateAmount(baseMapper.selectMaps(dayQuery));
                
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
                dayQuery.select("COALESCE(SUM(amount), 0) as total")
                        .eq("merchant_id", merchantId)
                        .eq("type", 1)
                        .eq("status", 2)
                        .between("create_time", dayStart, dayEnd);
                double dayIncome = aggregateAmount(baseMapper.selectMaps(dayQuery));
                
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
                monthQuery.select("COALESCE(SUM(amount), 0) as total")
                        .eq("merchant_id", merchantId)
                        .eq("type", 1)
                        .eq("status", 2)
                        .between("create_time", monthStart, monthEnd);
                double monthIncome = aggregateAmount(baseMapper.selectMaps(monthQuery));
                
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
     * 从聚合查询结果中提取金额
     */
    private double aggregateAmount(List<Map<String, Object>> result) {
        return result.isEmpty() ? 0 : ((Number) result.get(0).get("total")).doubleValue();
    }
    
    /**
     * 获取商户可用余额
     * @param merchantId 商户ID
     * @return 可用余额
     */
    @Override
    public double getMerchantBalance(Long merchantId) {
        // 使用 SQL SUM 聚合查询，避免全量加载（修复全量加载问题）
        QueryWrapper<FinanceRecord> incomeQuery = new QueryWrapper<>();
        incomeQuery.select("COALESCE(SUM(amount), 0) as total")
                .eq("merchant_id", merchantId)
                .eq("type", 1) // 收入
                .eq("status", 2); // 已完成
        double totalIncome = aggregateAmount(baseMapper.selectMaps(incomeQuery));
        
        // 计算总支出（提现和退款）
        QueryWrapper<FinanceRecord> expenseQuery = new QueryWrapper<>();
        expenseQuery.select("COALESCE(SUM(amount), 0) as total")
                .eq("merchant_id", merchantId)
                .in("type", 2, 3) // 提现和退款
                .eq("status", 2); // 已完成
        double totalExpense = aggregateAmount(baseMapper.selectMaps(expenseQuery));
        
        // 计算冻结金额（待处理的提现申请）
        double frozenAmount = getFrozenAmount(merchantId);
        
        // 计算可用余额
        return totalIncome - totalExpense - frozenAmount;
    }

    /**
     * 获取商家冻结金额（待处理的提现申请）
     */
    public double getFrozenAmount(Long merchantId) {
        QueryWrapper<com.skillon.entity.WithdrawalApply> query = new QueryWrapper<>();
        query.select("COALESCE(SUM(amount), 0) as total")
                .eq("merchant_id", merchantId)
                .eq("status", 0); // 0-待处理
        return aggregateAmount(withdrawalApplyMapper.selectMaps(query));
    }
}
