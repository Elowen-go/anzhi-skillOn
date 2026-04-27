package com.skillon.service;

import com.skillon.entity.dto.AIChatSessionVO;
import com.skillon.entity.dto.GenerateDescriptionRequest;
import com.skillon.entity.dto.GenerateDescriptionResponse;

public interface AIGeneratorService {

    GenerateDescriptionResponse generateDescription(GenerateDescriptionRequest request);

    AIChatSessionVO createOrGetSession(Long sessionId, Long userId);

    AIChatSessionVO sendMessage(Long sessionId, Long userId, String message);
}
