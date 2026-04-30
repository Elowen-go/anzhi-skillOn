package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.UserCollection;
import com.skillon.mapper.CollectionMapper;
import com.skillon.service.CollectionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CollectionServiceImpl extends ServiceImpl<CollectionMapper, UserCollection> implements CollectionService {

    /**
     * 根据用户ID获取所有收藏的服务
     * @param userId 用户ID
     * @return 收藏的服务列表
     */
    @Override
    public List<UserCollection> getByUserId(Long userId) {
        return list(new LambdaQueryWrapper<UserCollection>()
                .eq(UserCollection::getUserId, userId));
    }

    /**
     * 检查用户是否收藏了指定服务
     * @param userId 用户ID
     * @param serviceId 服务ID
     * @return 是否收藏
     */
    @Override
    public boolean isCollected(Long userId, Long serviceId) {
        return count(new LambdaQueryWrapper<UserCollection>()
                .eq(UserCollection::getUserId, userId)
                .eq(UserCollection::getServiceId, serviceId)) > 0;
    }

    /**
     * 添加用户收藏的服务
     * @param userId 用户ID
     * @param serviceId 服务ID
     * @return 是否添加成功
     */
    @Override
    public boolean addCollection(Long userId, Long serviceId) {
        if (isCollected(userId, serviceId)) {
            return false;
        }
        UserCollection collection = new UserCollection();
        collection.setUserId(userId);
        collection.setServiceId(serviceId);
        collection.setCreateTime(LocalDateTime.now());
        collection.setUpdateTime(LocalDateTime.now());
        return save(collection);
    }

    /**
     * 删除用户收藏的服务
     * @param userId 用户ID
     * @param serviceId 服务ID
     * @return 是否删除成功
     */
    @Override
    public boolean removeCollection(Long userId, Long serviceId) {
        // 使用物理删除，直接删除数据库记录
        return baseMapper.delete(new LambdaQueryWrapper<UserCollection>()
                .eq(UserCollection::getUserId, userId)
                .eq(UserCollection::getServiceId, serviceId)) > 0;
    }
}
