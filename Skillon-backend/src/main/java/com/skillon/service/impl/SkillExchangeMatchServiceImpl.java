package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.skillon.entity.Category;
import com.skillon.entity.SkillExchange;
import com.skillon.entity.User;
import com.skillon.entity.dto.SkillExchangeDTO;
import com.skillon.entity.dto.SkillExchangeMatchDTO;
import com.skillon.service.CategoryService;
import com.skillon.service.SkillExchangeMatchService;
import com.skillon.service.SkillExchangeService;
import com.skillon.service.UserService;
import com.skillon.utils.TextSimilarityUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
public class SkillExchangeMatchServiceImpl implements SkillExchangeMatchService {

    private final SkillExchangeService skillExchangeService;
    private final UserService userService;
    private final CategoryService categoryService;

    public SkillExchangeMatchServiceImpl(SkillExchangeService skillExchangeService, UserService userService, CategoryService categoryService) {
        this.skillExchangeService = skillExchangeService;
        this.userService = userService;
        this.categoryService = categoryService;
    }
    
    /**
     * 为用户查找 AI 智能匹配技能
     * @param userId 用户ID
     * @param limit 匹配数量限制
     * @return 匹配技能实体列表
     */
    @Override
    public List<SkillExchangeMatchDTO> findMatchesForUser(Long userId, int limit) {
        log.info("开始为用户[{}] 查找 AI 智能匹配技能，限制: {}", userId, limit);
        
        long startTime = System.currentTimeMillis();
        
        List<SkillExchange> userSkillExchanges = skillExchangeService.list(
            new QueryWrapper<SkillExchange>()
                .eq("user_id", userId)
                .eq("status", 1)
        );

        if (userSkillExchanges.isEmpty()) {
            log.info("用户[{}] 没有发布技能，返回空列表", userId);
            return new ArrayList<>();
        }

        // Keep the strongest source-skill pair for each candidate skill, not each user.
        java.util.Map<Long, SkillExchangeMatchDTO> matchMap = new java.util.HashMap<>();
        for (SkillExchange target : userSkillExchanges) {
            List<SkillExchangeMatchDTO> matches = findMatchesForSkillExchange(target.getId(), Integer.MAX_VALUE);
            for (SkillExchangeMatchDTO match : matches) {
                match.setSourceSkillExchangeId(target.getId());
                match.setSourceSkillTitle(target.getTitle());
                match.setSourceICan(target.getICan());
                match.setSourceIWant(target.getIWant());
                Long candidateSkillId = match.getSkillExchange().getId();
                if (!matchMap.containsKey(candidateSkillId) ||
                    match.getMatchScore() > matchMap.get(candidateSkillId).getMatchScore()) {
                    matchMap.put(candidateSkillId, match);
                }
            }
        }

        List<SkillExchangeMatchDTO> allMatches = new ArrayList<>(matchMap.values());
        sortMatches(allMatches);
        
        List<SkillExchangeMatchDTO> result = allMatches.stream()
            .limit(limit)
            .toList();
        
        long endTime = System.currentTimeMillis();
        log.info("用户[{}] AI智能匹配完成 - 找到 {} 个推荐，耗时: {}ms", userId, result.size(), (endTime - startTime));
        
        return result;
    }
    
    /**
     * 为服务交换查找 AI 智能匹配技能
     * @param skillExchangeId 服务交换ID
     * @param limit 匹配数量限制
     * @return 匹配技能实体列表
     */
    @Override
    public List<SkillExchangeMatchDTO> findMatchesForSkillExchange(Long skillExchangeId, int limit) {
        SkillExchange target = skillExchangeService.getById(skillExchangeId);
        if (target == null || target.getStatus() != 1) {
            return new ArrayList<>();
        }

        QueryWrapper<SkillExchange> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
            .ne("id", skillExchangeId)
            .ne("user_id", target.getUserId());

        List<SkillExchange> candidates = skillExchangeService.list(queryWrapper);
        List<SkillExchangeMatchDTO> matches = new ArrayList<>();

        for (SkillExchange candidate : candidates) {
            SkillExchangeMatchDTO match = calculateMatch(target, candidate);
            if (match.getMatchScore() > 0.1) {
                matches.add(match);
            }
        }

        sortMatches(matches);
        return matches.stream()
            .limit(limit)
            .toList();
    }
    
