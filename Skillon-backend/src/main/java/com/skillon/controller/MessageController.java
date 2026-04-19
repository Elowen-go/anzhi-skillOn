package com.skillon.controller;

import com.skillon.entity.Message;
import com.skillon.entity.Response;
import com.skillon.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 消息控制器
 */
@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    /**
     * 发送消息
     * @param message 消息实体
     * @return 是否发送成功
     */
    @PostMapping
    public Response<Boolean> send(@RequestBody Message message) {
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
    public Response<Map<String, Object>> getByReceiverId(
            @PathVariable Long receiverId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer type) {
        Map<String, Object> result = messageService.getMessagesByReceiverId(receiverId, page, size, type);
        return Response.success(result);
    }

    /**
     * 获取接收者的未读消息列表
     * @param receiverId 接收者ID
     * @return 未读消息列表
     */
    @GetMapping("/unread/{receiverId}")
    public Response<List<Message>> getUnreadByReceiverId(@PathVariable Long receiverId) {
        List<Message> messages = messageService.getUnreadByReceiverId(receiverId);
        return Response.success(messages);
    }

    /**
     * 获取未读消息数量
     * @param receiverId 接收者ID
     * @return 未读消息数量
     */
    @GetMapping("/unread-count/{receiverId}")
    public Response<Long> getUnreadCount(@PathVariable Long receiverId) {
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
    public Response<Boolean> markAsRead(@PathVariable Long id) {
        boolean result = messageService.markAsRead(id);
        return Response.success(result);
    }

    /**
     * 标记接收者所有消息为已读
     * @param receiverId 接收者ID
     * @return 是否标记成功
     */
    @PutMapping("/read-all/{receiverId}")
    public Response<Boolean> markAllAsRead(@PathVariable Long receiverId) {
        boolean result = messageService.markAllAsRead(receiverId);
        return Response.success(result);
    }

    /**
     * 获取消息详情
     * @param id 消息ID
     * @return 消息详情
     */
    @GetMapping("/{id}")
    public Response<Message> getById(@PathVariable Long id) {
        Message message = messageService.getById(id);
        return Response.success(message);
    }

    /**
     * 删除消息
     * @param id 消息ID
     * @param userId 用户ID（用于权限校验）
     * @return 是否删除成功
     */
    @DeleteMapping("/{id}")
    public Response<Boolean> delete(@PathVariable Long id, @RequestParam Long userId) {
        boolean result = messageService.deleteMessage(id, userId);
        return Response.success(result);
    }
}
