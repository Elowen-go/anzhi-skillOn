package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.Evaluation;

import java.util.List;
import java.util.Map;

public interface EvaluationService extends IService<Evaluation> {
    Evaluation getByOrderId(Long orderId);
    List<Evaluation> getByServiceId(Long serviceId);
    List<Evaluation> getByUserId(Long userId);
    List<Evaluation> getByMerchantId(Long merchantId);
    boolean createEvaluation(Evaluation evaluation);
    boolean replyToEvaluation(Long evaluationId, String reply);
    Double getAverageRatingByServiceId(Long serviceId);
    Double getAverageRatingByMerchantId(Long merchantId);
    List<Map<String, Object>> getEvaluationTrend(Long merchantId, String period);
    List<Map<String, Object>> getServiceEvaluationComparison(Long merchantId);
    List<String> getEvaluationKeywords(Long merchantId, int limit);
    Map<Integer, Integer> getRatingDistributionByServiceId(Long serviceId);
    Map<Integer, Integer> getRatingDistributionByMerchantId(Long merchantId);
}
