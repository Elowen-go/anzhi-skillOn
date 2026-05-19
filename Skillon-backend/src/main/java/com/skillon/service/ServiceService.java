package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.ServiceEntity;

import java.math.BigDecimal;
import java.util.List;

public interface ServiceService extends IService<ServiceEntity> {
    ServiceEntity createService(ServiceEntity service);
    List<ServiceEntity> getServicesByMerchantId(Long merchantId);
    List<ServiceEntity> getAllServicesByMerchantId(Long merchantId);
    List<ServiceEntity> getServicesByUserId(Long userId);
    List<ServiceEntity> getAllServices();
    List<ServiceEntity> searchServices(String keyword, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice);
    ServiceEntity getServiceById(Long id);
    boolean updateServiceStatus(Long serviceId, Integer status);
    boolean updateServiceStock(Long serviceId, Integer stock);
    
    // 库存操作（乐观锁）
    boolean decreaseStock(Long serviceId);
    boolean increaseStock(Long serviceId);
    
    ServiceEntity updateService(ServiceEntity service);
    boolean deleteService(Long serviceId);
    boolean batchUpdateStatus(List<Long> serviceIds, Integer status);
    boolean batchDelete(List<Long> serviceIds);
}