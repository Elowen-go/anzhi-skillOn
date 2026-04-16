package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.UserCollection;

import java.util.List;

public interface CollectionService extends IService<UserCollection> {
    List<UserCollection> getByUserId(Long userId);
    boolean isCollected(Long userId, Long serviceId);
    boolean addCollection(Long userId, Long serviceId);
    boolean removeCollection(Long userId, Long serviceId);
}