    /**
     * 计算服务交换匹配分数
     * @param target 目标服务交换
     * @param candidate 候选服务交换
     * @return 匹配分数
     */
    private SkillExchangeMatchDTO calculateMatch(SkillExchange target, SkillExchange candidate) {
        SkillExchangeMatchDTO match = new SkillExchangeMatchDTO();
        SkillExchangeDTO dto = new SkillExchangeDTO(candidate);
        
        // 补充用户信息
        if (candidate.getUserId() != null) {
            User user = userService.getById(candidate.getUserId());
            if (user != null) {
                dto.setUsername(user.getUsername());
                dto.setUserAvatar(user.getAvatar() != null ? user.getAvatar() : "/images/placeholder.svg");
                dto.setUserNickname(user.getNickname());
            }
        }
        
        // 补充分类信息
        if (candidate.getCategoryId() != null) {
            Category category = categoryService.getById(candidate.getCategoryId());
            if (category != null) {
                dto.setCategoryName(category.getName());
            }
        }
        
        match.setSkillExchange(dto);

        double score = 0.0;
        double wantToProvide = TextSimilarityUtil.calculateCosineSimilarity(target.getIWant(), candidate.getICan());
        double provideToWant = TextSimilarityUtil.calculateCosineSimilarity(target.getICan(), candidate.getIWant());
        double skillMatch = (wantToProvide + provideToWant) / 2;
        if (skillMatch > 0) {
            score += skillMatch * 0.8;
            match.setSkillMatch(true);
            match.setSkillMatchReason(generateSkillMatchReason(skillMatch, wantToProvide, provideToWant));
        }

        boolean cityMatch = target.getCity() != null && target.getCity().equals(candidate.getCity());
        if (cityMatch) {
            score += 0.04;
            match.setLocationMatch(true);
            match.setLocationMatchReason("同城市: " + target.getCity());
        }

        boolean categoryMatch = target.getCategoryId() != null && target.getCategoryId().equals(candidate.getCategoryId());
        if (categoryMatch) {
            score += 0.04;
            match.setCategoryMatch(true);
            match.setCategoryMatchReason("同类技能");
        }

        double tagMatch = calculateTagMatchScore(target, candidate);
        if (tagMatch > 0) {
            score += tagMatch * 0.12;
        }

        match.setMatchScore(Math.min(1.0, score));
        match.setMatchReason(generateOverallReason(match, score));

        return match;
    }
    
    /**
     * 计算服务交换标签匹配分数
     * @param target 目标服务交换
     * @param candidate 候选服务交换
     * @return 标签匹配分数
     */
    private double calculateTagMatchScore(SkillExchange target, SkillExchange candidate) {
        if (target.getTags() == null || candidate.getTags() == null) {
            return 0.0;
        }
        return TextSimilarityUtil.calculateJaccardSimilarity(target.getTags(), candidate.getTags());
    }
    
    /**
     * 生成服务交换技能匹配描述
     * @param score 值能匹配分数
     * @return 匹配描述
     */
    private String generateSkillMatchReason(double score, double wantToProvide, double provideToWant) {
        if (score >= 0.6) return "双方技能需求高度互补";
        if (wantToProvide > 0 && provideToWant > 0) return "双方技能方向可以互补";
        if (wantToProvide > 0) return "对方能提供你想学习的技能";
        if (provideToWant > 0) return "对方想学习你能提供的技能";
        return "技能方向有一定关联";
    }
    
    /**
     * 生成服务交换整体匹配描述
     * @param match 匹配实体
     * @param score 匹配分数
     * @return 整体匹配描述
     */
    private String generateOverallReason(SkillExchangeMatchDTO match, double score) {
        List<String> reasons = new ArrayList<>();

        if (match.isSkillMatch() && match.getSkillMatchReason() != null) {
            reasons.add(match.getSkillMatchReason());
        }
        if (match.isLocationMatch() && match.getLocationMatchReason() != null) {
            reasons.add(match.getLocationMatchReason());
        }
        if (match.isCategoryMatch() && match.getCategoryMatchReason() != null) {
            reasons.add(match.getCategoryMatchReason());
        }

        if (reasons.isEmpty()) {
            return "推荐给你";
        }
        return String.join("，", reasons);
    }

    private void sortMatches(List<SkillExchangeMatchDTO> matches) {
        matches.sort(Comparator.comparingDouble(SkillExchangeMatchDTO::getMatchScore).reversed()
            .thenComparing(match -> match.getSkillExchange().getId()));
    }
}
