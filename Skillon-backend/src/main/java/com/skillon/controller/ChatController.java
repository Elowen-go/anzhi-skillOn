package com.skillon.controller;

import com.skillon.entity.ChatConversation;
import com.skillon.entity.ChatMessage;
import com.skillon.entity.Response;
import com.skillon.service.ChatConversationService;
import com.skillon.service.ChatMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 聊天控制器
 */
@RestController
@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private ChatConversationService conversationService;

    @Autowired
    private ChatMessageService messageService;

    /**
     * 创建聊天会话
     * @param userId1 第一个用户ID
     * @param userId2 第二个用户ID
     * @return 创建后的会话实体或错误信息
     */
    @PostMapping("/conversations")
    public Response<ChatConversation> createConversation(@RequestParam Long userId1, @RequestParam Long userId2) {
        ChatConversation conversation = conversationService.createConversation(userId1, userId2);
        return Response.success(conversation);
    }

    /**
     * 获取用户参与的聊天会话
     * @param userId 用户ID
     * @return 会话实体列表或错误信息
     */
    @GetMapping("/conversations/{userId}")
    public Response<List<ChatConversation>> getConversations(@PathVariable Long userId) {
        List<ChatConversation> conversations = conversationService.getByUserId(userId);
        return Response.success(conversations);
    }

    /**
     * 发送聊天消息
     * @param message 聊天消息实体
     * @return 是否发送成功或错误信息
     */
    @PostMapping("/messages")
    public Response<Boolean> sendMessage(@RequestBody ChatMessage message) {
        boolean result = messageService.sendMessage(message);
        return Response.success(result);
    }

    /**
     * 获取聊天消息
     * @param conversationId 会话ID
     * @return 消息实体列表或错误信息
     */
    @GetMapping("/messages/{conversationId}")
    public Response<List<ChatMessage>> getMessages(@PathVariable Long conversationId) {
        List<ChatMessage> messages = messageService.getByConversationId(conversationId);
        return Response.success(messages);
    }

    /**
     * 标记聊天消息为已读
     * @param messageId 消息ID
     * @return 是否标记成功或错误信息
     */
    @PutMapping("/messages/read/{messageId}")
    public Response<Boolean> markAsRead(@PathVariable Long messageId) {
        boolean result = messageService.markAsRead(messageId);
        return Response.success(result);
    }

    /**
     * 获取未读聊天消息数量
     * @param conversationId 会话ID
     * @param userId 用户ID
     * @return 未读消息数量或错误信息
     */
    @GetMapping("/messages/unread/{conversationId}/{userId}")
    public Response<Long> getUnreadCount(@PathVariable Long conversationId, @PathVariable Long userId) {
        long count = messageService.getUnreadCount(conversationId, userId);
        return Response.success(count);
    }

    /**
     * 获取用户的总未读聊天消息数量
     * @param userId 用户ID
     * @return 总未读消息数量或错误信息
     */
    @GetMapping("/messages/unread/total/{userId}")
    public Response<Long> getTotalUnreadCount(@PathVariable Long userId) {
        long count = messageService.getTotalUnreadCount(userId);
        return Response.success(count);
    }
}
