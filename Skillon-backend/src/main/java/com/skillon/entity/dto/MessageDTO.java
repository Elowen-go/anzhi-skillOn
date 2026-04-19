package com.skillon.entity.dto;

import com.skillon.entity.Message;
import lombok.Data;

@Data
public class MessageDTO {
    private Long id;
    private Long senderId;
    private String senderName;
    private String senderAvatar;
    private Long receiverId;
    private String receiverName;
    private String content;
    private Integer type;
    private String typeName;
    private Integer status;
    private String createTime;

    public MessageDTO() {}

    public MessageDTO(Message message) {
        this.id = message.getId();
        this.senderId = message.getSenderId();
        this.receiverId = message.getReceiverId();
        this.content = message.getContent();
        this.type = message.getType();
        this.status = message.getStatus();
        this.createTime = message.getCreateTime() != null ? message.getCreateTime().toString() : null;

        this.typeName = getTypeNameByCode(message.getType());
    }

    private String getTypeNameByCode(Integer type) {
        if (type == null) return "未知";
        switch (type) {
            case 1: return "系统通知";
            case 2: return "订单消息";
            case 3: return "技能交换";
            default: return "未知";
        }
    }
}
