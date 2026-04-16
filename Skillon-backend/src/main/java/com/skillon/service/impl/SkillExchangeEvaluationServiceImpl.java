package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.SkillExchangeEvaluation;
import com.skillon.mapper.SkillExchangeEvaluationMapper;
import com.skillon.service.SkillExchangeEvaluationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SkillExchangeEvaluationServiceImpl extends ServiceImpl<SkillExchangeEvaluationMapper, SkillExchangeEvaluation> implements SkillExchangeEvaluationService {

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

    @Override
    public boolean hasEvaluated(Long skillExchangeId, Long evaluatorId) {
        return count(new LambdaQueryWrapper<SkillExchangeEvaluation>()
                .eq(SkillExchangeEvaluation::getSkillExchangeId, skillExchangeId)
                .eq(SkillExchangeEvaluation::getEvaluatorId, evaluatorId)
        ) > 0;
    }
}
