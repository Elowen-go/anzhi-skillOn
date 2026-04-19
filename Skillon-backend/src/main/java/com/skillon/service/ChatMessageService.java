package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.ChatMessage;

import java.util.List;

public interface ChatMessageService extends IService<ChatMessage> {
    List<ChatMessage> getByConversationId(Long conversationId);
    boolean sendMessage(ChatMessage message);
    boolean markAsRead(Long messageId);
    long getUnreadCount(Long conversationId, Long userId);
    long getTotalUnreadCount(Long userId);
}
