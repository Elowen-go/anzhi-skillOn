package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.CreditRecord;
import com.skillon.entity.UserCredit;
import com.skillon.mapper.CreditRecordMapper;
import com.skillon.mapper.UserCreditMapper;
import com.skillon.service.BadgeService;
import com.skillon.service.CreditService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class CreditServiceImpl extends ServiceImpl<UserCreditMapper, UserCredit> implements CreditService {

    private final CreditRecordMapper creditRecordMapper;
    
    @Resource
    private BadgeService badgeService;

    public CreditServiceImpl(CreditRecordMapper creditRecordMapper) {
        this.creditRecordMapper = creditRecordMapper;
    }

    /**
     * 获取用户积分信息
     * @param userId 用户ID
     * @return 用户积分实体或null
     */
    @Override
    public UserCredit getUserCredit(Long userId) {
        UserCredit userCredit = getOne(new LambdaQueryWrapper<UserCredit>().eq(UserCredit::getUserId, userId));
        if (userCredit == null) {
            userCredit = new UserCredit();
            userCredit.setUserId(userId);
            userCredit.setCreditScore(0);
            userCredit.setLevel(1);
            userCredit.setCreateTime(LocalDateTime.now());
            save(userCredit);
        }
        return userCredit;
    }

    /**
     * 添加用户积分
     * @param userId 用户ID
     * @param type 积分类型（1：基础积分，2：额外积分）
     * @param score 积分值
     * @param description 积分变动描述
     */
    @Override
    public void addCredit(Long userId, Integer type, Integer score, String description) {
        UserCredit userCredit = getUserCredit(userId);
        
        // 计算新的积分和等级
        int newScore = userCredit.getCreditScore() + score;
        int newLevel = calculateLevel(newScore);
        
        // 更新用户积分
        userCredit.setCreditScore(newScore);
        userCredit.setLevel(newLevel);
        userCredit.setUpdateTime(LocalDateTime.now());
        updateById(userCredit);
        
        // 记录积分变动
        CreditRecord record = new CreditRecord();
        record.setUserId(userId);
        record.setType(type);
        record.setScoreChange(score);
        record.setTotalScore(newScore);
        record.setDescription(description);
        record.setCreateTime(LocalDateTime.now());
        creditRecordMapper.insert(record);
        
        // 检测并发放徽章
        badgeService.checkAndAwardBadges(userId);
    }

    /**
     * 添加技能交换积分
     * @param userId1 交换用户1ID
     * @param userId2 交换用户2ID
     * @param rating1 交换用户1的评价（1-5星）
     * @param rating2 交换用户2的评价（1-5星）
     */
    @Override
    public void addSkillExchangeCredit(Long userId1, Long userId2, Integer rating1, Integer rating2) {
        // 检查防刷分限制（只检查基础积分）
        if (!checkCreditLimit(userId1, userId2)) {
            return;
        }
        
        // 基础积分：完成交换 +10分/人
        int baseScore = 10;
        
        // 为双方添加基础积分
        addCredit(userId1, 1, baseScore, "技能交换完成");
        addCredit(userId2, 1, baseScore, "技能交换完成");
        
        // 额外积分：互评均为高分（4-5星）+5分/人
        if (rating1 >= 4 && rating2 >= 4) {
            int extraScore = 5;
            addCredit(userId1, 2, extraScore, "技能交换评价奖励：互评高分");
            addCredit(userId2, 2, extraScore, "技能交换评价奖励：互评高分");
        }
    }

    /**
     * 检查防刷分限制（只检查基础积分）
     * @param userId1 交换用户1ID
     * @param userId2 交换用户2ID
     * @return 是否符合防刷分限制
     */
    @Override
    public boolean checkCreditLimit(Long userId1, Long userId2) {
        LocalDateTime now = LocalDateTime.now();
        
        // 检查24小时内交换次数
        LocalDateTime dayAgo = now.minus(24, ChronoUnit.HOURS);
        long dayCount = creditRecordMapper.selectCount(
                new LambdaQueryWrapper<CreditRecord>()
                        .eq(CreditRecord::getUserId, userId1)
                        .eq(CreditRecord::getType, 1)
                        .ge(CreditRecord::getCreateTime, dayAgo)
        );
        
        if (dayCount > 10) {
            return false; // 24小时内交换次数>10，临时冻结计分
        }
        
        // 检查每日计分上限：5次/人
        LocalDateTime today = now.toLocalDate().atStartOfDay();
        long todayCount = creditRecordMapper.selectCount(
                new LambdaQueryWrapper<CreditRecord>()
                        .eq(CreditRecord::getUserId, userId1)
                        .eq(CreditRecord::getType, 1)
                        .ge(CreditRecord::getCreateTime, today)
        );
        
        if (todayCount >= 5) {
            return false; // 每日计分上限5次/人
        }
        
        // 检查每周计分上限：15次/人
        LocalDateTime weekAgo = now.minus(7, ChronoUnit.DAYS);
        long weekCount = creditRecordMapper.selectCount(
                new LambdaQueryWrapper<CreditRecord>()
                        .eq(CreditRecord::getUserId, userId1)
                        .eq(CreditRecord::getType, 1)
                        .ge(CreditRecord::getCreateTime, weekAgo)
        );
        
        if (weekCount >= 15) {
            return false; // 每周计分上限15次/人
        }
        
        // 检查月度计分上限：30次/人
        LocalDateTime monthAgo = now.minus(30, ChronoUnit.DAYS);
        long monthCount = creditRecordMapper.selectCount(
                new LambdaQueryWrapper<CreditRecord>()
                        .eq(CreditRecord::getUserId, userId1)
                        .eq(CreditRecord::getType, 1)
                        .ge(CreditRecord::getCreateTime, monthAgo)
        );
        
        if (monthCount >= 30) {
            return false; // 月度计分上限30次/人
        }
        
        return true;
    }

    /**
     * 计算用户积分等级
     * @param score 积分值
     * @return 积分等级
     */
    private int calculateLevel(int score) {
        if (score < 100) {
            return 1; // 青铜
        } else if (score < 300) {
            return 2; // 白银
        } else if (score < 500) {
            return 3; // 黄金
        } else {
            return 4; // 钻石
        }
    }
}
