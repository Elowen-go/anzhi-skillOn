package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.Merchant;
import com.skillon.entity.ServiceEntity;
import com.skillon.mapper.ServiceMapper;
import com.skillon.service.MerchantService;
import com.skillon.service.ServiceService;
import com.skillon.service.ViewCountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ServiceServiceImpl extends ServiceImpl<ServiceMapper, ServiceEntity> implements ServiceService {

    @Autowired
    private MerchantService merchantService;
    
    @Autowired
    private ViewCountService viewCountService;

    @Override
    public ServiceEntity createService(ServiceEntity service) {
        service.setStatus(0); // 待审核
        service.setViewCount(0);
        service.setOrderCount(0);
        service.setRating(BigDecimal.ZERO);
        service.setStock(service.getStock() != null ? service.getStock() : 0);
        service.setIsLimited(service.getIsLimited() != null ? service.getIsLimited() : false);
        service.setCreateTime(LocalDateTime.now());
        service.setUpdateTime(LocalDateTime.now());
        save(service);
        return service;
    }

    @Override
    public List<ServiceEntity> getServicesByMerchantId(Long merchantId) {
        return list(new LambdaQueryWrapper<ServiceEntity>()
                .eq(ServiceEntity::getMerchantId, merchantId)
                .eq(ServiceEntity::getStatus, 1)); // 只查询审核通过的
    }

    @Override
    public List<ServiceEntity> getAllServicesByMerchantId(Long merchantId) {
        return list(new LambdaQueryWrapper<ServiceEntity>().eq(ServiceEntity::getMerchantId, merchantId)); // 查询所有状态的服务
    }

    @Override
    public List<ServiceEntity> getAllServices() {
        return list(); // 查询所有服务，包括各种状态
    }

    @Override
    public List<ServiceEntity> searchServices(String keyword, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice) {
        LambdaQueryWrapper<ServiceEntity> queryWrapper = new LambdaQueryWrapper<ServiceEntity>();
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.like(ServiceEntity::getTitle, keyword).or()
                    .like(ServiceEntity::getDescription, keyword);
        }
        if (categoryId != null) {
            queryWrapper.eq(ServiceEntity::getCategoryId, categoryId);
        }
        if (minPrice != null) {
            queryWrapper.ge(ServiceEntity::getPrice, minPrice);
        }
        if (maxPrice != null) {
            queryWrapper.le(ServiceEntity::getPrice, maxPrice);
        }
        queryWrapper.eq(ServiceEntity::getStatus, 1); // 只查询审核通过的
        return list(queryWrapper);
    }

    @Override
    public ServiceEntity getServiceById(Long id) {
        ServiceEntity service = getById(id);
        if (service != null) {
            // 先在Redis里增加浏览次数
            viewCountService.incrementServiceViewCount(id);
            // 从Redis获取最新的浏览次数增量，加到原有的浏览次数上
            Long redisViewCount = viewCountService.getServiceViewCount(id);
            service.setViewCount(service.getViewCount() + redisViewCount.intValue());
        }
        return service;
    }

    @Override
    public boolean updateServiceStatus(Long serviceId, Integer status) {
        ServiceEntity service = getById(serviceId);
        if (service == null) {
            return false;
        }
        service.setStatus(status);
        service.setUpdateTime(LocalDateTime.now());
        return updateById(service);
    }

    @Override
    public boolean updateServiceStock(Long serviceId, Integer stock) {
        ServiceEntity service = getById(serviceId);
        if (service == null) {
            return false;
        }
        service.setStock(stock);
        service.setUpdateTime(LocalDateTime.now());
        return updateById(service);
    }

    @Override
    public ServiceEntity updateService(ServiceEntity service) {
        service.setUpdateTime(LocalDateTime.now());
        updateById(service);
        return service;
    }

    @Override
    public boolean deleteService(Long serviceId) {
        // 删除时同时清除浏览次数缓存
        viewCountService.clearServiceViewCount(serviceId);
        return removeById(serviceId);
    }

    @Override
    public boolean batchUpdateStatus(List<Long> serviceIds, Integer status) {
        return updateBatchById(serviceIds.stream().map(id -> {
            ServiceEntity service = new ServiceEntity();
            service.setId(id);
            service.setStatus(status);
            service.setUpdateTime(LocalDateTime.now());
            return service;
        }).collect(java.util.stream.Collectors.toList()));
    }

    @Override
    public boolean batchDelete(List<Long> serviceIds) {
        // 批量删除时同时清除缓存
        for (Long id : serviceIds) {
            viewCountService.clearServiceViewCount(id);
        }
        return removeByIds(serviceIds);
    }
    
    @Override
    public List<ServiceEntity> getServicesByUserId(Long userId) {
        // 先通过userId查询商家信息
        Merchant merchant = merchantService.getByUserId(userId);
        if (merchant == null) {
            return java.util.Collections.emptyList();
        }
        // 再通过merchantId查询服务列表
        return getServicesByMerchantId(merchant.getId());
    }
}