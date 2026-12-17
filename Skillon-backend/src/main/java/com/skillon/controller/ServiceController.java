package com.skillon.controller;

import com.skillon.entity.Merchant;
import com.skillon.entity.Response;
import com.skillon.entity.ServiceEntity;
import com.skillon.entity.dto.ServiceDTO;
import com.skillon.service.MerchantService;
import com.skillon.service.ServiceService;
import com.skillon.annotation.RateLimit;
import com.skillon.utils.RankUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.skillon.entity.User;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

/**
 * 服务控制器
 */
@Slf4j
@RestController
@RequestMapping("/service")
public class ServiceController {

    private final ServiceService serviceService;
    private final MerchantService merchantService;
    private final RankUtil rankUtil;

    public ServiceController(ServiceService serviceService, MerchantService merchantService, RankUtil rankUtil) {
        this.serviceService = serviceService;
        this.merchantService = merchantService;
        this.rankUtil = rankUtil;
    }


    /**
     * 创建服务
     * @param service 服务实体或错误信息
     * @return 创建后的服务实体或错误信息
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<ServiceEntity> createService(@RequestBody ServiceEntity service, @AuthenticationPrincipal User user) {
        if (!Integer.valueOf(1).equals(user.getRole())) {
            Merchant merchant = merchantService.getByUserId(user.getId());
            if (merchant == null) return Response.error(403, "未关联商家");
            service.setMerchantId(merchant.getId());
        }
        ServiceEntity created = serviceService.createService(service);
        return Response.success(created);
    }

    /**
     * 获取商户服务列表（只返回审核通过的）
     * @param merchantId 商户ID或错误信息
     * @return 服务实体列表或错误信息
     */
    @GetMapping("/merchant/{merchantId}")
    public Response<List<ServiceEntity>> getServicesByMerchantId(@PathVariable Long merchantId) {
        try {
            List<ServiceEntity> services = serviceService.getServicesByMerchantId(merchantId);
            return Response.success(services);
        } catch (Exception e) {
            log.error("获取商户服务列表失败 merchantId={}: ", merchantId, e);
            return Response.error(500, "获取商户服务列表失败: " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    /**
     * 获取商户所有服务列表（包括各种状态）
     * @param merchantId 商户ID或错误信息
     * @return 服务实体列表或错误信息
     */
    @GetMapping("/merchant/{merchantId}/all")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<List<ServiceEntity>> getAllServicesByMerchantId(@PathVariable Long merchantId,
                                                                      @AuthenticationPrincipal User user) {
        if (!isMerchantOwnerOrAdmin(merchantId, user)) {
            return Response.error(403, "无权查看该商家服务");
        }
        List<ServiceEntity> services = serviceService.getAllServicesByMerchantId(merchantId);
        return Response.success(services);
    }

    /**
     * 搜索服务
     * 限IP限流：60秒内最多20次请求
     * @param keyword 搜索关键词或错误信息
     * @param category 分类ID或错误信息
     * @param minPrice 最低价或错误信息
     * @param maxPrice 最高价或错误信息
     * @param page 页码或错误信息
     * @param size 每页大小或错误信息
     * @param sort 排序方式或错误信息
     * @return 服务实体列表或错误信息
     */
    @GetMapping("/search")
    @RateLimit(window = 60, limit = 20)
    public Response<Map<String, Object>> searchServices(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String priceRange,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size,
            @RequestParam(required = false) String sort) {
        // 转换分类参数
        Long categoryId = null;
        if (category != null && !category.isEmpty()) {
            try {
                categoryId = Long.parseLong(category);
            } catch (NumberFormatException e) {
                // 忽略无效的分类参数
            }
        }
        
        // 解析价格范围
        BigDecimal minPrice = null;
        BigDecimal maxPrice = null;
        if (priceRange != null && !priceRange.isEmpty()) {
            String[] parts = priceRange.split("-");
            if (parts.length == 2) {
                try {
                    minPrice = new BigDecimal(parts[0]);
                    maxPrice = new BigDecimal(parts[1]);
                } catch (NumberFormatException e) {
                    // 忽略无效的价格范围
                }
            }
        }
        
        List<ServiceEntity> services = serviceService.searchServices(keyword, categoryId, minPrice, maxPrice);
        
        // 根据sort参数排序
        if (sort != null && !sort.isEmpty()) {
            services = sortServices(services, sort);
        }
        
        // 处理分页
        page = Math.max(page, 1);
        size = Math.max(1, Math.min(size, 100));
        int total = services.size();
        int start = (page - 1) * size;
        int end = Math.min(start + size, total);
        List<ServiceEntity> paginatedServices = start < total ? services.subList(start, end) : java.util.Collections.emptyList();
        
        // 转换为DTO并添加商家信息
        List<ServiceDTO> serviceDTOs = paginatedServices.stream().map(service -> {
            ServiceDTO dto = new ServiceDTO(service);
            // 添加商家信息
            if (service.getMerchantId() != null) {
                Merchant merchant = merchantService.getById(service.getMerchantId());
                if (merchant != null) {
                    dto.setMerchantName(merchant.getMerchantName());
                    dto.setMerchantAvatar(merchant.getLogo());
                    dto.setMerchantUserId(merchant.getUserId());
                }
            }
            return dto;
        }).collect(Collectors.toList());
        
        // 构建响应对象
        Map<String, Object> response = new HashMap<>();
        response.put("data", serviceDTOs);
        response.put("total", total);
        
        return Response.success(response);
    }

    /**
     * 获取服务详情
     * @param id 服务ID或错误信息
     * @return 服务实体或错误信息
     */
    @GetMapping("/{id}")
    public Response<ServiceDTO> getServiceById(@PathVariable String id) {
        Long serviceId = Long.parseLong(id);
        try {
            ServiceEntity service = serviceService.getServiceById(serviceId);
            if (service == null) return Response.error(404, "服务不存在");
            ServiceDTO dto = new ServiceDTO(service);
            if (service.getMerchantId() != null) {
                Merchant merchant = merchantService.getById(service.getMerchantId());
                if (merchant != null) {
                    dto.setMerchantName(merchant.getMerchantName());
                    dto.setMerchantAvatar(merchant.getLogo());
                    dto.setMerchantUserId(merchant.getUserId());
                }
            }
            return Response.success(dto);
        } catch (Exception e) {
            log.error("服务详情查询失败 id={}: ", id, e);
            return Response.error(500, "服务详情查询失败: " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    /**
     * 按状态更新服务状态
     * @param serviceId 服务ID或错误信息
     * @param status 服务状态或错误信息
     * @return 是否更新成功或错误信息
     */
    @PutMapping("/status/{serviceId}")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<Boolean> updateServiceStatus(
            @PathVariable Long serviceId,
            @RequestParam Integer status,
            @AuthenticationPrincipal User user) {
        if (!canManage(serviceId, user)) return Response.error(403, "无权修改该服务");
        if (status == null || status < 0 || status > 2) return Response.error(400, "服务状态不合法");
        boolean result = serviceService.updateServiceStatus(serviceId, status);
        return Response.success(result);
    }

    /**
     * 更新服务库存
     * @param serviceId 服务ID
     * @return 是否更新成功
     */
    @PutMapping("/stock/{serviceId}")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<Boolean> updateServiceStock(
            @PathVariable Long serviceId,
            @RequestBody java.util.Map<String, Integer> request,
            @AuthenticationPrincipal User user) {
        if (!canManage(serviceId, user)) return Response.error(403, "无权修改该服务");
        Integer stock = request.get("stock");
        if (stock == null || stock < 0) return Response.error(400, "库存不能为负数");
        boolean result = serviceService.updateServiceStock(serviceId, stock);
        return Response.success(result);
    }

    /**
     * 批量更新服务状态
     * @param serviceIds 服务ID列表
     * @param status 服务状态
     * @return 是否更新成功
     */
    @PutMapping("/batch/status")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<Boolean> batchUpdateStatus(
            @RequestBody List<Long> serviceIds,
            @RequestParam Integer status,
            @AuthenticationPrincipal User user) {
        if (!serviceIds.stream().allMatch(id -> canManage(id, user))) return Response.error(403, "包含无权修改的服务");
        if (status == null || status < 0 || status > 2) return Response.error(400, "服务状态不合法");
        boolean result = serviceService.batchUpdateStatus(serviceIds, status);
        return Response.success(result);
    }

    /**
     * 批量删除服务
     * @param serviceIds 服务ID列表
     * @return 是否删除成功
     */
    @DeleteMapping("/batch")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<Boolean> batchDelete(@RequestBody List<Long> serviceIds, @AuthenticationPrincipal User user) {
        if (!serviceIds.stream().allMatch(id -> canManage(id, user))) return Response.error(403, "包含无权删除的服务");
        boolean result = serviceService.batchDelete(serviceIds);
        return Response.success(result);
    }

    /**
     * 更新服务
     * @param serviceId 服务ID或错误信息
     * @param service 服务实体或错误信息
     * @return 更新后的服务实体或错误信息
     */
    @PutMapping("/{serviceId}")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<ServiceEntity> updateService(@PathVariable Long serviceId, @RequestBody ServiceEntity service, @AuthenticationPrincipal User user) {
        if (!canManage(serviceId, user)) return Response.error(403, "无权修改该服务");
        ServiceEntity existing = serviceService.getServiceById(serviceId);
        service.setId(serviceId);
        service.setMerchantId(existing.getMerchantId());
        ServiceEntity updated = serviceService.updateService(service);
        return Response.success(updated);
    }

    /**
     * 删除服务
     * @param serviceId 服务ID或错误信息
     * @return 是否删除成功或错误信息
     */
    @DeleteMapping("/{serviceId}")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<Boolean> deleteService(@PathVariable Long serviceId, @AuthenticationPrincipal User user) {
        if (!canManage(serviceId, user)) return Response.error(403, "无权删除该服务");
        boolean result = serviceService.deleteService(serviceId);
        return Response.success(result);
    }
    
    /**
     * 根据用户ID获取服务列表
     * @param userId 用户ID
     * @return 服务实体列表
     */
    @GetMapping("/user/{userId}")
    public Response<List<ServiceEntity>> getServicesByUserId(@PathVariable Long userId) {
        List<ServiceEntity> services = serviceService.getServicesByUserId(userId);
        return Response.success(services);
    }

    /**
     * 获取所有服务列表（包括各种状态）
     * @param page 页码
     * @param size 每页大小
     * @param status 服务状态
     * @return 服务实体列表
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<java.util.Map<String, Object>> getAllServices(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        List<ServiceEntity> services = serviceService.getAllServices();
        
        // 按状态筛选
        if (status != null) {
            services = services.stream().filter(service -> service.getStatus() == status).collect(Collectors.toList());
        }
        
        // 处理分页
        page = Math.max(page, 1);
        size = Math.max(1, Math.min(size, 100));
        int total = services.size();
        int start = (page - 1) * size;
        int end = Math.min(start + size, total);
        List<ServiceEntity> paginatedServices = start < total ? services.subList(start, end) : java.util.Collections.emptyList();
        
        // 构建响应对象
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("data", paginatedServices);
        response.put("total", total);
        
        return Response.success(response);
    }

    /**
     * 审核通过服务
     * @param id 服务ID
     * @return 是否审核通过成功
     */
    @PutMapping("/audit/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Boolean> approveService(@PathVariable Long id) {
        boolean result = serviceService.updateServiceStatus(id, 1);
        return Response.success(result);
    }

    /**
     * 审核拒绝服务
     * @param id 服务ID
     * @param reason 拒绝原因
     * @return 是否审核拒绝成功
     */
    @PutMapping("/audit/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Boolean> rejectService(@PathVariable Long id, @RequestParam(required = false) String reason) {
        boolean result = serviceService.updateServiceStatus(id, 2);
        return Response.success(result);
    }
    
    /**
     * 获取热门服务TOP N
     * 限IP限流：60秒内最多30次请求
     * @param topN 前N名，默认10
     * @return 热门服务列表
     */
    @GetMapping("/hot")
    @RateLimit(window = 60, limit = 30)
    public Response<List<ServiceDTO>> getHotServices(@RequestParam(required = false, defaultValue = "10") Integer topN) {
        List<Long> ids = rankUtil.getHotServiceIds(topN);
        List<ServiceDTO> services = ids.stream()
                .map(id -> serviceService.getServiceById(id))
                .filter(service -> service != null && service.getStatus() == 1) // 只返回审核通过的服务
                .map(service -> {
                    ServiceDTO dto = new ServiceDTO(service);
                    // 添加商家信息
                    if (service.getMerchantId() != null) {
                        Merchant merchant = merchantService.getById(service.getMerchantId());
                        if (merchant != null) {
                            dto.setMerchantName(merchant.getMerchantName());
                            dto.setMerchantAvatar(merchant.getLogo());
                        }
                    }
                    return dto;
                })
                .collect(Collectors.toList());
        return Response.success(services);
    }

    /**
     * 根据sort参数对服务列表进行排序
     * @param services 服务列表
     * @param sort 排序方式
     * @return 排序后的服务列表
     */
    private boolean canManage(Long serviceId, User user) {
        if (user == null) return false;
        if (Integer.valueOf(1).equals(user.getRole())) return true;
        ServiceEntity service = serviceService.getServiceById(serviceId);
        if (service == null || service.getMerchantId() == null) return false;
        Merchant merchant = merchantService.getById(service.getMerchantId());
        return merchant != null && user.getId().equals(merchant.getUserId());
    }

    private boolean isMerchantOwnerOrAdmin(Long merchantId, User user) {
        if (user == null) return false;
        if (Integer.valueOf(1).equals(user.getRole())) return true;
        Merchant merchant = merchantService.getByUserId(user.getId());
        return merchant != null && merchantId != null && merchantId.equals(merchant.getId());
    }

    private List<ServiceEntity> sortServices(List<ServiceEntity> services, String sort) {
        if (services == null || services.isEmpty()) {
            return services;
        }
        
        return services.stream().sorted((s1, s2) -> {
            switch (sort) {
                case "price-asc":
                    // 价格升序
                    return s1.getPrice().compareTo(s2.getPrice());
                case "price-desc":
                    // 价格降序
                    return s2.getPrice().compareTo(s1.getPrice());
                case "sales-desc":
                    // 销量降序
                    Integer sales1 = s1.getOrderCount() != null ? s1.getOrderCount() : 0;
                    Integer sales2 = s2.getOrderCount() != null ? s2.getOrderCount() : 0;
                    return sales2.compareTo(sales1);
                case "rating-desc":
                    // 评分降序
                    BigDecimal rating1 = s1.getRating() != null ? s1.getRating() : BigDecimal.ZERO;
                    BigDecimal rating2 = s2.getRating() != null ? s2.getRating() : BigDecimal.ZERO;
                    return rating2.compareTo(rating1);
                case "newest":
                    // 最新发布，按创建时间降序
                    if (s1.getCreateTime() == null) return 1;
                    if (s2.getCreateTime() == null) return -1;
                    return s2.getCreateTime().compareTo(s1.getCreateTime());
                default:
                    // 默认排序
                    return 0;
            }
        }).collect(Collectors.toList());
    }
}
