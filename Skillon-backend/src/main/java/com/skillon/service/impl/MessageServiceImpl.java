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
import org.springframework.beans.factory.annotation.Value;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    @Value("${system.user-id}")
    private Long systemUserId;

    @Autowired
    private UserMapper userMapper;

    /**
     * 根据接收者ID获取所有消息
     * @param receiverId 接收者ID
     * @return 消息列表
     */
    @Override
    public List<Message> getByReceiverId(Long receiverId) {
        return list(new LambdaQueryWrapper<Message>()
                .eq(Message::getReceiverId, receiverId)
                .orderByDesc(Message::getCreateTime));
    }
    
    /**
     * 根据接收者ID获取所有未读消息
     * @param receiverId 接收者ID
     * @return 未读消息列表
     */
    @Override
    public List<Message> getUnreadByReceiverId(Long receiverId) {
        return list(new LambdaQueryWrapper<Message>()
                .eq(Message::getReceiverId, receiverId)
                .eq(Message::getStatus, 0)
                .orderByDesc(Message::getCreateTime));
    }
    
    /**
     * 发送消息
     * @param message 消息信息
     * @return 是否成功
     */
    @Override
    public boolean sendMessage(Message message) {
        message.setStatus(0);
        message.setCreateTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());
        return save(message);
    }
    
    /**
     * 标记消息为已读
     * @param id 消息ID
     * @return 是否成功
     */
    @Override
    public boolean markAsRead(Long id) {
        Message message = new Message();
        message.setId(id);
        message.setStatus(1);
        message.setUpdateTime(LocalDateTime.now());
        return updateById(message);
    }
    
    /**
     * 标记所有未读消息为已读
     * @param receiverId 接收者ID
     * @return 是否成功
     */
    @Override
    public boolean markAllAsRead(Long receiverId) {
        return update(new LambdaUpdateWrapper<Message>()
                .eq(Message::getReceiverId, receiverId)
                .eq(Message::getStatus, 0)
                .set(Message::getStatus, 1)
                .set(Message::getUpdateTime, LocalDateTime.now()));
    }
    
    /**
     * 根据接收者ID获取所有消息（分页）
     * @param receiverId 接收者ID
     * @param page 页码
     * @param size 每页数量
     * @param type 消息类型（0-系统消息，1-用户消息）
     * @return 消息列表
     */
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

        List<Message> records = resultPage.getRecords();

        // 批量查询所有相关用户（修复 N+1 问题）
        List<Long> userIds = records.stream()
                .flatMap(msg -> Stream.of(msg.getSenderId(), msg.getReceiverId()))
                .distinct()
                .collect(Collectors.toList());
        Map<Long, User> userMap = userIds.isEmpty() ? Collections.emptyMap() :
                userMapper.selectBatchIds(userIds).stream()
                        .collect(Collectors.toMap(User::getId, u -> u));

        List<MessageDTO> messageDTOs = records.stream()
                .map(message -> {
                    MessageDTO dto = new MessageDTO(message);
                    User sender = userMap.get(message.getSenderId());
                    if (sender != null) {
                        dto.setSenderName(sender.getUsername());
                        dto.setSenderAvatar(sender.getAvatar());
                    }
                    User receiver = userMap.get(message.getReceiverId());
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
    
    /**
     * 根据接收者ID获取未读消息数量
     * @param receiverId 接收者ID
     * @return 未读消息数量
     */
    @Override
    public Long getUnreadCount(Long receiverId) {
        return count(new LambdaQueryWrapper<Message>()
                .eq(Message::getReceiverId, receiverId)
                .eq(Message::getStatus, 0));
    }
    
    /**
     * 发送系统消息
     * @param receiverId 接收者ID
     * @param content 消息内容
     * @param type 消息类型（0-系统消息，1-用户消息）
     * @return 是否成功
     */
    @Override
    public boolean sendSystemMessage(Long receiverId, String content, Integer type) {
        Message message = new Message();
        message.setSenderId(systemUserId);
        message.setReceiverId(receiverId);
        message.setContent(content);
        message.setType(type);
        message.setStatus(0);
        message.setCreateTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());
        return save(message);
    }
    
    /**
     * 删除消息
     * @param id 消息ID
     * @param userId 用户ID
     * @return 是否成功
     */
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
