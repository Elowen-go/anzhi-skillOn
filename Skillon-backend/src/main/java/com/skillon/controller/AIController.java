package com.skillon.controller;

import com.skillon.entity.Response;
import com.skillon.entity.dto.GenerateDescriptionRequest;
import com.skillon.entity.dto.GenerateDescriptionResponse;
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
        
        if (request.getICan() == null || request.getICan().isEmpty()) {
            return Response.error("请输入「我能提供」的内容");
        }
        if (request.getIWant() == null || request.getIWant().isEmpty()) {
            return Response.error("请输入「我想学习」的内容");
        }
        
        GenerateDescriptionResponse response = aiGeneratorService.generateDescription(request);
        return Response.success(response);
    }
}
