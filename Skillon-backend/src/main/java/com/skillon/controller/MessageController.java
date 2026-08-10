package com.skillon.controller;

import com.skillon.entity.Message;
import com.skillon.entity.Response;
import com.skillon.entity.User;
import com.skillon.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.util.List;
import java.util.Map;

/**
 * 消息控制器
 */
@RestController
@RequestMapping("/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    /**
     * 发送消息
     * @param message 消息实体
     * @return 是否发送成功
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> send(@RequestBody Message message, @AuthenticationPrincipal User currentUser) {
        if (message == null || currentUser == null || message.getReceiverId() == null
                || message.getContent() == null || message.getContent().isBlank()) {
            return Response.error(400, "message receiver and content are required");
        }
        // The sender is always derived from the authenticated principal.
        message.setSenderId(currentUser.getId());
        boolean result = messageService.sendMessage(message);
        return Response.success(result);
    }

    /**
     * 获取接收者的消息列表（分页）
     * @param receiverId 接收者ID
     * @param page 页码
     * @param size 每页数量
     * @param type 消息类型（1-系统通知，2-订单消息，3-技能交换消息）
     * @return 分页消息列表
     */
    @GetMapping("/receiver/{receiverId}")
    @PreAuthorize("isAuthenticated()")
    public Response<Map<String, Object>> getByReceiverId(
            @PathVariable Long receiverId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer type,
            @AuthenticationPrincipal User currentUser) {
        assertSelfOrAdmin(receiverId, currentUser);
        Map<String, Object> result = messageService.getMessagesByReceiverId(receiverId, page, size, type);
        return Response.success(result);
    }

    /**
     * 获取接收者的未读消息列表
     * @param receiverId 接收者ID
     * @return 未读消息列表
     */
    @GetMapping("/unread/{receiverId}")
    @PreAuthorize("isAuthenticated()")
    public Response<List<Message>> getUnreadByReceiverId(@PathVariable Long receiverId, @AuthenticationPrincipal User currentUser) {
        assertSelfOrAdmin(receiverId, currentUser);
        List<Message> messages = messageService.getUnreadByReceiverId(receiverId);
        return Response.success(messages);
    }

    /**
     * 获取未读消息数量
     * @param receiverId 接收者ID
     * @return 未读消息数量
     */
    @GetMapping("/unread-count/{receiverId}")
    @PreAuthorize("isAuthenticated()")
    public Response<Long> getUnreadCount(@PathVariable Long receiverId, @AuthenticationPrincipal User currentUser) {
        assertSelfOrAdmin(receiverId, currentUser);
        Long count = messageService.getUnreadCount(receiverId);
        return Response.success(count);
    }

    /**
     * 发送系统消息
     * @param receiverId 接收者ID
     * @param content 消息内容
     * @param type 消息类型
     * @return 是否发送成功
     */
    @PostMapping("/system/{receiverId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Boolean> sendSystemMessage(
            @PathVariable Long receiverId,
            @RequestParam String content,
            @RequestParam(defaultValue = "1") Integer type) {
        boolean result = messageService.sendSystemMessage(receiverId, content, type);
        return Response.success(result);
    }

    /**
     * 标记消息为已读
     * @param id 消息ID
     * @return 是否标记成功
     */
    @PutMapping("/read/{id}")
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> markAsRead(@PathVariable Long id, @AuthenticationPrincipal User currentUser) {
        Message message = messageService.getById(id);
        assertMessageReceiverOrAdmin(message, currentUser);
        boolean result = messageService.markAsRead(id);
        return Response.success(result);
    }

    /**
     * 标记接收者所有消息为已读
     * @param receiverId 接收者ID
     * @return 是否标记成功
     */
    @PutMapping("/read-all/{receiverId}")
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> markAllAsRead(@PathVariable Long receiverId, @AuthenticationPrincipal User currentUser) {
        assertSelfOrAdmin(receiverId, currentUser);
        boolean result = messageService.markAllAsRead(receiverId);
        return Response.success(result);
    }

    /**
     * 获取消息详情
     * @param id 消息ID
     * @return 消息详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Response<Message> getById(@PathVariable Long id, @AuthenticationPrincipal User currentUser) {
        Message message = messageService.getById(id);
        assertMessageParticipantOrAdmin(message, currentUser);
        return Response.success(message);
    }

    /**
     * 删除消息
     * @param id 消息ID
     * @param userId 用户ID（用于权限校验）
     * @return 是否删除成功
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> delete(@PathVariable Long id, @RequestParam(required = false) Long userId,
                                    @AuthenticationPrincipal User currentUser) {
        Message message = messageService.getById(id);
        assertMessageParticipantOrAdmin(message, currentUser);
        Long ownerId = isAdmin(currentUser) && userId != null ? userId : currentUser.getId();
        boolean result = messageService.deleteMessage(id, ownerId);
        return Response.success(result);
    }

    private void assertSelfOrAdmin(Long targetUserId, User currentUser) {
        if (!isAdmin(currentUser) && !currentUser.getId().equals(targetUserId)) {
            throw new AccessDeniedException("Access denied");
        }
    }

    private void assertMessageReceiverOrAdmin(Message message, User currentUser) {
        if (message == null || (!isAdmin(currentUser) && !currentUser.getId().equals(message.getReceiverId()))) {
            throw new AccessDeniedException("Access denied");
        }
    }

    private void assertMessageParticipantOrAdmin(Message message, User currentUser) {
        if (message == null || (!isAdmin(currentUser)
                && !currentUser.getId().equals(message.getSenderId())
                && !currentUser.getId().equals(message.getReceiverId()))) {
            throw new AccessDeniedException("Access denied");
        }
    }

    private boolean isAdmin(User user) {
        return user != null && Integer.valueOf(1).equals(user.getRole());
    }
}
