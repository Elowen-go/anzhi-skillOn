package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.ChatMessage;
import com.skillon.entity.ChatConversation;
import com.skillon.mapper.ChatMessageMapper;
import com.skillon.mapper.ChatConversationMapper;
import com.skillon.service.ChatMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatMessageServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage> implements ChatMessageService {

    @Autowired
    private ChatConversationMapper conversationMapper;

    @Override
    public List<ChatMessage> getByConversationId(Long conversationId) {
        return list(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getConversationId, conversationId)
                .orderByAsc(ChatMessage::getCreateTime));
    }

    @Override
    public boolean sendMessage(ChatMessage message) {
        message.setStatus(0);
        message.setCreateTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());
        boolean result = save(message);
        
        // 更新会话的更新时间
        if (result && message.getConversationId() != null) {
            ChatConversation conversation = conversationMapper.selectById(message.getConversationId());
            if (conversation != null) {
                conversation.setUpdateTime(LocalDateTime.now());
                conversationMapper.updateById(conversation);
            }
        }
        
        return result;
    }

    @Override
    public boolean markAsRead(Long messageId) {
        ChatMessage message = new ChatMessage();
        message.setId(messageId);
        message.setStatus(1);
        message.setUpdateTime(LocalDateTime.now());
        return updateById(message);
    }

    @Override
    public long getUnreadCount(Long conversationId, Long userId) {
        return count(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getConversationId, conversationId)
                .eq(ChatMessage::getReceiverId, userId)
                .eq(ChatMessage::getStatus, 0));
    }

    @Override
    public long getTotalUnreadCount(Long userId) {
        return count(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getReceiverId, userId)
                .eq(ChatMessage::getStatus, 0));
    }
}
