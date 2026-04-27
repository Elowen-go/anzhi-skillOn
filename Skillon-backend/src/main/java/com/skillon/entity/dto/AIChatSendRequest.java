package com.skillon.entity.dto;

import lombok.Data;

@Data
public class AIChatSendRequest {
    private Long sessionId;
    private Long userId;
    private String message;
}
