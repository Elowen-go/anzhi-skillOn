package com.skillon.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.skillon.entity.Category;
import com.skillon.entity.Response;
import com.skillon.entity.SkillExchange;
import com.skillon.entity.SkillExchangeApply;
import com.skillon.entity.User;
import com.skillon.entity.dto.SkillExchangeDTO;
import com.skillon.service.CategoryService;
import com.skillon.service.SkillExchangeService;
import com.skillon.service.UserService;
import com.skillon.annotation.RateLimit;
import com.skillon.service.ViewCountService;
import com.skillon.utils.RankUtil;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;


/**
 * 技能交换控制器
 */
@RestController
@RequestMapping("/skill-exchange")
public class SkillExchangeController {

    private final SkillExchangeService skillExchangeService;
    private final UserService userService;
    private final CategoryService categoryService;
    private final ViewCountService viewCountService;
    private final RankUtil rankUtil;

    public SkillExchangeController(SkillExchangeService skillExchangeService, UserService userService, CategoryService categoryService, ViewCountService viewCountService, RankUtil rankUtil) {
        this.skillExchangeService = skillExchangeService;
        this.userService = userService;
        this.categoryService = categoryService;
        this.viewCountService = viewCountService;
        this.rankUtil = rankUtil;
    }

    /**
     * 创建技能交换
     * @param skillExchange 技能交换信息
     * @return 创建的技能交换信息
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public Response<SkillExchange> createSkillExchange(@RequestBody SkillExchange skillExchange, @AuthenticationPrincipal User user) {
        // 从认证信息中获取用户ID
        skillExchange.setId(null);
        skillExchange.setUserId(user.getId());
        SkillExchange created = skillExchangeService.createSkillExchange(skillExchange);
        return Response.success(created);
    }


    /**
     * 获取用户创建的技能交换
     * @param userId 用户ID
     * @return 用户创建的技能交换列表
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("isAuthenticated()")
    public Response<List<SkillExchange>> getSkillExchangesByUserId(@PathVariable Long userId,
                                                                  @AuthenticationPrincipal User user) {
        if (user == null || (!user.getId().equals(userId) && !isAdmin(user))) {
            throw new AccessDeniedException("Unauthorized skill exchange access");
        }
        List<SkillExchange> skillExchanges = skillExchangeService.getSkillExchangesByUserId(userId);
        return Response.success(skillExchanges);
    }

    /**
     * 搜索技能交换
     * @param keyword 搜索关键词
     * @param categoryId 分类ID
     * @param city 城市
     * @param page 页码
     * @param size 每页大小
     * @return 搜索到的技能交换列表
     */
    @GetMapping("/search")
    @RateLimit(window = 60, limit = 20)
    public Response<Page<SkillExchangeDTO>> searchSkillExchanges(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false, defaultValue = "latest") String sort,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<SkillExchange> skillExchanges = skillExchangeService.searchSkillExchanges(keyword, categoryId, city, sort, page, size);
        
        // 转换为DTO并添加用户信息
        List<SkillExchangeDTO> skillDTOs = skillExchanges.getRecords().stream().map(skill -> {
            SkillExchangeDTO dto = new SkillExchangeDTO(skill);
            // 添加用户信息
            if (skill.getUserId() != null) {
                User user = userService.getById(skill.getUserId());
                if (user != null) {
                    dto.setUsername(user.getUsername());
                    dto.setUserAvatar(user.getAvatar() != null ? user.getAvatar() : "/images/placeholder.svg");
                    dto.setUserNickname(user.getNickname());
                }
            }
            return dto;
        }).collect(Collectors.toList());
        
        // 创建新的Page对象
        Page<SkillExchangeDTO> resultPage = new Page<>(page, size, skillExchanges.getTotal());
        resultPage.setRecords(skillDTOs);
        
