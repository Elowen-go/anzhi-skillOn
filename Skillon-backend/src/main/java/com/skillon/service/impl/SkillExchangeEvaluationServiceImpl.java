package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.SkillExchangeEvaluation;
import com.skillon.mapper.SkillExchangeEvaluationMapper;
import com.skillon.service.SkillExchangeEvaluationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SkillExchangeEvaluationServiceImpl extends ServiceImpl<SkillExchangeEvaluationMapper, SkillExchangeEvaluation> implements SkillExchangeEvaluationService {
    
    /**
     * 创建服务交换评价
     * @param skillExchangeId 服务交换ID
     * @param evaluatorId 评价人ID
     * @param evaluateeId 被评价人ID
     * @param rating 评价星级（1-5）
     * @param comment 评价内容
     */
    @Override
    public void createEvaluation(Long skillExchangeId, Long evaluatorId, Long evaluateeId, Integer rating, String comment) {
        SkillExchangeEvaluation evaluation = new SkillExchangeEvaluation();
        evaluation.setSkillExchangeId(skillExchangeId);
        evaluation.setEvaluatorId(evaluatorId);
        evaluation.setEvaluateeId(evaluateeId);
        evaluation.setRating(rating);
        evaluation.setComment(comment);
        evaluation.setCreateTime(LocalDateTime.now());
        save(evaluation);
    }
    
    /**
     * 检查用户是否已评价
     * @param skillExchangeId 服务交换ID
     * @param evaluatorId 评价人ID
     * @return 是否已评价
     */
    @Override
    public boolean hasEvaluated(Long skillExchangeId, Long evaluatorId) {
        return count(new LambdaQueryWrapper<SkillExchangeEvaluation>()
                .eq(SkillExchangeEvaluation::getSkillExchangeId, skillExchangeId)
                .eq(SkillExchangeEvaluation::getEvaluatorId, evaluatorId)
        ) > 0;
    }
    
    /**
     * 根据评价人ID获取评价列表
     * @param evaluatorId 评价人ID
     * @return 评价实体列表
     */
    @Override
    public List<SkillExchangeEvaluation> getByEvaluatorId(Long evaluatorId) {
        return list(new LambdaQueryWrapper<SkillExchangeEvaluation>()
                .eq(SkillExchangeEvaluation::getEvaluatorId, evaluatorId)
                .orderByDesc(SkillExchangeEvaluation::getCreateTime)
        );
    }
    
    /**
     * 根据被评价人ID获取评价列表
     * @param evaluateeId 被评价人ID
     * @return 评价实体列表
     */
    @Override
    public List<SkillExchangeEvaluation> getByEvaluateeId(Long evaluateeId) {
        return list(new LambdaQueryWrapper<SkillExchangeEvaluation>()
                .eq(SkillExchangeEvaluation::getEvaluateeId, evaluateeId)
                .orderByDesc(SkillExchangeEvaluation::getCreateTime)
        );
    }
}
