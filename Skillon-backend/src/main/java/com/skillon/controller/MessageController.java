package com.skillon.controller;

import com.skillon.entity.Message;
import com.skillon.entity.Response;
import com.skillon.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
     * @param message 消息实体或错误信息
     * @return 是否发送成功
     */
    @PostMapping
    public Response<Boolean> send(@RequestBody Message message) {
        boolean result = messageService.sendMessage(message);
        return Response.success(result);
    }

    /**
     * 获取接收者的消息列表
     * @param receiverId 接收者ID或错误信息
     * @return 消息实体列表或错误信息
     */
    @GetMapping("/receiver/{receiverId}")
    public Response<List<Message>> getByReceiverId(@PathVariable Long receiverId) {
        List<Message> messages = messageService.getByReceiverId(receiverId);
        return Response.success(messages);
    }

    /**
     * 获取接收者的未读消息列表
     * @param receiverId 接收者ID或错误信息
     * @return 未读消息实体列表或错误信息
     */
    @GetMapping("/unread/{receiverId}")
    public Response<List<Message>> getUnreadByReceiverId(@PathVariable Long receiverId) {
        List<Message> messages = messageService.getUnreadByReceiverId(receiverId);
        return Response.success(messages);
    }

    /**
     * 标记消息为已读
     * @param id 消息ID或错误信息
     * @return 是否标记成功
     */
    @PutMapping("/read/{id}")
    public Response<Boolean> markAsRead(@PathVariable Long id) {
        boolean result = messageService.markAsRead(id);
        return Response.success(result);
    }

    /**
     * 标记接收者所有消息为已读
     * @param receiverId 接收者ID或错误信息
     * @return 是否标记成功
     */
    @PutMapping("/read-all/{receiverId}")
    public Response<Boolean> markAllAsRead(@PathVariable Long receiverId) {
        boolean result = messageService.markAllAsRead(receiverId);
        return Response.success(result);
    }

    /**
     * 获取消息详情
     * @param id 消息ID或错误信息
     * @return 消息实体或错误信息
     */
    @GetMapping("/{id}")
    public Response<Message> getById(@PathVariable Long id) {
        Message message = messageService.getById(id);
        return Response.success(message);
    }

    /**
     * 删除消息
     * @param id 消息ID或错误信息
     * @return 是否删除成功
     */
    @DeleteMapping("/{id}")
    public Response<Boolean> delete(@PathVariable Long id) {
        boolean result = messageService.removeById(id);
        return Response.success(result);
    }
}
