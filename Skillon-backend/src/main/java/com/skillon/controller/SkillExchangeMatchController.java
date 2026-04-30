package com.skillon.controller;

import com.skillon.entity.Response;
import com.skillon.entity.dto.SkillExchangeMatchDTO;
import com.skillon.service.SkillExchangeMatchService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/skill-exchange/match")
public class SkillExchangeMatchController {

    private final SkillExchangeMatchService matchService;

    public SkillExchangeMatchController(SkillExchangeMatchService matchService) {
        this.matchService = matchService;
    }

    /**
     * 获取用户匹配的技能交换
     * @param userId 用户ID
     * @param limit 返回的匹配数量（默认10）
     * @return 包含匹配的技能交换的DTO列表
     */
    @GetMapping("/user/{userId}")
    public Response<List<SkillExchangeMatchDTO>> getMatchesForUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        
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
    public Response<List<SkillExchangeMatchDTO>> getMatchesForSkillExchange(
            @PathVariable Long skillExchangeId,
            @RequestParam(defaultValue = "10") int limit) {
        
        List<SkillExchangeMatchDTO> matches = matchService.findMatchesForSkillExchange(skillExchangeId, limit);
        return Response.success(matches);
    }
}
