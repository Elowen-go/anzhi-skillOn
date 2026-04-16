package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.ChatConversation;

import java.util.List;

public interface ChatConversationService extends IService<ChatConversation> {
    ChatConversation getByUserIds(Long userId1, Long userId2);
    List<ChatConversation> getByUserId(Long userId);
    ChatConversation createConversation(Long userId1, Long userId2);
}
