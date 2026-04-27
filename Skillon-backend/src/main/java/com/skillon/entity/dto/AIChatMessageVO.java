package com.skillon.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AIChatMessageVO {
    private String role;
    private String content;
    private LocalDateTime createTime;
}
