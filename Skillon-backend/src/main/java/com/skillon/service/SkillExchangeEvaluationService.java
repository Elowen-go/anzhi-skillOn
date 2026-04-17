package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.SkillExchangeEvaluation;

import java.util.List;

public interface SkillExchangeEvaluationService extends IService<SkillExchangeEvaluation> {
    void createEvaluation(Long skillExchangeId, Long evaluatorId, Long evaluateeId, Integer rating, String comment);
    boolean hasEvaluated(Long skillExchangeId, Long evaluatorId);
    List<SkillExchangeEvaluation> getByEvaluatorId(Long evaluatorId);
    List<SkillExchangeEvaluation> getByEvaluateeId(Long evaluateeId);
}
