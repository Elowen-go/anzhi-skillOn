package com.skillon.controller;

import com.skillon.entity.ChatConversation;
import com.skillon.entity.ChatMessage;
import com.skillon.entity.Response;
import com.skillon.entity.User;
import com.skillon.service.ChatConversationService;
import com.skillon.service.ChatMessageService;
import com.skillon.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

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

    @Autowired
    private UserService userService;

    /**
     * 创建聊天会话
     * @param userId1 第一个用户ID
     * @param userId2 第二个用户ID
     * @return 创建后的会话实体或错误信息
     */
    @PostMapping("/conversations")
    @PreAuthorize("isAuthenticated()")
    public Response<ChatConversation> createConversation(@RequestParam Long userId1, @RequestParam Long userId2,
                                                         @AuthenticationPrincipal User currentUser) {
        if (userId1.equals(userId2)) {
            return Response.error(400, "a conversation requires two different users");
        }
        if (userService.getById(userId1) == null || userService.getById(userId2) == null) {
            return Response.error(404, "conversation user not found");
        }
        if (!isAdmin(currentUser) && !currentUser.getId().equals(userId1) && !currentUser.getId().equals(userId2)) {
            throw new AccessDeniedException("Access denied");
        }
        ChatConversation conversation = conversationService.createConversation(userId1, userId2);
        return Response.success(conversation);
    }

    /**
     * 获取用户参与的聊天会话
     * @param userId 用户ID
     * @return 会话实体列表或错误信息
     */
    @GetMapping("/conversations/{userId}")
    @PreAuthorize("isAuthenticated()")
    public Response<List<ChatConversation>> getConversations(@PathVariable Long userId,
                                                             @AuthenticationPrincipal User currentUser) {
        assertSelfOrAdmin(userId, currentUser);
        List<ChatConversation> conversations = conversationService.getByUserId(userId);
        return Response.success(conversations);
    }

    /**
     * 发送聊天消息
     * @param message 聊天消息实体
     * @return 是否发送成功或错误信息
     */
    @PostMapping("/messages")
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> sendMessage(@RequestBody ChatMessage message, @AuthenticationPrincipal User currentUser) {
        if (message == null || message.getConversationId() == null
                || message.getContent() == null || message.getContent().isBlank()) {
            return Response.error(400, "conversation and content are required");
        }
        ChatConversation conversation = conversationService.getById(message.getConversationId());
        assertConversationParticipant(conversation, currentUser);
        if (conversation == null || (!currentUser.getId().equals(conversation.getUserId1())
                && !currentUser.getId().equals(conversation.getUserId2()))) {
            throw new AccessDeniedException("Only conversation participants can send messages");
        }
        message.setSenderId(currentUser.getId());
        message.setReceiverId(getOtherUserId(conversation, currentUser.getId()));
        // Text is the default chat message type for clients that do not send it explicitly.
        if (message.getType() == null) {
            message.setType(1);
        }
        boolean result = messageService.sendMessage(message);
        return Response.success(result);
    }

    /**
     * 获取聊天消息
     * @param conversationId 会话ID
     * @return 消息实体列表或错误信息
     */
    @GetMapping("/messages/{conversationId}")
    @PreAuthorize("isAuthenticated()")
    public Response<List<ChatMessage>> getMessages(@PathVariable Long conversationId,
                                                   @AuthenticationPrincipal User currentUser) {
        ChatConversation conversation = conversationService.getById(conversationId);
        assertConversationParticipant(conversation, currentUser);
        List<ChatMessage> messages = messageService.getByConversationId(conversationId);
        return Response.success(messages);
    }

    /**
     * 标记聊天消息为已读
     * @param messageId 消息ID
     * @return 是否标记成功或错误信息
     */
    @PutMapping("/messages/read/{messageId}")
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> markAsRead(@PathVariable Long messageId, @AuthenticationPrincipal User currentUser) {
        ChatMessage message = messageService.getById(messageId);
        if (message == null || (!isAdmin(currentUser) && !currentUser.getId().equals(message.getReceiverId()))) {
            throw new AccessDeniedException("Access denied");
        }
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
    @PreAuthorize("isAuthenticated()")
    public Response<Long> getUnreadCount(@PathVariable Long conversationId, @PathVariable Long userId,
                                         @AuthenticationPrincipal User currentUser) {
        assertSelfOrAdmin(userId, currentUser);
        ChatConversation conversation = conversationService.getById(conversationId);
        assertConversationParticipant(conversation, currentUser);
        long count = messageService.getUnreadCount(conversationId, userId);
        return Response.success(count);
    }

    /**
     * 获取用户的总未读聊天消息数量
     * @param userId 用户ID
     * @return 总未读消息数量或错误信息
     */
    @GetMapping("/messages/unread/total/{userId}")
    @PreAuthorize("isAuthenticated()")
    public Response<Long> getTotalUnreadCount(@PathVariable Long userId, @AuthenticationPrincipal User currentUser) {
        assertSelfOrAdmin(userId, currentUser);
        long count = messageService.getTotalUnreadCount(userId);
        return Response.success(count);
    }

    private void assertSelfOrAdmin(Long targetUserId, User currentUser) {
        if (!isAdmin(currentUser) && !currentUser.getId().equals(targetUserId)) {
            throw new AccessDeniedException("Access denied");
        }
    }

    private void assertConversationParticipant(ChatConversation conversation, User currentUser) {
        if (conversation == null || (!isAdmin(currentUser)
                && !currentUser.getId().equals(conversation.getUserId1())
                && !currentUser.getId().equals(conversation.getUserId2()))) {
            throw new AccessDeniedException("Access denied");
        }
    }

    private Long getOtherUserId(ChatConversation conversation, Long currentUserId) {
        return currentUserId.equals(conversation.getUserId1()) ? conversation.getUserId2() : conversation.getUserId1();
    }

    private boolean isAdmin(User user) {
        return user != null && Integer.valueOf(1).equals(user.getRole());
    }
}
