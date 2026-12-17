package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.SkillExchange;
import com.skillon.entity.SkillExchangeApply;
import com.skillon.entity.Category;
import com.skillon.mapper.SkillExchangeApplyMapper;
import com.skillon.mapper.SkillExchangeMapper;
import com.skillon.entity.Message;
import com.skillon.service.CreditService;
import com.skillon.service.MessageService;
import com.skillon.service.SkillExchangeEvaluationService;
import com.skillon.service.SkillExchangeService;
import com.skillon.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.skillon.service.ViewCountService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class SkillExchangeServiceImpl extends ServiceImpl<SkillExchangeMapper, SkillExchange> implements SkillExchangeService {

    private final SkillExchangeApplyMapper skillExchangeApplyMapper;
    private final CreditService creditService;
    private final SkillExchangeEvaluationService skillExchangeEvaluationService;
    private final MessageService messageService;
    private final ViewCountService viewCountService;
    private final CategoryService categoryService;

    /**
     * 构造函数
     * @param skillExchangeApplyMapper 服务交换申请映射器
     * @param creditService 积分服务
     * @param skillExchangeEvaluationService 服务交换评价服务
     * @param messageService 消息服务
     * @param viewCountService 查看次数服务
     */
    public SkillExchangeServiceImpl(SkillExchangeApplyMapper skillExchangeApplyMapper, CreditService creditService, SkillExchangeEvaluationService skillExchangeEvaluationService, MessageService messageService, ViewCountService viewCountService, CategoryService categoryService) {
        this.skillExchangeApplyMapper = skillExchangeApplyMapper;
        this.creditService = creditService;
        this.skillExchangeEvaluationService = skillExchangeEvaluationService;
        this.messageService = messageService;
        this.viewCountService = viewCountService;
        this.categoryService = categoryService;
    }


    /**
     * 创建技能交换
     * @param skillExchange 技能交换信息
     * @return 创建的技能交换信息
     */
    @Override
    public SkillExchange createSkillExchange(SkillExchange skillExchange) {
        skillExchange.setStatus(1); // 已发布
        skillExchange.setViewCount(0);
        skillExchange.setApplyCount(0);
        save(skillExchange);
        return skillExchange;
    }

    @Override
    public List<SkillExchange> getSkillExchangesByUserId(Long userId) {
        return list(new LambdaQueryWrapper<SkillExchange>().eq(SkillExchange::getUserId, userId));
    }

    @Override
    public Page<SkillExchange> searchSkillExchanges(String keyword, Long categoryId, String city, String sort, int page, int size) {
        page = Math.max(page, 1);
        size = Math.min(Math.max(size, 1), 100);
        LambdaQueryWrapper<SkillExchange> queryWrapper = new LambdaQueryWrapper<SkillExchange>();
        
        // 只查询发布中的技能交换（status = 1）
        queryWrapper.eq(SkillExchange::getStatus, 1);
        
        // 然后添加搜索条件，使用 and() 包裹，避免 or() 破坏查询逻辑
        if (keyword != null && !keyword.isEmpty()) {
            List<String> keywords = java.util.Arrays.stream(keyword.split("[,，]"))
                    .map(String::trim)
                    .filter(value -> !value.isEmpty())
                    .distinct()
                    .toList();
            if (!keywords.isEmpty()) {
                queryWrapper.and(wrapper -> {
                    boolean first = true;
                    for (String value : keywords) {
                        if (!first) wrapper.or();
                        wrapper.like(SkillExchange::getTitle, value)
                                .or()
                                .like(SkillExchange::getDescription, value)
                                .or()
                                .like(SkillExchange::getICan, value)
                                .or()
                                .like(SkillExchange::getIWant, value)
                                .or()
                                .like(SkillExchange::getTags, value);
                        first = false;
                    }
                });
            }
        }
        
        // 添加分类条件
        if (categoryId != null) {
            queryWrapper.in(SkillExchange::getCategoryId, getCategoryAndChildrenIds(categoryId));
        }
        
        // 添加城市条件
        if (city != null && !city.isEmpty()) {
            queryWrapper.eq(SkillExchange::getCity, city);
        }
        
        switch (sort == null ? "latest" : sort) {
            case "views" -> queryWrapper.orderByDesc(SkillExchange::getViewCount)
                    .orderByDesc(SkillExchange::getCreateTime);
            case "applications" -> queryWrapper.orderByDesc(SkillExchange::getApplyCount)
                    .orderByDesc(SkillExchange::getCreateTime);
            default -> queryWrapper.orderByDesc(SkillExchange::getCreateTime)
                    .orderByDesc(SkillExchange::getApplyCount);
        }
                
        // PaginationInnerInterceptor applies LIMIT/OFFSET and fills the total count.
        return page(new Page<>(page, size), queryWrapper);
    }
    
    /**
     * 获取城市下的所有发布中的技能交换
     * @param city 城市名称
     * @return 发�能交换实体列表
     */
    @Override
    public List<SkillExchange> getSkillExchangesByCity(String city) {
        return list(new LambdaQueryWrapper<SkillExchange>()
                .eq(SkillExchange::getCity, city)
                .eq(SkillExchange::getStatus, 1));
    }
    
    /**
     * 申请技能交换
     * @param skillExchangeId 技能交换ID
     * @param applicantId 申请人ID
     * @param applyDescription 申请描述
     * @return 申请后的技能交换实体或null
     */
    @Override
    public SkillExchange applySkillExchange(Long skillExchangeId, Long applicantId, String applyDescription) {
        SkillExchange target = getById(skillExchangeId);
        if (target == null || target.getStatus() != 1 || applicantId == null || applicantId.equals(target.getUserId())) {
            return null;
        }
        // 检查是否已经申请过
        SkillExchangeApply existingApply = skillExchangeApplyMapper.selectOne(
                new LambdaQueryWrapper<SkillExchangeApply>()
                        .eq(SkillExchangeApply::getSkillExchangeId, skillExchangeId)
                        .eq(SkillExchangeApply::getApplicantId, applicantId)
        );
        if (existingApply != null) {
            return null;
        }

        // 检查申请次数是否达到上限
        long applyCount = skillExchangeApplyMapper.selectCount(
                new LambdaQueryWrapper<SkillExchangeApply>()
                        .eq(SkillExchangeApply::getSkillExchangeId, skillExchangeId)
        );
        if (applyCount >= 10) {
            return null; // 达到申请上限
        }

        // 创建申请
        SkillExchangeApply apply = new SkillExchangeApply();
        apply.setSkillExchangeId(skillExchangeId);
        apply.setApplicantId(applicantId);
        apply.setApplyDescription(applyDescription);
        apply.setStatus(0); // 待处理
        skillExchangeApplyMapper.insert(apply);

        // 更新申请次数
        SkillExchange skillExchange = target;
        skillExchange.setApplyCount((skillExchange.getApplyCount() == null ? 0 : skillExchange.getApplyCount()) + 1);
        updateById(skillExchange);

        // 发送通知给技能交换发布者
        messageService.sendSystemMessage(
                skillExchange.getUserId(),
                "您的技能交换 \"" + skillExchange.getTitle() + "\" 收到了新的申请，请及时处理。",
                3 // 技能交换类型
        );

        return skillExchange;
    }
    
    /**
     * 撤回技能交换申请
     * @param applicationId 申请ID
     * @return 是否成功撤回申请
     */
    @Override
    @Transactional
    public boolean withdrawApplication(Long applicationId) {
        SkillExchangeApply apply = skillExchangeApplyMapper.selectById(applicationId);
        if (apply == null || apply.getStatus() != 0) {
            return false; // 申请不存在或状态不是待处理
        }

        // 更新申请状态
        apply.setStatus(3); // 已撤回
        skillExchangeApplyMapper.updateById(apply);

        // 更新技能交换的申请次数
        SkillExchange skillExchange = getById(apply.getSkillExchangeId());
        if (skillExchange != null) {
            int currentApplyCount = skillExchange.getApplyCount() == null ? 0 : skillExchange.getApplyCount();
            skillExchange.setApplyCount(Math.max(0, currentApplyCount - 1));
            updateById(skillExchange);
        }

        return true;
    }
    
    /**
     * 获取技能交换的所有申请
     * @param skillExchangeId 技能交换ID
     * @return 申请实体列表
     */
    @Override
    public List<SkillExchangeApply> getApplicationsBySkillExchangeId(Long skillExchangeId) {
        return skillExchangeApplyMapper.selectList(
                new LambdaQueryWrapper<SkillExchangeApply>()
                        .eq(SkillExchangeApply::getSkillExchangeId, skillExchangeId)
        );
    }

    @Override
    public List<String> getAvailableCities() {
        return list(new LambdaQueryWrapper<SkillExchange>()
                .select(SkillExchange::getCity)
                .eq(SkillExchange::getStatus, 1)
                .isNotNull(SkillExchange::getCity)
                .ne(SkillExchange::getCity, "")
                .groupBy(SkillExchange::getCity)
                .orderByAsc(SkillExchange::getCity))
                .stream()
                .map(SkillExchange::getCity)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .distinct()
                .toList();
    }

    private List<Long> getCategoryAndChildrenIds(Long categoryId) {
        Set<Long> result = new HashSet<>();
        result.add(categoryId);
        collectChildCategoryIds(categoryId, categoryService.list(), result);
        return new ArrayList<>(result);
    }

    private void collectChildCategoryIds(Long parentId, List<Category> categories, Set<Long> result) {
        for (Category category : categories) {
            if (category.getParentId() != null
                    && category.getParentId().equals(parentId)
                    && result.add(category.getId())) {
                collectChildCategoryIds(category.getId(), categories, result);
            }
        }
    }

    @Override
    public SkillExchangeApply getApplicationById(Long applicationId) {
        return skillExchangeApplyMapper.selectById(applicationId);
    }
    
    /**
     * 接受技能交换申请
     * @param applicationId 申请ID
     * @return 是否成功接受申请
     */
    @Override
    @Transactional
    public boolean acceptApplication(Long applicationId) {
        SkillExchangeApply apply = skillExchangeApplyMapper.selectById(applicationId);
        if (apply == null || apply.getStatus() != 0) {
            return false;
        }

        // 获取技能交换ID
        Long skillExchangeId = apply.getSkillExchangeId();
        SkillExchange target = getById(skillExchangeId);
        if (target == null || target.getStatus() != 1) return false;

        // 1. 接受当前申请
        apply.setStatus(1); // 已接受
        skillExchangeApplyMapper.updateById(apply);

        // 2. 拒绝其他所有针对同一个技能交换的申请
        List<SkillExchangeApply> otherApplications = skillExchangeApplyMapper.selectList(
                new LambdaQueryWrapper<SkillExchangeApply>()
                        .eq(SkillExchangeApply::getSkillExchangeId, skillExchangeId)
                        .ne(SkillExchangeApply::getId, applicationId)
                        .eq(SkillExchangeApply::getStatus, 0) // 只处理待处理状态的申请
        );
        
        for (SkillExchangeApply otherApply : otherApplications) {
            otherApply.setStatus(2); // 已拒绝
            skillExchangeApplyMapper.updateById(otherApply);
        }

        // 3. 更新技能交换状态
        SkillExchange skillExchange = getById(skillExchangeId);
        if (skillExchange != null) {
            if (skillExchange.getStatus() != 1) return false;
            skillExchange.setStatus(2); // 进行中
            updateById(skillExchange);
        }

        // 发送通知给申请者
        messageService.sendSystemMessage(
                apply.getApplicantId(),
                "您对技能交换 \"" + skillExchange.getTitle() + "\" 的申请已被接受，请开始进行技能交换。",
                3 // 技能交换类型
        );

        // 发送通知给其他被拒绝的申请者
        for (SkillExchangeApply otherApply : otherApplications) {
            messageService.sendSystemMessage(
                    otherApply.getApplicantId(),
                    "您对技能交换 \"" + skillExchange.getTitle() + "\" 的申请已被拒绝。",
                    3 // 技能交换类型
            );
        }

        return true;
    }
    
    /**
     * 拒绝技能交换申请
     * @param applicationId 申请ID
     * @return 是否成功拒绝申请
     */
    @Override
    @Transactional
    public boolean rejectApplication(Long applicationId) {
        SkillExchangeApply apply = skillExchangeApplyMapper.selectById(applicationId);
        if (apply == null || apply.getStatus() != 0) {
            return false;
        }

        SkillExchange target = getById(apply.getSkillExchangeId());
        if (target == null || target.getStatus() != 1) return false;
        apply.setStatus(2); // 已拒绝
        skillExchangeApplyMapper.updateById(apply);

        // 获取技能交换信息
        SkillExchange skillExchange = getById(apply.getSkillExchangeId());
        if (skillExchange == null || skillExchange.getStatus() != 1) return false;

        // 发送通知给申请者
        messageService.sendSystemMessage(
                apply.getApplicantId(),
                "您对技能交换 \"" + skillExchange.getTitle() + "\" 的申请已被拒绝。",
                3 // 技能交换类型
        );

        return true;
    }
    
    /**
     * 更新技能交换信息
     * @param skillExchange 技能交换实体
     * @return 更新后的技能交换实体或null
     */
    @Override
    public SkillExchange updateSkillExchange(SkillExchange skillExchange) {
        updateById(skillExchange);
        return getById(skillExchange.getId());
    }
    
    /**
     * 删除技能交换
     * @param skillExchangeId 技能交换ID
     * @return 是否成功删除技能交换
     */
    @Override
    public boolean deleteSkillExchange(Long skillExchangeId) {
        viewCountService.clearSkillExchangeViewCount(skillExchangeId);
        return removeById(skillExchangeId);
    }
    
    /**
     * 获取用户的所有技能交换申请
     * @param applicantId 申请人ID
     * @return 申请实体列表
     */
    @Override
    public List<SkillExchangeApply> getApplicationsByApplicantId(Long applicantId) {
        return skillExchangeApplyMapper.selectList(
                new LambdaQueryWrapper<SkillExchangeApply>()
                        .eq(SkillExchangeApply::getApplicantId, applicantId)
        );
    }
    
    /**
     * 为用户查找 AI 智能匹配技能
     * @param userId 用户ID
     * @param userSkills 用户技能（逗号分隔）
     * @param userCity 用户城市
     * @return 匹配技能实体列表
     */
    @Override
    public List<SkillExchange> matchSkillExchanges(Long userId, String userSkills, String userCity) {
        // 获取所有发布中的技能交换
        List<SkillExchange> skillExchanges = list(new LambdaQueryWrapper<SkillExchange>()
                .eq(SkillExchange::getStatus, 1)
                .ne(SkillExchange::getUserId, userId) // 排除自己发布的
        );
        
        // 简单的技能匹配逻辑
        // 实际项目中可以使用更复杂的算法
        return skillExchanges.stream()
                .filter(skillExchange -> {
                    // 检查用户技能是否匹配技能交换的需求
                    boolean skillMatch = false;
                    if (userSkills != null && skillExchange.getIWant() != null) {
                        String[] userSkillArray = userSkills.split(",");
                        String[] wantSkillArray = skillExchange.getIWant().split(",");
                        
                        for (String userSkill : userSkillArray) {
                            for (String wantSkill : wantSkillArray) {
                                if (userSkill.trim().equalsIgnoreCase(wantSkill.trim())) {
                                    skillMatch = true;
                                    break;
                                }
                            }
                            if (skillMatch) break;
                        }
                    }
                    return skillMatch;
                })
                .sorted((s1, s2) -> {
                    // 排序：同城优先，然后按创建时间倒序
                    int cityMatch1 = s1.getCity() != null && s1.getCity().equals(userCity) ? 1 : 0;
                    int cityMatch2 = s2.getCity() != null && s2.getCity().equals(userCity) ? 1 : 0;
                    
                    if (cityMatch1 != cityMatch2) {
                        return cityMatch2 - cityMatch1;
                    } else {
                        return s2.getCreateTime().compareTo(s1.getCreateTime());
                    }
                })
                .limit(10) // 最多返回10个匹配结果
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 完成技能交换
     * @param skillExchangeId 技能交换ID
     * @param userId 完成用户ID
     * @return 是否成功完成技能交换
     */
    @Override
    @Transactional
    public boolean completeSkillExchange(Long skillExchangeId, Long userId) {
        SkillExchange skillExchange = getById(skillExchangeId);
        if (skillExchange == null || skillExchange.getStatus() != 2) {
            return false; // 技能交换不存在或状态不是进行中
        }
        
        // 检查用户是否是技能交换的发布者或已接受的申请者
        boolean isInitiator = skillExchange.getUserId().equals(userId);
        boolean isApplicant = false;
        
        // 检查是否是已接受的申请者
        List<SkillExchangeApply> applications = skillExchangeApplyMapper.selectList(
                new LambdaQueryWrapper<SkillExchangeApply>()
                        .eq(SkillExchangeApply::getSkillExchangeId, skillExchangeId)
                        .eq(SkillExchangeApply::getStatus, 1) // 已接受
        );
        
        for (SkillExchangeApply apply : applications) {
            if (apply.getApplicantId().equals(userId)) {
                isApplicant = true;
                break;
            }
        }
        
        if (!isInitiator && !isApplicant) {
            return false; // 不是相关用户
        }
        
        // 更新完成状态
        if (isInitiator) {
            skillExchange.setInitiatorCompleted(true);
        } else if (isApplicant) {
            skillExchange.setApplicantCompleted(true);
        }
        
        // 检查双方是否都已完成
        if (Boolean.TRUE.equals(skillExchange.getInitiatorCompleted()) && 
            Boolean.TRUE.equals(skillExchange.getApplicantCompleted())) {
            // 双方都已完成，更新技能交换状态为已完成
            skillExchange.setStatus(3); // 已完成
            
            // 计算并发放积分
            Long initiatorId = skillExchange.getUserId();
            Long applicantId = null;
            
            // 获取已接受的申请者ID
            for (SkillExchangeApply apply : applications) {
                if (apply.getStatus() == 1) { // 已接受
                    applicantId = apply.getApplicantId();
                    break;
                }
            }
            
            if (applicantId != null) {
                // 为发布者和申请者都发放积分
                creditService.addCredit(initiatorId, 1, 10, "技能交换完成");
                creditService.addCredit(applicantId, 1, 10, "技能交换完成");
                
                // 发送通知给双方
                messageService.sendSystemMessage(
                        initiatorId,
                        "技能交换 \"" + skillExchange.getTitle() + "\" 已完成，请及时评价。",
                        3 // 技能交换类型
                );
                messageService.sendSystemMessage(
                        applicantId,
                        "技能交换 \"" + skillExchange.getTitle() + "\" 已完成，请及时评价。",
                        3 // 技能交换类型
                );
            }
        }
        
        updateById(skillExchange);
        
        return true;
    }
    
    /**
     * 评价技能交换
     * @param skillExchangeId 技能交换ID
     * @param evaluatorId 评价人ID
     * @param evaluateeId 被评价人ID
     * @param rating 评价评分（1-5）
     * @param comment 评价评论
     * @return 是否成功评价技能交换
     */
    @Override
    @Transactional
    public boolean evaluateSkillExchange(Long skillExchangeId, Long evaluatorId, Long evaluateeId, Integer rating, String comment) {
        // 检查技能交换是否存在且状态为已完成
        SkillExchange skillExchange = getById(skillExchangeId);
        if (skillExchange == null || skillExchange.getStatus() != 3) {
            return false;
        }

        if (evaluatorId == null || evaluateeId == null || rating == null || rating < 1 || rating > 5) {
            return false;
        }

        List<SkillExchangeApply> acceptedApplications = skillExchangeApplyMapper.selectList(
                new LambdaQueryWrapper<SkillExchangeApply>()
                        .eq(SkillExchangeApply::getSkillExchangeId, skillExchangeId)
                        .eq(SkillExchangeApply::getStatus, 1)
        );
        Long acceptedApplicantId = acceptedApplications.stream()
                .map(SkillExchangeApply::getApplicantId)
                .filter(java.util.Objects::nonNull)
                .findFirst()
                .orElse(null);
        boolean evaluatorIsInitiator = evaluatorId.equals(skillExchange.getUserId());
        boolean evaluatorIsApplicant = evaluatorId.equals(acceptedApplicantId);
        if ((!evaluatorIsInitiator && !evaluatorIsApplicant)
                || evaluatorId.equals(evaluateeId)
                || (evaluatorIsInitiator && !evaluateeId.equals(acceptedApplicantId))
                || (evaluatorIsApplicant && !evaluateeId.equals(skillExchange.getUserId()))) {
            return false;
        }
        
        // 检查是否已经评价过
        if (skillExchangeEvaluationService.hasEvaluated(skillExchangeId, evaluatorId)) {
            return false;
        }
        
        // 创建评价
        skillExchangeEvaluationService.createEvaluation(skillExchangeId, evaluatorId, evaluateeId, rating, comment);
        
        // 更新评价状态
        if (evaluatorId.equals(skillExchange.getUserId())) {
            // 发起者评价
            skillExchange.setInitiatorEvaluated(true);
        } else {
            // 申请者评价
            skillExchange.setApplicantEvaluated(true);
        }
        updateById(skillExchange);
        
        // 检查双方是否都已评价
        long evaluationCount = skillExchangeEvaluationService.count(
                new LambdaQueryWrapper<com.skillon.entity.SkillExchangeEvaluation>()
                        .eq(com.skillon.entity.SkillExchangeEvaluation::getSkillExchangeId, skillExchangeId)
        );
        
        // 如果双方都已评价，添加积分
        if (evaluationCount == 2) {
            // 获取双方的评价
            List<com.skillon.entity.SkillExchangeEvaluation> evaluations = skillExchangeEvaluationService.list(
                    new LambdaQueryWrapper<com.skillon.entity.SkillExchangeEvaluation>()
                            .eq(com.skillon.entity.SkillExchangeEvaluation::getSkillExchangeId, skillExchangeId)
            );
            
            if (evaluations.size() == 2) {
                Integer rating1 = evaluations.get(0).getRating();
                Integer rating2 = evaluations.get(1).getRating();
                Long userId1 = evaluations.get(0).getEvaluatorId();
                Long userId2 = evaluations.get(1).getEvaluatorId();
                
                // 添加积分
                creditService.addSkillExchangeCredit(userId1, userId2, rating1, rating2);
                
                // 更新主状态为已评价
                skillExchange.setStatus(4); // 已评价
                // 更新评价状态
                skillExchange.setInitiatorEvaluated(true);
                skillExchange.setApplicantEvaluated(true);
                skillExchange.setEvaluationStatus(1); // 已评价
                updateById(skillExchange);
            }
        }
        
        return true;
    }
    
    /**
     * 检查用户是否已经评价过技能交换
     * @param skillExchangeId 技能交换ID
     * @param userId 用户ID
     * @return 是否已经评价过
     */
    @Override
    public boolean hasEvaluated(Long skillExchangeId, Long userId) {
        // 检查用户是否已经评价过
        long count = skillExchangeEvaluationService.count(
                new LambdaQueryWrapper<com.skillon.entity.SkillExchangeEvaluation>()
                        .eq(com.skillon.entity.SkillExchangeEvaluation::getSkillExchangeId, skillExchangeId)
                        .eq(com.skillon.entity.SkillExchangeEvaluation::getEvaluatorId, userId)
        );
        return count > 0;
    }
    
    /**
     * 增加技能交换查看次数
     * @param skillExchangeId 技能交换ID
     * @return 是否成功增加查看次数
     */
    @Override
    public boolean incrementViewCount(Long skillExchangeId) {
        viewCountService.incrementSkillExchangeViewCount(skillExchangeId);
        return true;
    }
    
    /**
     * 管理员获取所有技能交换
     * @param keyword 搜索关键词（标题或描述）
     * @param status 状态（null表示所有状态）
     * @param page 页码
     * @param size 每页数量
     * @return 分页结果
     */
    @Override
    public Page<SkillExchange> adminGetAllSkillExchanges(String keyword, Integer status, int page, int size) {
        LambdaQueryWrapper<SkillExchange> queryWrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.like(SkillExchange::getTitle, keyword).or()
                    .like(SkillExchange::getDescription, keyword);
        }
        if (status != null) {
            queryWrapper.eq(SkillExchange::getStatus, status);
        }
        queryWrapper.orderByDesc(SkillExchange::getCreateTime);
        return page(new Page<>(page, size), queryWrapper);
    }
    
    /**
     * 管理员获取所有技能交换申请
     * @param keyword 搜索关键词（申请描述）
     * @param status 状态（null表示所有状态）
     * @param page 页码
     * @param size 每页数量
     * @return 分页结果
     */
    @Override
    public Page<SkillExchangeApply> adminGetAllApplications(String keyword, Integer status, int page, int size) {
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SkillExchangeApply> queryWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.like(SkillExchangeApply::getApplyDescription, keyword);
        }
        if (status != null) {
            queryWrapper.eq(SkillExchangeApply::getStatus, status);
        }
        queryWrapper.orderByDesc(SkillExchangeApply::getCreateTime);
        
        // 使用SkillExchangeApplyMapper来分页查询
        return skillExchangeApplyMapper.selectPage(new Page<>(page, size), queryWrapper);
    }
    
    /**
     * 管理员删除技能交换
     * @param skillExchangeId 技能交换ID
     * @return 是否成功删除技能交换
     */
    @Override
    public boolean adminDeleteSkillExchange(Long skillExchangeId) {
        viewCountService.clearSkillExchangeViewCount(skillExchangeId);
        return removeById(skillExchangeId);
    }
    
    /**
     * 管理员更新技能交换状态
     * @param skillExchangeId 技能交换ID
     * @param status 新状态
     * @return 是否成功更新状态
     */
    @Override
    public boolean adminUpdateSkillExchangeStatus(Long skillExchangeId, Integer status) {
        SkillExchange skillExchange = getById(skillExchangeId);
        if (skillExchange == null || status == null || status < 1 || status > 4) {
            return false;
        }
        skillExchange.setStatus(status);
        return updateById(skillExchange);
    }
}
