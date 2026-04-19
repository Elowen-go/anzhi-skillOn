package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.Message;
import com.skillon.entity.dto.MessageDTO;

import java.util.List;
import java.util.Map;

public interface MessageService extends IService<Message> {
    List<Message> getByReceiverId(Long receiverId);

    List<Message> getUnreadByReceiverId(Long receiverId);

    boolean sendMessage(Message message);

    boolean markAsRead(Long id);

    boolean markAllAsRead(Long receiverId);

    Map<String, Object> getMessagesByReceiverId(Long receiverId, Integer page, Integer size, Integer type);

    Long getUnreadCount(Long receiverId);

    boolean sendSystemMessage(Long receiverId, String content, Integer type);

    boolean deleteMessage(Long id, Long userId);
}
