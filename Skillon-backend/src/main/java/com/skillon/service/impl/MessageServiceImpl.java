package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.Message;
import com.skillon.entity.User;
import com.skillon.entity.dto.MessageDTO;
import com.skillon.mapper.MessageMapper;
import com.skillon.mapper.UserMapper;
import com.skillon.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    @Autowired
    private UserMapper userMapper;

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

    @Override
    public Map<String, Object> getMessagesByReceiverId(Long receiverId, Integer page, Integer size, Integer type) {
        LambdaQueryWrapper<Message> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Message::getReceiverId, receiverId);

        if (type != null && type > 0) {
            queryWrapper.eq(Message::getType, type);
        }

        queryWrapper.orderByDesc(Message::getCreateTime);

        Page<Message> messagePage = new Page<>(page, size);
        Page<Message> resultPage = page(messagePage, queryWrapper);

        List<MessageDTO> messageDTOs = resultPage.getRecords().stream()
                .map(message -> {
                    MessageDTO dto = new MessageDTO(message);
                    User sender = userMapper.selectById(message.getSenderId());
                    if (sender != null) {
                        dto.setSenderName(sender.getUsername());
                        dto.setSenderAvatar(sender.getAvatar());
                    }
                    User receiver = userMapper.selectById(message.getReceiverId());
                    if (receiver != null) {
                        dto.setReceiverName(receiver.getUsername());
                    }
                    return dto;
                })
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("records", messageDTOs);
        result.put("total", resultPage.getTotal());
        result.put("size", resultPage.getSize());
        result.put("current", resultPage.getCurrent());
        result.put("pages", resultPage.getPages());

        return result;
    }

    @Override
    public Long getUnreadCount(Long receiverId) {
        return count(new LambdaQueryWrapper<Message>()
                .eq(Message::getReceiverId, receiverId)
                .eq(Message::getStatus, 0));
    }

    @Override
    public boolean sendSystemMessage(Long receiverId, String content, Integer type) {
        Message message = new Message();
        message.setSenderId(1L);
        message.setReceiverId(receiverId);
        message.setContent(content);
        message.setType(type);
        message.setStatus(0);
        message.setCreateTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());
        return save(message);
    }

    @Override
    public boolean deleteMessage(Long id, Long userId) {
        Message message = getById(id);
        if (message == null) {
            return false;
        }
        if (!message.getReceiverId().equals(userId) && !message.getSenderId().equals(userId)) {
            return false;
        }
        return removeById(id);
    }
}
