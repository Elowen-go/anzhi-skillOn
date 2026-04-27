package com.skillon.controller;

import com.skillon.entity.dto.SkillExchangeMatchDTO;
import com.skillon.service.SkillExchangeMatchService;
import com.skillon.common.Response;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "技能交换智能匹配")
@RestController
@RequestMapping("/skill-exchange/match")
public class SkillExchangeMatchController {

    private final SkillExchangeMatchService matchService;

    public SkillExchangeMatchController(SkillExchangeMatchService matchService) {
        this.matchService = matchService;
    }

    @ApiOperation("为用户推荐匹配的技能交换")
    @GetMapping("/user/{userId}")
    public Response<List<SkillExchangeMatchDTO>> getMatchesForUser(
            @ApiParam(value = "用户ID", required = true)
            @PathVariable Long userId,
            @ApiParam(value = "返回数量限制", defaultValue = "10")
            @RequestParam(defaultValue = "10") int limit) {
        
        List<SkillExchangeMatchDTO> matches = matchService.findMatchesForUser(userId, limit);
        return Response.success(matches);
    }

    @ApiOperation("为某个技能交换推荐匹配")
    @GetMapping("/skill/{skillExchangeId}")
    public Response<List<SkillExchangeMatchDTO>> getMatchesForSkillExchange(
            @ApiParam(value = "技能交换ID", required = true)
            @PathVariable Long skillExchangeId,
            @ApiParam(value = "返回数量限制", defaultValue = "10")
            @RequestParam(defaultValue = "10") int limit) {
        
        List<SkillExchangeMatchDTO> matches = matchService.findMatchesForSkillExchange(skillExchangeId, limit);
        return Response.success(matches);
    }
}
