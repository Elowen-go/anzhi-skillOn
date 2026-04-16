package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.Message;
import com.skillon.mapper.MessageMapper;
import com.skillon.service.MessageService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    @Override
    public List<Message> getByReceiverId(Long receiverId) {
        return list(new LambdaQueryWrapper<Message>()
                .eq(Message::getReceiverId, receiverId)
                .orderByDesc(Message::getCreateTime));
    }

    @Override
    public List<Message> getUnreadByReceiverId(Long receiverId) {
        return list(new LambdaQueryWrapper<Message>()
                .eq(Message::getReceiverId, receiverId)
                .eq(Message::getStatus, 0)
                .orderByDesc(Message::getCreateTime));
    }

    @Override
    public boolean sendMessage(Message message) {
        message.setStatus(0);
        message.setCreateTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());
        return save(message);
    }

    @Override
    public boolean markAsRead(Long id) {
        Message message = new Message();
        message.setId(id);
        message.setStatus(1);
        message.setUpdateTime(LocalDateTime.now());
        return updateById(message);
    }

    @Override
    public boolean markAllAsRead(Long receiverId) {
        return update(new LambdaUpdateWrapper<Message>()
                .eq(Message::getReceiverId, receiverId)
                .eq(Message::getStatus, 0)
                .set(Message::getStatus, 1)
                .set(Message::getUpdateTime, LocalDateTime.now()));
    }
}
