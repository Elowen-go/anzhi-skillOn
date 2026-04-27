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

    @GetMapping("/user/{userId}")
    public Response<List<SkillExchangeMatchDTO>> getMatchesForUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        
        List<SkillExchangeMatchDTO> matches = matchService.findMatchesForUser(userId, limit);
        return Response.success(matches);
    }

    @GetMapping("/skill/{skillExchangeId}")
    public Response<List<SkillExchangeMatchDTO>> getMatchesForSkillExchange(
            @PathVariable Long skillExchangeId,
            @RequestParam(defaultValue = "10") int limit) {
        
        List<SkillExchangeMatchDTO> matches = matchService.findMatchesForSkillExchange(skillExchangeId, limit);
        return Response.success(matches);
    }
}
