package com.skillon.controller;

import com.skillon.entity.Response;
import com.skillon.entity.SkillExchange;
import com.skillon.entity.User;
import com.skillon.entity.dto.SkillExchangeMatchDTO;
import com.skillon.service.SkillExchangeMatchService;
import com.skillon.service.SkillExchangeService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/skill-exchange/match")
public class SkillExchangeMatchController {

    private final SkillExchangeMatchService matchService;
    private final SkillExchangeService skillExchangeService;

    public SkillExchangeMatchController(SkillExchangeMatchService matchService,
                                        SkillExchangeService skillExchangeService) {
        this.matchService = matchService;
        this.skillExchangeService = skillExchangeService;
    }

    /**
     * 获取用户匹配的技能交换
     * @param userId 用户ID
     * @param limit 返回的匹配数量（默认10）
     * @return 包含匹配的技能交换的DTO列表
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("isAuthenticated()")
    public Response<List<SkillExchangeMatchDTO>> getMatchesForUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit,
            @AuthenticationPrincipal User currentUser) {
        if (!isAdmin(currentUser) && (currentUser == null || !userId.equals(currentUser.getId()))) {
            return Response.error(403, "只能查看自己的技能匹配");
        }
        if (!isValidLimit(limit)) {
            return Response.error(400, "limit must be between 1 and 50");
        }
        
        List<SkillExchangeMatchDTO> matches = matchService.findMatchesForUser(userId, limit);
        return Response.success(matches);
    }

    /**
     * 获取技能交换匹配的用户
     * @param skillExchangeId 技能交换ID
     * @param limit 返回的匹配数量（默认10）
     * @return 包含匹配的用户的DTO列表
     */
    @GetMapping("/skill/{skillExchangeId}")
    @PreAuthorize("isAuthenticated()")
    public Response<List<SkillExchangeMatchDTO>> getMatchesForSkillExchange(
            @PathVariable Long skillExchangeId,
            @RequestParam(defaultValue = "10") int limit,
            @AuthenticationPrincipal User currentUser) {
        SkillExchange skillExchange = skillExchangeService.getById(skillExchangeId);
        if (skillExchange == null) {
            return Response.error(404, "技能交换记录不存在");
        }
        if (!isAdmin(currentUser) && (currentUser == null || !currentUser.getId().equals(skillExchange.getUserId()))) {
            return Response.error(403, "只能查看自己的技能匹配");
        }
        if (!isValidLimit(limit)) {
            return Response.error(400, "limit must be between 1 and 50");
        }
        
        List<SkillExchangeMatchDTO> matches = matchService.findMatchesForSkillExchange(skillExchangeId, limit);
        return Response.success(matches);
    }

    private boolean isAdmin(User user) {
        return user != null && Integer.valueOf(1).equals(user.getRole());
    }

    private boolean isValidLimit(int limit) {
        return limit >= 1 && limit <= 50;
    }
}
