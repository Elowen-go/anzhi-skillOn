package com.skillon.controller;

import com.skillon.entity.Response;
import com.skillon.entity.dto.*;
import com.skillon.service.AIGeneratorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
public class AIController {

    @Autowired
    private AIGeneratorService aiGeneratorService;

    @PostMapping("/generate-description")
    public Response<GenerateDescriptionResponse> generateDescription(
            @RequestBody GenerateDescriptionRequest request) {

        if (request.getCanProvide() == null || request.getCanProvide().isEmpty()) {
            return Response.error("请输入「我能提供」的内容");
        }
        if (request.getWantLearn() == null || request.getWantLearn().isEmpty()) {
            return Response.error("请输入「我想学习」的内容");
        }

        GenerateDescriptionResponse response = aiGeneratorService.generateDescription(request);
        return Response.success(response);
    }

    @PostMapping("/chat/session")
    public Response<AIChatSessionVO> createOrGetSession(
            @RequestBody AIChatSessionRequest request) {

        AIChatSessionVO session = aiGeneratorService.createOrGetSession(request.getSessionId(), request.getUserId());
        return Response.success(session);
    }

    @PostMapping("/chat/send")
    public Response<AIChatSessionVO> sendMessage(
            @RequestBody AIChatSendRequest request) {

        if (request.getSessionId() == null) {
            return Response.error("sessionId不能为空");
        }
        if (request.getMessage() == null || request.getMessage().isEmpty()) {
            return Response.error("消息内容不能为空");
        }

        AIChatSessionVO session = aiGeneratorService.sendMessage(request.getSessionId(), request.getUserId(), request.getMessage());
        return Response.success(session);
    }
}
