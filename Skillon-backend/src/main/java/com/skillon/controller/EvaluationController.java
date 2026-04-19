package com.skillon.controller;

import com.skillon.entity.*;
import com.skillon.service.*;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/evaluations")
public class EvaluationController {

    @Resource
    private EvaluationService evaluationService;

    @Resource
    private SkillExchangeEvaluationService skillExchangeEvaluationService;

    @Resource
    private SkillExchangeService skillExchangeService;

    @Resource
    private ServiceService serviceService;

    @Resource
    private UserService userService;

    @Resource
    private MerchantService merchantService;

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
     * 获取服务的评价列表
     * @param serviceId 服务ID
     * @param page 页码
     * @param size 每页数量
     * @return 评价列表
     */
    @GetMapping("/service/{serviceId}")
    public Response<Map<String, Object>> getServiceEvaluations(@PathVariable Long serviceId,
                                                                 @RequestParam(defaultValue = "1") int page,
                                                                 @RequestParam(defaultValue = "10") int size) {
        List<Evaluation> evaluations = evaluationService.getByServiceId(serviceId);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // 转换评价数据，添加用户名和头像
        List<Map<String, Object>> evaluationList = new ArrayList<>();
        for (Evaluation evaluation : evaluations) {
            Map<String, Object> evalMap = new HashMap<>();
            evalMap.put("id", evaluation.getId());
            evalMap.put("serviceId", evaluation.getServiceId());
            evalMap.put("orderId", evaluation.getOrderId());
            evalMap.put("rating", evaluation.getRating());
            evalMap.put("content", evaluation.getContent());
            evalMap.put("images", evaluation.getImages() != null ? evaluation.getImages() : "");
            evalMap.put("merchantReply", evaluation.getMerchantReply());
            evalMap.put("replyTime", evaluation.getReplyTime() != null ? evaluation.getReplyTime().format(formatter) : null);
            evalMap.put("createTime", evaluation.getCreateTime() != null ? evaluation.getCreateTime().format(formatter) : null);

            // 获取用户信息
            User user = userService.getById(evaluation.getUserId());
            if (user != null) {
                evalMap.put("username", user.getNickname() != null ? user.getNickname() : user.getUsername());
                evalMap.put("userAvatar", user.getAvatar() != null ? user.getAvatar() : "");
            } else {
                evalMap.put("username", "匿名用户");
                evalMap.put("userAvatar", "");
            }

            evaluationList.add(evalMap);
        }

        // 分页处理
        int start = (page - 1) * size;
        int end = Math.min(start + size, evaluationList.size());
        List<Map<String, Object>> pagedList = start < evaluationList.size() ? evaluationList.subList(start, end) : new ArrayList<>();

        Map<String, Object> result = new HashMap<>();
        result.put("list", pagedList);
        result.put("total", evaluationList.size());
        result.put("page", page);
        result.put("size", size);

        // 获取服务评分
        Double averageRating = evaluationService.getAverageRatingByServiceId(serviceId);
        result.put("rating", averageRating != null ? averageRating : 0.0);

        return Response.success(result);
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
     * 获取服务的评分分布
     * @param serviceId 服务ID
     * @return 评分分布（1-5星各有多少个）
     */
    @GetMapping("/service/{serviceId}/rating-distribution")
    public Response<Map<Integer, Integer>> getServiceRatingDistribution(@PathVariable Long serviceId) {
        return Response.success(evaluationService.getRatingDistributionByServiceId(serviceId));
    }

    /**
     * 获取商家的评分分布
     * @param merchantId 商家ID
     * @return 评分分布（1-5星各有多少个）
     */
    @GetMapping("/merchant/{merchantId}/rating-distribution")
    public Response<Map<Integer, Integer>> getMerchantRatingDistribution(@PathVariable Long merchantId) {
        return Response.success(evaluationService.getRatingDistributionByMerchantId(merchantId));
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

    /**
     * 获取用户的评价列表（包含订单评价和技能交换评价）
     * @param userId 用户ID
     * @return 评价列表
     */
    @GetMapping("/user/{userId}")
    public Response<Map<String, Object>> getUserEvaluations(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // 获取订单评价
        List<Evaluation> orderEvaluations = evaluationService.getByUserId(userId);
        List<Map<String, Object>> orderEvaluationList = new ArrayList<>();
        for (Evaluation evaluation : orderEvaluations) {
            Map<String, Object> evalMap = new HashMap<>();
            evalMap.put("id", evaluation.getId());
            evalMap.put("type", "order");
            evalMap.put("orderId", evaluation.getOrderId());
            evalMap.put("serviceId", evaluation.getServiceId());

            // 获取服务名称
            ServiceEntity service = serviceService.getById(evaluation.getServiceId());
            if (service != null) {
                evalMap.put("serviceTitle", service.getTitle());
            } else {
                evalMap.put("serviceTitle", "未知服务");
            }

            evalMap.put("rating", evaluation.getRating());
            evalMap.put("comment", evaluation.getContent());
            evalMap.put("merchantReply", evaluation.getMerchantReply());
            evalMap.put("replyTime", evaluation.getReplyTime() != null ? evaluation.getReplyTime().format(formatter) : null);
            evalMap.put("createTime", evaluation.getCreateTime() != null ? evaluation.getCreateTime().format(formatter) : null);
            orderEvaluationList.add(evalMap);
        }

        // 获取技能交换评价
        List<SkillExchangeEvaluation> skillEvaluations = skillExchangeEvaluationService.getByEvaluatorId(userId);
        List<Map<String, Object>> skillEvaluationList = new ArrayList<>();
        for (SkillExchangeEvaluation evaluation : skillEvaluations) {
            Map<String, Object> evalMap = new HashMap<>();
            evalMap.put("id", evaluation.getId());
            evalMap.put("type", "skill");
            evalMap.put("skillExchangeId", evaluation.getSkillExchangeId());
            evalMap.put("evaluatorId", evaluation.getEvaluatorId());
            evalMap.put("evaluateeId", evaluation.getEvaluateeId());

            // 获取技能交换标题
            SkillExchange skillExchange = skillExchangeService.getById(evaluation.getSkillExchangeId());
            if (skillExchange != null) {
                evalMap.put("skillTitle", skillExchange.getTitle());
            } else {
                evalMap.put("skillTitle", "未知技能");
            }

            // 获取被评价人名称
            User evaluatee = userService.getById(evaluation.getEvaluateeId());
            if (evaluatee != null) {
                evalMap.put("evaluateeName", evaluatee.getNickname() != null ? evaluatee.getNickname() : evaluatee.getUsername());
            } else {
                evalMap.put("evaluateeName", "未知用户");
            }

            evalMap.put("rating", evaluation.getRating());
            evalMap.put("comment", evaluation.getComment());
            evalMap.put("createTime", evaluation.getCreateTime() != null ? evaluation.getCreateTime().format(formatter) : null);
            skillEvaluationList.add(evalMap);
        }

        result.put("orderEvaluations", orderEvaluationList);
        result.put("skillEvaluations", skillEvaluationList);
        return Response.success(result);
    }

    /**
     * 获取所有评价列表（管理员使用）
     * @param page 页码
     * @param size 每页大小
     * @param rating 评分筛选（可选）
     * @return 评价列表
     */
    @GetMapping("/all")
    public Response<Map<String, Object>> getAllEvaluations(@RequestParam(defaultValue = "1") int page,
                                                          @RequestParam(defaultValue = "10") int size,
                                                          @RequestParam(required = false) Integer rating) {
        List<Evaluation> evaluations = evaluationService.list();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // 筛选
        List<Evaluation> filteredEvaluations = evaluations;
        if (rating != null) {
            filteredEvaluations = evaluations.stream()
                    .filter(evaluation -> evaluation.getRating() != null && evaluation.getRating().equals(rating))
                    .collect(Collectors.toList());
        }

        // 转换评价数据，添加用户名、服务名称、商家名称等
        List<Map<String, Object>> evaluationList = new ArrayList<>();
        for (Evaluation evaluation : filteredEvaluations) {
            Map<String, Object> evalMap = new HashMap<>();
            evalMap.put("id", evaluation.getId());
            evalMap.put("orderId", evaluation.getOrderId());
            evalMap.put("serviceId", evaluation.getServiceId());
            evalMap.put("userId", evaluation.getUserId());
            evalMap.put("score", evaluation.getRating());
            evalMap.put("content", evaluation.getContent());
            evalMap.put("images", evaluation.getImages() != null ? evaluation.getImages() : "");
            evalMap.put("merchantReply", evaluation.getMerchantReply());
            evalMap.put("replyTime", evaluation.getReplyTime() != null ? evaluation.getReplyTime().format(formatter) : null);
            evalMap.put("createTime", evaluation.getCreateTime() != null ? evaluation.getCreateTime().format(formatter) : null);

            // 获取用户信息
            User user = userService.getById(evaluation.getUserId());
            if (user != null) {
                evalMap.put("username", user.getNickname() != null ? user.getNickname() : user.getUsername());
            } else {
                evalMap.put("username", "匿名用户");
            }

            // 获取服务信息
            ServiceEntity service = serviceService.getById(evaluation.getServiceId());
            if (service != null) {
                evalMap.put("serviceName", service.getTitle());
                evalMap.put("merchantId", service.getMerchantId());
                
                // 获取商家信息（从Merchant表获取）
                Merchant merchant = merchantService.getById(service.getMerchantId());
                if (merchant != null) {
                    evalMap.put("merchantName", merchant.getMerchantName() != null ? merchant.getMerchantName() : "未知商家");
                } else {
                    evalMap.put("merchantName", "未知商家");
                }
            } else {
                evalMap.put("serviceName", "未知服务");
                evalMap.put("merchantName", "未知商家");
            }

            evaluationList.add(evalMap);
        }

        // 分页处理
        int start = (page - 1) * size;
        int end = Math.min(start + size, evaluationList.size());
        List<Map<String, Object>> pagedList = start < evaluationList.size() ? evaluationList.subList(start, end) : new ArrayList<>();

        Map<String, Object> result = new HashMap<>();
        result.put("list", pagedList);
        result.put("total", evaluationList.size());
        result.put("page", page);
        result.put("size", size);

        return Response.success(result);
    }

    /**
     * 删除评价（管理员使用）
     * @param id 评价ID
     * @return 是否删除成功
     */
    @DeleteMapping("/{id}")
    public Response<Boolean> deleteEvaluation(@PathVariable Long id) {
        boolean result = evaluationService.removeById(id);
        return Response.success(result);
    }
}