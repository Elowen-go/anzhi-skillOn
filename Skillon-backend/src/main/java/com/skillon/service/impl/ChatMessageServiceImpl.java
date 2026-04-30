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

    /**
     * 根据会话ID获取所有聊天消息
     * @param conversationId 会话ID
     * @return 聊天消息列表
     */
    @Override
    public List<ChatMessage> getByConversationId(Long conversationId) {
        return list(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getConversationId, conversationId)
                .orderByAsc(ChatMessage::getCreateTime));
    }

    /**
     * 发送聊天消息
     * @param message 聊天消息实体
     * @return 是否发送成功
     */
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

    /**
     * 标记聊天消息为已读
     * @param messageId 消息ID
     * @return 是否标记成功
     */
    @Override
    public boolean markAsRead(Long messageId) {
        ChatMessage message = new ChatMessage();
        message.setId(messageId);
        message.setStatus(1);
        message.setUpdateTime(LocalDateTime.now());
        return updateById(message);
    }

    /**
     * 获取未读聊天消息数量
     * @param conversationId 会话ID
     * @param userId 用户ID
     * @return 未读消息数量
     */
    @Override
    public long getUnreadCount(Long conversationId, Long userId) {
        return count(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getConversationId, conversationId)
                .eq(ChatMessage::getReceiverId, userId)
                .eq(ChatMessage::getStatus, 0));
    }

    /**
     * 获取用户未读聊天消息数量
     * @param userId 用户ID
     * @return 未读消息数量
     */
    @Override
    public long getTotalUnreadCount(Long userId) {
        return count(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getReceiverId, userId)
                .eq(ChatMessage::getStatus, 0));
    }
}
