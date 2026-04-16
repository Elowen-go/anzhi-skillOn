package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.Evaluation;
import com.skillon.entity.Order;
import com.skillon.mapper.EvaluationMapper;
import com.skillon.service.EvaluationService;
import com.skillon.service.OrderService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.Collectors;

@Service
public class EvaluationServiceImpl extends ServiceImpl<EvaluationMapper, Evaluation> implements EvaluationService {

    @Resource
    private OrderService orderService;

    @Override
    public Evaluation getByOrderId(Long orderId) {
        return getOne(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getOrderId, orderId));
    }

    @Override
    public List<Evaluation> getByServiceId(Long serviceId) {
        return list(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getServiceId, serviceId));
    }

    @Override
    public List<Evaluation> getByUserId(Long userId) {
        return list(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getUserId, userId));
    }

    @Override
    public boolean createEvaluation(Evaluation evaluation) {
        evaluation.setCreateTime(LocalDateTime.now());
        evaluation.setUpdateTime(LocalDateTime.now());
        boolean result = save(evaluation);
        
        // 更新订单的评价状态
        if (result && evaluation.getOrderId() != null) {
            Order order = orderService.getById(evaluation.getOrderId());
            if (order != null) {
                order.setIsEvaluated(1);
                order.setUpdateTime(LocalDateTime.now());
                orderService.updateById(order);
            }
        }
        
        return result;
    }

    @Override
    public Double getAverageRatingByServiceId(Long serviceId) {
        List<Evaluation> evaluations = getByServiceId(serviceId);
        OptionalDouble average = evaluations.stream()
                .mapToInt(Evaluation::getRating)
                .average();
        return average.orElse(0.0);
    }
    
    @Override
    public List<Evaluation> getByMerchantId(Long merchantId) {
        return getBaseMapper().getByMerchantId(merchantId);
    }
    
    @Override
    public boolean replyToEvaluation(Long evaluationId, String reply) {
        Evaluation evaluation = getById(evaluationId);
        if (evaluation == null) {
            return false;
        }
        evaluation.setMerchantReply(reply);
        evaluation.setReplyTime(LocalDateTime.now());
        evaluation.setUpdateTime(LocalDateTime.now());
        return updateById(evaluation);
    }
    
    @Override
    public Double getAverageRatingByMerchantId(Long merchantId) {
        List<Evaluation> evaluations = getByMerchantId(merchantId);
        OptionalDouble average = evaluations.stream()
                .mapToInt(Evaluation::getRating)
                .average();
        return average.orElse(0.0);
    }
    
    @Override
    public List<Map<String, Object>> getEvaluationTrend(Long merchantId, String period) {
        List<Evaluation> evaluations = getByMerchantId(merchantId);
        Map<String, List<Evaluation>> groupedEvaluations = new HashMap<>();
        
        // 根据周期分组
        for (Evaluation evaluation : evaluations) {
            String key;
            if ("day".equals(period)) {
                key = evaluation.getCreateTime().toLocalDate().toString();
            } else if ("week".equals(period)) {
                int weekOfYear = evaluation.getCreateTime().getDayOfYear() / 7 + 1;
                key = evaluation.getCreateTime().getYear() + "-W" + weekOfYear;
            } else {
                key = evaluation.getCreateTime().getYear() + "-" + evaluation.getCreateTime().getMonthValue();
            }
            
            groupedEvaluations.computeIfAbsent(key, k -> new ArrayList<>()).add(evaluation);
        }
        
        // 转换为趋势数据
        return groupedEvaluations.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    Map<String, Object> trendData = new HashMap<>();
                    trendData.put("period", entry.getKey());
                    trendData.put("count", entry.getValue().size());
                    double avgRating = entry.getValue().stream()
                            .mapToInt(Evaluation::getRating)
                            .average()
                            .orElse(0.0);
                    trendData.put("averageRating", avgRating);
                    return trendData;
                })
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Map<String, Object>> getServiceEvaluationComparison(Long merchantId) {
        List<Evaluation> evaluations = getByMerchantId(merchantId);
        Map<Long, List<Evaluation>> serviceEvaluations = new HashMap<>();
        
        // 按服务分组
        for (Evaluation evaluation : evaluations) {
            serviceEvaluations.computeIfAbsent(evaluation.getServiceId(), k -> new ArrayList<>()).add(evaluation);
        }
        
        // 转换为对比数据
        return serviceEvaluations.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> serviceData = new HashMap<>();
                    serviceData.put("serviceId", entry.getKey());
                    serviceData.put("count", entry.getValue().size());
                    double avgRating = entry.getValue().stream()
                            .mapToInt(Evaluation::getRating)
                            .average()
                            .orElse(0.0);
                    serviceData.put("averageRating", avgRating);
                    return serviceData;
                })
                .collect(Collectors.toList());
    }
    
    @Override
    public List<String> getEvaluationKeywords(Long merchantId, int limit) {
        List<Evaluation> evaluations = getByMerchantId(merchantId);
        Map<String, Integer> keywordCount = new HashMap<>();
        
        // 简单的关键词提取（实际项目中可能需要更复杂的NLP处理）
        for (Evaluation evaluation : evaluations) {
            if (evaluation.getContent() != null) {
                String[] words = evaluation.getContent().split("\\s+");
                for (String word : words) {
                    if (word.length() > 1) { // 过滤单字
                        keywordCount.put(word, keywordCount.getOrDefault(word, 0) + 1);
                    }
                }
            }
        }
        
        // 按出现次数排序，返回前limit个
        return keywordCount.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
}
