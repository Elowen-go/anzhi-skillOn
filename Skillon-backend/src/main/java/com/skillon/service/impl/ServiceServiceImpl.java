package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.Category;
import com.skillon.entity.Merchant;
import com.skillon.entity.ServiceEntity;
import com.skillon.mapper.ServiceMapper;
import com.skillon.service.CategoryService;
import com.skillon.service.MerchantService;
import com.skillon.service.ServiceService;
import com.skillon.service.ViewCountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
public class ServiceServiceImpl extends ServiceImpl<ServiceMapper, ServiceEntity> implements ServiceService {

    @Autowired
    private MerchantService merchantService;
    
    @Autowired
    private ViewCountService viewCountService;

    @Autowired
    private CategoryService categoryService;

    /**
     * 创建服务
     * @param service 服务实体
     * @return 创建的服务实体
     */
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
    
    /**
     * 根据商户ID获取审核通过的服务列表
     * @param merchantId 商户ID
     * @return 审核通过的服务列表
     */
    @Override
    public List<ServiceEntity> getServicesByMerchantId(Long merchantId) {
        return list(new LambdaQueryWrapper<ServiceEntity>()
                .eq(ServiceEntity::getMerchantId, merchantId)
                .eq(ServiceEntity::getStatus, 1)); // 只查询审核通过的
    }
    
    /**
     * 根据商户ID获取所有服务列表
     * @param merchantId 商户ID
     * @return 所有服务列表
     */
    @Override
    public List<ServiceEntity> getAllServicesByMerchantId(Long merchantId) {
        return list(new LambdaQueryWrapper<ServiceEntity>().eq(ServiceEntity::getMerchantId, merchantId)); // 查询所有状态的服务
    }
    
    /**
     * 获取所有服务列表
     * @return 所有服务列表
     */
    @Override
    public List<ServiceEntity> getAllServices() {
        return list(); // 查询所有服务，包括各种状态
    }
    
    /**
     * 搜索服务
     * @param keyword 搜索关键词（标题或描述）
     * @param categoryId 分类ID（可选）
     * @param minPrice 最低价格（可选）
     * @param maxPrice 最高价格（可选）
     * @return 符合条件的服务列表
     */
    @Override
    public List<ServiceEntity> searchServices(String keyword, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice) {
        LambdaQueryWrapper<ServiceEntity> queryWrapper = new LambdaQueryWrapper<ServiceEntity>();
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.and(wrapper -> wrapper.like(ServiceEntity::getTitle, keyword)
                    .or()
                    .like(ServiceEntity::getDescription, keyword));
        }
        if (categoryId != null) {
            queryWrapper.in(ServiceEntity::getCategoryId, getCategoryAndChildrenIds(categoryId));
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

    private List<Long> getCategoryAndChildrenIds(Long categoryId) {
        Set<Long> result = new HashSet<>();
        result.add(categoryId);

        List<Category> categories = categoryService.list();
        collectChildCategoryIds(categoryId, categories, result);

        return new ArrayList<>(result);
    }

    private void collectChildCategoryIds(Long parentId, List<Category> categories, Set<Long> result) {
        for (Category category : categories) {
            Long currentParentId = category.getParentId();
            if (currentParentId != null && currentParentId.equals(parentId) && result.add(category.getId())) {
                collectChildCategoryIds(category.getId(), categories, result);
            }
        }
    }
    
    /**
     * 根据服务ID获取服务详情
     * @param id 服务ID
     * @return 服务实体或null
     */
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
    
    /**
     * 更新服务状态
     * @param serviceId 服务ID
     * @param status 新状态（0：待审核，1：审核通过，2：审核拒绝）
     * @return 是否更新成功
     */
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
    
    /**
     * 更新服务库存
     * @param serviceId 服务ID
     * @param stock 新库存值
     * @return 是否更新成功
     */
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

    /**
     * 扣减库存（使用乐观锁防止超卖）
     * @param serviceId 服务ID
     * @return 是否扣减成功（false表示并发冲突或库存不足）
     */
    @Override
    public boolean decreaseStock(Long serviceId) {
        ServiceEntity service = getById(serviceId);
        if (service == null || service.getStock() == null || service.getStock() <= 0) {
            return false;
        }
        
        // 使用乐观锁扣减库存：WHERE version = 当前版本 AND stock > 0
        // MyBatis-Plus 会自动在 UPDATE 语句中添加 version 条件
        // 如果 version 不匹配，updateById 返回 false，说明有并发冲突
        int newStock = service.getStock() - 1;
        service.setStock(newStock);
        service.setUpdateTime(LocalDateTime.now());
        
        boolean result = updateById(service); // 这里会自动带上 version 条件
        
        if (!result) {
            log.warn("Optimistic stock decrement failed for serviceId={}, version={}", serviceId, service.getVersion());
        }
        
        return result;
    }

    /**
     * 恢复库存（取消订单时调用）
     * @param serviceId 服务ID
     * @return 是否恢复成功
     */
    @Override
    public boolean increaseStock(Long serviceId) {
        ServiceEntity service = getById(serviceId);
        if (service == null) {
            return false;
        }
        
        int newStock = (service.getStock() != null ? service.getStock() : 0) + 1;
        service.setStock(newStock);
        service.setUpdateTime(LocalDateTime.now());
        
        return updateById(service);
    }
    
    /**
     * 更新服务信息
     * @param service 服务实体
     * @return 更新后的服务实体
     */
    @Override
    public ServiceEntity updateService(ServiceEntity service) {
        service.setUpdateTime(LocalDateTime.now());
        updateById(service);
        return service;
    }
    
    /**
     * 删除服务
     * @param serviceId 服务ID
     * @return 是否删除成功
     */
    @Override
    public boolean deleteService(Long serviceId) {
        // 删除时同时清除浏览次数缓存
        viewCountService.clearServiceViewCount(serviceId);
        return removeById(serviceId);
    }
    
    /**
     * 批量更新服务状态
     * @param serviceIds 服务ID列表
     * @param status 新状态（0：待审核，1：审核通过，2：审核拒绝）
     * @return 是否更新成功
     */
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
    
    /**
     * 批量删除服务
     * @param serviceIds 服务ID列表
     * @return 是否删除成功
     */
    @Override
    public boolean batchDelete(List<Long> serviceIds) {
        // 批量删除时同时清除缓存
        for (Long id : serviceIds) {
            viewCountService.clearServiceViewCount(id);
        }
        return removeByIds(serviceIds);
    }
    
    /**
     * 根据用户ID获取用户所有服务
     * @param userId 用户ID
     * @return 服务实体列表
     */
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
