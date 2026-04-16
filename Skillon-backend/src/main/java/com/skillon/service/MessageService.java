package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.Message;

import java.util.List;

public interface MessageService extends IService<Message> {
    List<Message> getByReceiverId(Long receiverId);
    List<Message> getUnreadByReceiverId(Long receiverId);
    boolean sendMessage(Message message);
    boolean markAsRead(Long id);
    boolean markAllAsRead(Long receiverId);
}
