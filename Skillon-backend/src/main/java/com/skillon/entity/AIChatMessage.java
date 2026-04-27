package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_chat_message")
public class AIChatMessage {
    private Long id;
    private Long sessionId;
    private String role;
    private String content;
    @TableLogic
    private Integer isDeleted;
    private LocalDateTime createTime;
}