        return Response.success(resultPage);
    }

    /**
     * 获取城市下的技能交换
     * @param city 城市
     * @return 城市下的技能交换列表
     */
    @GetMapping("/city/{city}")
    public Response<List<SkillExchange>> getSkillExchangesByCity(@PathVariable String city) {
        List<SkillExchange> skillExchanges = skillExchangeService.getSkillExchangesByCity(city);
        return Response.success(skillExchanges);
    }

    /**
     * 获取当前已发布技能中实际存在的城市选项。
     */
    @GetMapping("/cities")
    public Response<List<String>> getAvailableCities() {
        return Response.success(skillExchangeService.getAvailableCities());
    }

    /**
     * 申请技能交换
     * @param skillExchangeId 技能交换ID
     * @param applicantId 申请人ID
     * @param applyDescription 申请说明
     * @return 申请后的技能交换信息
     */
    @PostMapping("/apply/{skillExchangeId}")
    @PreAuthorize("isAuthenticated()")
    public Response<SkillExchange> applySkillExchange(
            @PathVariable String skillExchangeId,
            @RequestParam(required = false) Long applicantId,
            @RequestParam(required = false) String applyDescription,
            @AuthenticationPrincipal User user) {
        Long id = Long.parseLong(skillExchangeId);
        SkillExchange skillExchange = skillExchangeService.applySkillExchange(id, user.getId(), applyDescription);
        return Response.success(skillExchange);
    }

    /**
     * 撤回技能交换申请
     * @param applicationId 申请ID
     * @return 是否成功撤回申请
     */
    @PostMapping("/application/withdraw/{applicationId}")
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> withdrawApplication(@PathVariable String applicationId,
                                                  @AuthenticationPrincipal User user) {
        Long id = Long.parseLong(applicationId);
        SkillExchangeApply apply = skillExchangeService.getApplicationById(id);
        if (apply == null || !user.getId().equals(apply.getApplicantId())) {
            return Response.error(403, "Unauthorized application access");
        }
        boolean result = skillExchangeService.withdrawApplication(id);
        return Response.success(result);
    }

    /**
     * 获取技能交换的申请列表
     * @param skillExchangeId 技能交换ID
     * @return 技能交换的申请列表
     */
    @GetMapping("/applications/{skillExchangeId}")
    @PreAuthorize("isAuthenticated()")
    public Response<List<SkillExchangeApply>> getApplicationsBySkillExchangeId(
            @PathVariable String skillExchangeId,
            @AuthenticationPrincipal User user) {
        Long id = Long.parseLong(skillExchangeId);
        SkillExchange skillExchange = skillExchangeService.getById(id);
        if (skillExchange == null || (!user.getId().equals(skillExchange.getUserId()) && !isAdmin(user))) {
            throw new AccessDeniedException("Unauthorized skill exchange access");
        }
        List<SkillExchangeApply> applications = skillExchangeService.getApplicationsBySkillExchangeId(id);
        return Response.success(applications);
    }

    /**
     * 接受技能交换申请
     * @param applicationId 申请ID
     * @return 是否成功接受申请
     */
    @PostMapping("/application/accept/{applicationId}")
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> acceptApplication(@PathVariable String applicationId,
                                                @AuthenticationPrincipal User user) {
        Long id = Long.parseLong(applicationId);
        if (!isApplicationOwner(id, user)) {
            return Response.error(403, "Unauthorized application access");
        }
        boolean result = skillExchangeService.acceptApplication(id);
        return Response.success(result);
    }

    /**
     * 拒绝技能交换申请
     * @param applicationId 申请ID
     * @return 是否成功拒绝申请
     */
    @PostMapping("/application/reject/{applicationId}")
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> rejectApplication(@PathVariable String applicationId,
                                                @AuthenticationPrincipal User user) {
        Long id = Long.parseLong(applicationId);
        if (!isApplicationOwner(id, user)) {
            return Response.error(403, "Unauthorized application access");
        }
        boolean result = skillExchangeService.rejectApplication(id);
        return Response.success(result);
    }

    /**
     * 获取技能交换详情
     * @param id 技能交换ID
     * @return 技能交换详情
     */
    @GetMapping("/{id}")
    public Response<SkillExchange> getSkillExchangeDetail(@PathVariable String id) {
        Long skillId = Long.parseLong(id);
        // 增加浏览次数
        skillExchangeService.incrementViewCount(skillId);
        SkillExchange skillExchange = skillExchangeService.getById(skillId);
        if (skillExchange != null) {
            // 从Redis获取最新的浏览次数增量，加到原有的浏览次数上
            Long redisViewCount = viewCountService.getSkillExchangeViewCount(skillId);
            int storedViewCount = skillExchange.getViewCount() == null ? 0 : skillExchange.getViewCount();
            skillExchange.setViewCount(storedViewCount + (redisViewCount == null ? 0 : redisViewCount.intValue()));
        }
        return Response.success(skillExchange);
    }

    /**
     * 更新技能交换
     * @param id 技能交换ID
     * @param skillExchange 技能交换信息
     * @return 更新后的技能交换信息
     */
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Response<SkillExchange> updateSkillExchange(@PathVariable String id, @RequestBody SkillExchange skillExchange) {
        // 从认证信息中获取用户ID
        org.springframework.security.core.Authentication authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof com.skillon.entity.User) {
            com.skillon.entity.User user = (com.skillon.entity.User) authentication.getPrincipal();
            // 验证技能交换是否属于当前用户
            Long skillId = Long.parseLong(id);
            SkillExchange existing = skillExchangeService.getById(skillId);
            if (existing != null && existing.getUserId().equals(user.getId())) {
                // 确保skillExchange的ID与路径参数一致
                skillExchange.setId(skillId);
                skillExchange.setUserId(existing.getUserId());
                skillExchange.setStatus(existing.getStatus());
                skillExchange.setApplyCount(existing.getApplyCount());
                skillExchange.setViewCount(existing.getViewCount());
                SkillExchange updated = skillExchangeService.updateSkillExchange(skillExchange);
                return Response.success(updated);
            } else {
                return Response.error(403, "无权限"); // 无权限
            }
        } else {
            return Response.error(401, "未登录"); // 未登录
        }
    }

    /**
     * 删除技能交换
     * @param id 技能交换ID
     * @return 是否删除成功
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> deleteSkillExchange(@PathVariable String id) {
        Long skillId = Long.parseLong(id);
        // 从认证信息中获取用户ID
        org.springframework.security.core.Authentication authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof com.skillon.entity.User) {
            com.skillon.entity.User user = (com.skillon.entity.User) authentication.getPrincipal();
            // 验证技能交换是否属于当前用户
            SkillExchange existing = skillExchangeService.getById(skillId);
            if (existing != null && existing.getUserId().equals(user.getId())) {
                boolean result = skillExchangeService.deleteSkillExchange(skillId);
                return Response.success(result);
            } else {
                return Response.error(403, "无权限"); // 无权限
            }
        } else {
            return Response.error(401, "未登录"); // 未登录
        }
    }

    /**
     * 获取用户作为申请者提交的技能交换申请
     * @param applicantId 申请者ID
     * @return 用户提交的技能交换申请列表
     */
    @GetMapping("/my-applications/{applicantId}")
    @PreAuthorize("isAuthenticated()")
    public Response<List<SkillExchangeApply>> getMyApplications(@PathVariable String applicantId,
                                                                @AuthenticationPrincipal User user) {
        Long id = Long.parseLong(applicantId);
        if (!user.getId().equals(id) && !isAdmin(user)) {
            throw new AccessDeniedException("Unauthorized application access");
        }
        List<SkillExchangeApply> applications = skillExchangeService.getApplicationsByApplicantId(id);
        return Response.success(applications);
    }

    /**
     * 技能匹配
     * @param userId 用户ID
     * @param userSkills 用户技能
     * @param userCity 用户城市
     * @return 匹配的技能交换列表
     */
    @GetMapping("/match")
    @PreAuthorize("isAuthenticated()")
    public Response<List<SkillExchange>> matchSkillExchanges(
            @RequestParam Long userId,
            @RequestParam(required = false) String userSkills,
            @RequestParam(required = false) String userCity,
            @AuthenticationPrincipal User currentUser) {
        if (currentUser == null || (!isAdmin(currentUser) && !currentUser.getId().equals(userId))) {
            throw new AccessDeniedException("Unauthorized match access");
        }
        List<SkillExchange> matchedSkillExchanges = skillExchangeService.matchSkillExchanges(userId, userSkills, userCity);
        return Response.success(matchedSkillExchanges);
    }

    /**
     * 完成技能交换
     * @param skillExchangeId 技能交换ID
     * @return 是否成功完成
     */
    @PostMapping("/complete/{skillExchangeId}")
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> completeSkillExchange(@PathVariable String skillExchangeId,
                                                   @RequestParam(required = false) Long userId,
                                                   @AuthenticationPrincipal User user) {
        Long id = Long.parseLong(skillExchangeId);
        boolean result = skillExchangeService.completeSkillExchange(id, user.getId());
        return Response.success(result);
    }

    /**
     * 评价技能交换
     * @param skillExchangeId 技能交换ID
     * @param evaluatorId 评价人ID
     * @param evaluateeId 被评价人ID
     * @param rating 评分
     * @param comment 评价内容
     * @return 是否成功评价
     */
    @PostMapping("/evaluate/{skillExchangeId}")
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> evaluateSkillExchange(
            @PathVariable String skillExchangeId,
            @RequestParam(required = false) Long evaluatorId,
            @RequestParam Long evaluateeId,
            @RequestParam Integer rating,
            @RequestParam(required = false) String comment,
            @AuthenticationPrincipal User user) {
        Long id = Long.parseLong(skillExchangeId);
        boolean result = skillExchangeService.evaluateSkillExchange(id, user.getId(), evaluateeId, rating, comment);
        return Response.success(result);
    }
    
    /**
     * 检查用户是否已评价
     * @param skillExchangeId 技能交换ID
     * @param userId 用户ID
     * @return 是否已评价
     */
    @GetMapping("/has-evaluated/{skillExchangeId}")
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> hasEvaluated(
            @PathVariable String skillExchangeId,
            @RequestParam Long userId,
            @AuthenticationPrincipal User currentUser) {
        if (currentUser == null || (!isAdmin(currentUser) && !currentUser.getId().equals(userId))) {
            throw new AccessDeniedException("Unauthorized evaluation access");
        }
        Long id = Long.parseLong(skillExchangeId);
        boolean result = skillExchangeService.hasEvaluated(id, userId);
        return Response.success(result);
    }

    private boolean isAdmin(User user) {
        return user != null && Integer.valueOf(1).equals(user.getRole());
    }

    private boolean isApplicationOwner(Long applicationId, User user) {
        SkillExchangeApply apply = skillExchangeService.getApplicationById(applicationId);
        if (apply == null || user == null) {
            return false;
        }
        SkillExchange skillExchange = skillExchangeService.getById(apply.getSkillExchangeId());
        return skillExchange != null && (user.getId().equals(skillExchange.getUserId()) || isAdmin(user));
    }

    // ====================== 管理员接口 ======================

    /**
     * 管理员获取所有技能交换
     * @param keyword 搜索关键词
     * @param status 状态
     * @param page 页码
     * @param size 每页大小
     * @return 技能交换分页列表
     */
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<com.baomidou.mybatisplus.extension.plugins.pagination.Page<SkillExchange>> adminGetAllSkillExchanges(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<SkillExchange> result = 
            skillExchangeService.adminGetAllSkillExchanges(keyword, status, page, size);
        return Response.success(result);
    }

    /**
     * 管理员获取所有申请
     * @param keyword 搜索关键词
     * @param status 状态
     * @param page 页码
     * @param size 每页大小
     * @return 申请分页列表
     */
    @GetMapping("/admin/applications")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<com.baomidou.mybatisplus.extension.plugins.pagination.Page<SkillExchangeApply>> adminGetAllApplications(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<SkillExchangeApply> result = 
            skillExchangeService.adminGetAllApplications(keyword, status, page, size);
        return Response.success(result);
    }

    /**
     * 管理员删除技能交换
     * @param skillExchangeId 技能交换ID
     * @return 是否成功
     */
    @DeleteMapping("/admin/{skillExchangeId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Boolean> adminDeleteSkillExchange(@PathVariable String skillExchangeId) {
        Long id = Long.parseLong(skillExchangeId);
        boolean result = skillExchangeService.adminDeleteSkillExchange(id);
        return Response.success(result);
    }

    /**
     * 管理员更新技能交换状态
     * @param skillExchangeId 技能交换ID
     * @param status 状态
     * @return 是否成功
     */
    @PutMapping("/admin/{skillExchangeId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Boolean> adminUpdateSkillExchangeStatus(
            @PathVariable String skillExchangeId,
            @RequestParam Integer status) {
        Long id = Long.parseLong(skillExchangeId);
        boolean result = skillExchangeService.adminUpdateSkillExchangeStatus(id, status);
        return Response.success(result);
    }

    /**
     * 管理员接受申请
     * @param applicationId 申请ID
     * @return 是否成功
     */
    @PutMapping("/admin/application/{applicationId}/accept")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Boolean> adminAcceptApplication(@PathVariable String applicationId) {
        Long id = Long.parseLong(applicationId);
        boolean result = skillExchangeService.acceptApplication(id);
        return Response.success(result);
    }

    /**
     * 管理员拒绝申请
     * @param applicationId 申请ID
     * @return 是否成功
     */
    @PutMapping("/admin/application/{applicationId}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Boolean> adminRejectApplication(@PathVariable String applicationId) {
        Long id = Long.parseLong(applicationId);
        boolean result = skillExchangeService.rejectApplication(id);
        return Response.success(result);
    }
    
    /**
     * 获取热门技能交换TOP N
     * @param topN 前N名，默认10
     * @return 热门技能交换列表
     */
    @GetMapping("/hot")
    @RateLimit(window = 60, limit = 30)
    public Response<List<SkillExchangeDTO>> getHotSkillExchanges(@RequestParam(required = false, defaultValue = "10") Integer topN) {
        List<Long> ids = rankUtil.getHotSkillExchangeIds(topN);
        List<SkillExchangeDTO> skillDTOs = ids.stream()
                .map(id -> skillExchangeService.getById(id))
                .filter(skill -> skill != null)
                .map(skill -> {
                    SkillExchangeDTO dto = new SkillExchangeDTO(skill);
                    // 补充用户信息
                    if (skill.getUserId() != null) {
                        User user = userService.getById(skill.getUserId());
                        if (user != null) {
                            dto.setUsername(user.getUsername());
                            dto.setUserAvatar(user.getAvatar() != null ? user.getAvatar() : "/images/placeholder.svg");
                            dto.setUserNickname(user.getNickname());
                        }
                    }
                    // 补充分类信息
                    if (skill.getCategoryId() != null) {
                        Category category = categoryService.getById(skill.getCategoryId());
                        if (category != null) {
                            dto.setCategoryName(category.getName());
                        }
                    }
                    return dto;
                })
                .collect(Collectors.toList());
        return Response.success(skillDTOs);
    }
}
