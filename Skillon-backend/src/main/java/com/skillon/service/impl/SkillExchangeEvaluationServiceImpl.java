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

    @Override
    public List<SkillExchangeEvaluation> getByEvaluatorId(Long evaluatorId) {
        return list(new LambdaQueryWrapper<SkillExchangeEvaluation>()
                .eq(SkillExchangeEvaluation::getEvaluatorId, evaluatorId)
                .orderByDesc(SkillExchangeEvaluation::getCreateTime)
        );
    }

    @Override
    public List<SkillExchangeEvaluation> getByEvaluateeId(Long evaluateeId) {
        return list(new LambdaQueryWrapper<SkillExchangeEvaluation>()
                .eq(SkillExchangeEvaluation::getEvaluateeId, evaluateeId)
                .orderByDesc(SkillExchangeEvaluation::getCreateTime)
        );
    }
}
