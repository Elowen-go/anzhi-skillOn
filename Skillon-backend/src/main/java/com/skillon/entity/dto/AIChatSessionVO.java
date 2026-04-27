package com.skillon.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AIChatSessionVO {
    private Long sessionId;
    private List<AIChatMessageVO> messages;
    private LocalDateTime createTime;
}
