package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.SkillExchangeEvaluation;

public interface SkillExchangeEvaluationService extends IService<SkillExchangeEvaluation> {
    void createEvaluation(Long skillExchangeId, Long evaluatorId, Long evaluateeId, Integer rating, String comment);
    boolean hasEvaluated(Long skillExchangeId, Long evaluatorId);
}
