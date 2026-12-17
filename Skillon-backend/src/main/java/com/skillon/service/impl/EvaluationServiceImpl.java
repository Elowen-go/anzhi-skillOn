package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.Evaluation;
import com.skillon.constant.OrderStatus;
import com.skillon.entity.Merchant;
import com.skillon.entity.Order;
import com.skillon.entity.ServiceEntity;
import com.skillon.mapper.EvaluationMapper;
import com.skillon.service.EvaluationService;
import com.skillon.service.MerchantService;
import com.skillon.service.OrderService;
import com.skillon.service.ServiceService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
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

    @Resource
    private ServiceService serviceService;

    @Resource
    private MerchantService merchantService;

    // 贝叶斯平均参数：C是全局平均评价，M是最小评价数
    private static final double GLOBAL_AVERAGE_RATING = 3.5; // 全局平均评分
    private static final int MINIMUM_REVIEWS = 5; // 最小评价数
    
    /**
     * 根据订单ID获取评价
     * @param orderId 订单ID
     * @return 评价实体或null
     */
    @Override
    public Evaluation getByOrderId(Long orderId) {
        return getOne(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getOrderId, orderId));
    }
    
    /**
     * 根据服务ID获取评价
     * @param serviceId 服务ID
     * @return 评价列表
     */
    @Override
    public List<Evaluation> getByServiceId(Long serviceId) {
        return list(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getServiceId, serviceId));
    }
    
    /**
     * 根据用户ID获取评价
     * @param userId 用户ID
     * @return 评价列表
     */
    @Override
    public List<Evaluation> getByUserId(Long userId) {
        return list(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getUserId, userId));
    }
    
    /**
     * 创建评价
     * @param evaluation 评价实体
     * @return 是否创建成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createEvaluation(Evaluation evaluation) {
        Order order = evaluation.getOrderId() == null ? null : orderService.getById(evaluation.getOrderId());
        if (order == null || order.getStatus() != OrderStatus.COMPLETED
                || !order.getUserId().equals(evaluation.getUserId())
                || !order.getServiceId().equals(evaluation.getServiceId())
                || Integer.valueOf(1).equals(order.getIsEvaluated())
                || getByOrderId(order.getId()) != null
                || evaluation.getRating() == null || evaluation.getRating() < 1 || evaluation.getRating() > 5) {
            return false;
        }
        evaluation.setCreateTime(LocalDateTime.now());
        evaluation.setUpdateTime(LocalDateTime.now());
        boolean result = save(evaluation);
        
        // 更新订单的评价状态
        if (result && evaluation.getOrderId() != null) {
            if (order != null) {
                order.setIsEvaluated(1);
                order.setUpdateTime(LocalDateTime.now());
                orderService.updateById(order);
            }
        }
        
        // 自动更新服务和商家评分
        if (result && evaluation.getServiceId() != null) {
            updateServiceRating(evaluation.getServiceId());
            updateMerchantRatingByServiceId(evaluation.getServiceId());
        }
        
        return result;
    }

    /**
     * 更新服务评分（使用贝叶斯平均）
     */
    private void updateServiceRating(Long serviceId) {
        ServiceEntity service = serviceService.getById(serviceId);
        if (service == null) return;
        
        List<Evaluation> evaluations = getByServiceId(serviceId);
        int totalReviews = evaluations.size();
        
        if (totalReviews == 0) {
            service.setRating(BigDecimal.ZERO);
            service.setRatingCount(0);
        } else {
            // 计算贝叶斯平均
            double averageRating = evaluations.stream()
                    .mapToInt(Evaluation::getRating)
                    .average()
                    .orElse(0.0);
            
            double bayesianRating = calculateBayesianAverage(averageRating, totalReviews);
            service.setRating(BigDecimal.valueOf(bayesianRating).setScale(2, RoundingMode.HALF_UP));
            service.setRatingCount(totalReviews);
        }
        
        service.setUpdateTime(LocalDateTime.now());
        serviceService.updateById(service);
    }

    /**
     * 更新商家评分（使用贝叶斯平均）
     */
    private void updateMerchantRatingByServiceId(Long serviceId) {
        ServiceEntity service = serviceService.getById(serviceId);
        if (service == null || service.getMerchantId() == null) return;
        updateMerchantRating(service.getMerchantId());
    }

    /**
     * 更新商家评分
     */
    private void updateMerchantRating(Long merchantId) {
        Merchant merchant = merchantService.getById(merchantId);
        if (merchant == null) return;
        
        List<Evaluation> evaluations = getByMerchantId(merchantId);
        int totalReviews = evaluations.size();
        
        if (totalReviews == 0) {
            merchant.setRating(BigDecimal.ZERO);
            merchant.setRatingCount(0);
        } else {
            double averageRating = evaluations.stream()
                    .mapToInt(Evaluation::getRating)
                    .average()
                    .orElse(0.0);
            
            double bayesianRating = calculateBayesianAverage(averageRating, totalReviews);
            merchant.setRating(BigDecimal.valueOf(bayesianRating).setScale(2, RoundingMode.HALF_UP));
            merchant.setRatingCount(totalReviews);
        }
        
        merchant.setUpdateTime(LocalDateTime.now());
        merchantService.updateById(merchant);
    }

    /**
     * 计算贝叶斯平均
     * 公式：(C * M + R * v) / (v + C)
     * 最终评分 = (全局平均评分 × 最小评价数 + 实际平均分 × 实际评价数)
     *          ÷ (最小评价数 + 实际评价数)
     * 其中：
     * - C: 全局平均评分
     * - M: 最小评价数
     * - R: 实际平均评分
     * - v: 实际评价数量
     */
    private double calculateBayesianAverage(double actualAverage, int actualCount) {
        if (actualCount == 0) return GLOBAL_AVERAGE_RATING;
        
        double numerator = (GLOBAL_AVERAGE_RATING * MINIMUM_REVIEWS) + (actualAverage * actualCount);
        double denominator = MINIMUM_REVIEWS + actualCount;
        
        return numerator / denominator;
    }
    
    /**
     * 根据服务ID获取平均评分
     * @param serviceId 服务ID
     * @return 平均评分
     */
    @Override
    public Double getAverageRatingByServiceId(Long serviceId) {
        ServiceEntity service = serviceService.getById(serviceId);
        if (service != null && service.getRating() != null) {
            return service.getRating().doubleValue();
        }
        
        // 如果没有缓存，计算一次并更新
        List<Evaluation> evaluations = getByServiceId(serviceId);
        OptionalDouble average = evaluations.stream()
                .mapToInt(Evaluation::getRating)
                .average();
        
        double rating = average.orElse(0.0);
        updateServiceRating(serviceId);
        return rating;
    }
    
    /**
     * 根据商户ID获取评价
     * @param merchantId 商户ID
     * @return 评价列表
     */
    @Override
    public List<Evaluation> getByMerchantId(Long merchantId) {
        return getBaseMapper().getByMerchantId(merchantId);
    }
    
    /**
     * 回复评价
     * @param evaluationId 评价ID
     * @param reply 回复内容
     * @return 是否回复成功
     */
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
    
    /**
     * 根据商户ID获取平均评分
     * @param merchantId 商户ID
     * @return 平均评分
     */
    @Override
    public Double getAverageRatingByMerchantId(Long merchantId) {
        Merchant merchant = merchantService.getById(merchantId);
        if (merchant != null && merchant.getRating() != null) {
            return merchant.getRating().doubleValue();
        }
        
        // 如果没有缓存，计算一次并更新
        List<Evaluation> evaluations = getByMerchantId(merchantId);
        OptionalDouble average = evaluations.stream()
                .mapToInt(Evaluation::getRating)
                .average();
        
        double rating = average.orElse(0.0);
        updateMerchantRating(merchantId);
        return rating;
    }
    
    /**
     * 获取商户评价趋势
     * @param merchantId 商户ID
     * @param period 时间周期（day、week、month）
     * @return 评价趋势列表
     */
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
    
    /**
     * 获取商户服务评价对比
     * @param merchantId 商户ID
     * @return 服务评价对比列表
     */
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
    
    /**
     * 获取商户评价关键词
     * @param merchantId 商户ID
     * @param limit 关键词数量限制
     * @return 评价关键词列表
     */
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
    
    /**
     * 获取服务评价评分分布
     * @param serviceId 服务ID
     * @return 评分分布
     */
    @Override
    public Map<Integer, Integer> getRatingDistributionByServiceId(Long serviceId) {
        List<Evaluation> evaluations = getByServiceId(serviceId);
        Map<Integer, Integer> distribution = new HashMap<>();
        
        for (int i = 1; i <= 5; i++) {
            distribution.put(i, 0);
        }
        
        for (Evaluation evaluation : evaluations) {
            int rating = evaluation.getRating();
            if (rating >= 1 && rating <= 5) {
                distribution.put(rating, distribution.get(rating) + 1);
            }
        }
        
        return distribution;
    }
    
    /**
     * 获取商户评价评分分布
     * @param merchantId 商户ID
     * @return 评分分布
     */
    @Override
    public Map<Integer, Integer> getRatingDistributionByMerchantId(Long merchantId) {
        List<Evaluation> evaluations = getByMerchantId(merchantId);
        Map<Integer, Integer> distribution = new HashMap<>();
        
        for (int i = 1; i <= 5; i++) {
            distribution.put(i, 0);
        }
        
        for (Evaluation evaluation : evaluations) {
            int rating = evaluation.getRating();
            if (rating >= 1 && rating <= 5) {
                distribution.put(rating, distribution.get(rating) + 1);
            }
        }
        
        return distribution;
    }
}
