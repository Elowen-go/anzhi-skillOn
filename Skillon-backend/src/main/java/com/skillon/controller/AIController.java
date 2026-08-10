package com.skillon.controller;

import com.skillon.entity.Response;
import com.skillon.entity.dto.*;
import com.skillon.service.AIGeneratorService;
import com.skillon.annotation.RateLimit;
import com.skillon.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
public class AIController {

    @Autowired
    private AIGeneratorService aiGeneratorService;

    /**
     * 生成AI描述
     * @param request 包含「我能提供」和「我想学习」的内容的请求
     * @return 包含生成的描述的响应
     */
    @PostMapping("/generate-description")
    @RateLimit(window = 60, limit = 10)
    public Response<GenerateDescriptionResponse> generateDescription(
            @RequestBody GenerateDescriptionRequest request) {

        if (request.getCanProvide() == null || request.getCanProvide().isEmpty()) {
            return Response.error("请输入「我能提供」的内容");
        }
        if (request.getWantLearn() == null || request.getWantLearn().isEmpty()) {
            return Response.error("请输入「我想学习」的内容");
        }
        if (request.getCanProvide().length() > 500 || request.getWantLearn().length() > 500) {
            return Response.error("输入内容不能超过500字");
        }

        GenerateDescriptionResponse response = aiGeneratorService.generateDescription(request);
        return Response.success(response);
    }

    /**
     * 创建或获取AI聊天会话
     * @param request 包含会话ID和用户ID的请求
     * @return 包含会话信息的VO
     */
    @PostMapping("/chat/session")
    @RateLimit(window = 60, limit = 20)
    public Response<AIChatSessionVO> createOrGetSession(
            @RequestBody AIChatSessionRequest request, @AuthenticationPrincipal User currentUser) {

        AIChatSessionVO session = aiGeneratorService.createOrGetSession(request.getSessionId(), currentUser.getId());
        return Response.success(session);
    }

    /**
     * 发送AI聊天消息
     * @param request 包含会话ID、用户ID和消息内容的请求
     * @return 包含会话信息的VO
     */
    @PostMapping("/chat/send")
    @RateLimit(window = 60, limit = 20)
    public Response<AIChatSessionVO> sendMessage(
            @RequestBody AIChatSendRequest request, @AuthenticationPrincipal User currentUser) {

        if (request.getSessionId() == null) {
            return Response.error("sessionId不能为空");
        }
        if (request.getMessage() == null || request.getMessage().isEmpty()) {
            return Response.error("消息内容不能为空");
        }
        if (request.getMessage().length() > 2000) {
            return Response.error("消息内容不能超过2000字");
        }

        AIChatSessionVO session = aiGeneratorService.sendMessage(request.getSessionId(), currentUser.getId(), request.getMessage());
        return Response.success(session);
    }
}
