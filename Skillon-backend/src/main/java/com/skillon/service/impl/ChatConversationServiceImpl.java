package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.ChatConversation;
import com.skillon.mapper.ChatConversationMapper;
import com.skillon.service.ChatConversationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatConversationServiceImpl extends ServiceImpl<ChatConversationMapper, ChatConversation> implements ChatConversationService {

    /**
     * 根据用户ID获取聊天会话
     * @param userId1 用户ID1
     * @param userId2 用户ID2
     * @return 聊天会话实体
     */
    @Override
    public ChatConversation getByUserIds(Long userId1, Long userId2) {
        return getOne(new LambdaQueryWrapper<ChatConversation>()
                .and(wrapper -> wrapper
                        .eq(ChatConversation::getUserId1, userId1)
                        .eq(ChatConversation::getUserId2, userId2)
                        .or()
                        .eq(ChatConversation::getUserId1, userId2)
                        .eq(ChatConversation::getUserId2, userId1)));
    }

    /**
     * 根据用户ID获取所有聊天会话
     * @param userId 用户ID
     * @return 聊天会话列表
     */
    @Override
    public List<ChatConversation> getByUserId(Long userId) {
        return list(new LambdaQueryWrapper<ChatConversation>()
                .and(wrapper -> wrapper
                        .eq(ChatConversation::getUserId1, userId)
                        .or()
                        .eq(ChatConversation::getUserId2, userId))
                .orderByDesc(ChatConversation::getUpdateTime));
    }

    /**
     * 创建聊天会话
     * @param userId1 用户ID1
     * @param userId2 用户ID2
     * @return 创建的聊天会话实体
     */
    @Override
    public ChatConversation createConversation(Long userId1, Long userId2) {
        ChatConversation existing = getByUserIds(userId1, userId2);
        if (existing != null) {
            return existing;
        }

        ChatConversation conversation = new ChatConversation();
        conversation.setUserId1(userId1);
        conversation.setUserId2(userId2);
        conversation.setStatus(1);
        conversation.setCreateTime(LocalDateTime.now());
        conversation.setUpdateTime(LocalDateTime.now());
        save(conversation);
        return conversation;
    }
}
