package com.skillon.controller;

import com.skillon.entity.Evaluation;
import com.skillon.entity.Response;
import com.skillon.service.EvaluationService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/evaluations")
public class EvaluationController {

    @Resource
    private EvaluationService evaluationService;

    /**
     * 创建评价
     * @param evaluation 评价实体
     * @return 创建后的评价实体
     */
    @PostMapping
    public Response<Evaluation> createEvaluation(@RequestBody Evaluation evaluation) {
        boolean result = evaluationService.createEvaluation(evaluation);
        if (result) {
            return Response.success(evaluation);
        }
        return Response.error("创建评价失败");
    }

    /**
     * 获取商家的评价列表
     * @param merchantId 商家ID
     * @return 评价列表
     */
    @GetMapping("/merchant/{merchantId}")
    public Response<List<Evaluation>> getMerchantEvaluations(@PathVariable Long merchantId) {
        return Response.success(evaluationService.getByMerchantId(merchantId));
    }

    /**
     * 回复评价
     * @param evaluationId 评价ID
     * @param reply 回复内容
     * @return 是否回复成功
     */
    @PutMapping("/reply/{evaluationId}")
    public Response<Boolean> replyToEvaluation(@PathVariable Long evaluationId, @RequestBody Map<String, String> reply) {
        return Response.success(evaluationService.replyToEvaluation(evaluationId, reply.get("reply")));
    }

    /**
     * 获取商家的平均评分
     * @param merchantId 商家ID
     * @return 平均评分
     */
    @GetMapping("/merchant/{merchantId}/average-rating")
    public Response<Double> getMerchantAverageRating(@PathVariable Long merchantId) {
        return Response.success(evaluationService.getAverageRatingByMerchantId(merchantId));
    }

    /**
     * 获取评价趋势
     * @param merchantId 商家ID
     * @param period 周期：day, week, month
     * @return 评价趋势数据
     */
    @GetMapping("/merchant/{merchantId}/trend")
    public Response<List<Map<String, Object>>> getEvaluationTrend(@PathVariable Long merchantId, @RequestParam String period) {
        return Response.success(evaluationService.getEvaluationTrend(merchantId, period));
    }

    /**
     * 获取服务评价对比
     * @param merchantId 商家ID
     * @return 服务评价对比数据
     */
    @GetMapping("/merchant/{merchantId}/service-comparison")
    public Response<List<Map<String, Object>>> getServiceEvaluationComparison(@PathVariable Long merchantId) {
        return Response.success(evaluationService.getServiceEvaluationComparison(merchantId));
    }

    /**
     * 获取评价关键词
     * @param merchantId 商家ID
     * @param limit 限制数量
     * @return 评价关键词列表
     */
    @GetMapping("/merchant/{merchantId}/keywords")
    public Response<List<String>> getEvaluationKeywords(@PathVariable Long merchantId, @RequestParam int limit) {
        return Response.success(evaluationService.getEvaluationKeywords(merchantId, limit));
    }
}
