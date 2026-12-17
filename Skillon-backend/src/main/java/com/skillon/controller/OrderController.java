package com.skillon.controller;

import com.skillon.entity.Order;
import com.skillon.entity.Response;
import com.skillon.entity.ServiceEntity;
import com.skillon.entity.User;
import com.skillon.entity.dto.OrderDTO;
import com.skillon.service.OrderService;
import com.skillon.service.ServiceService;
import com.skillon.service.UserService;
import com.skillon.service.MerchantService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;
    private final ServiceService serviceService;
    private final UserService userService;
    private final MerchantService merchantService;

    public OrderController(OrderService orderService, ServiceService serviceService, UserService userService, MerchantService merchantService) {
        this.orderService = orderService;
        this.serviceService = serviceService;
        this.userService = userService;
        this.merchantService = merchantService;
    }

    /**
     * 创建订单
     * @param order 订单实体或错误信息
     * @return 创建后的订单实体或错误信息
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public Response<OrderDTO> createOrder(@RequestBody Order order, @AuthenticationPrincipal User currentUser) {
        if (order.getServiceId() == null) {
            return Response.error(400, "服务不能为空");
        }
        ServiceEntity service = serviceService.getServiceById(order.getServiceId());
        if (service == null || service.getStatus() == null || service.getStatus() != 1) {
            return Response.error(400, "服务不存在或未上架");
        }
        if (order.getServiceTime() == null || !order.getServiceTime().isAfter(LocalDateTime.now())) {
            return Response.error(400, "服务时间必须晚于当前时间");
        }
        if (order.getContactName() == null || order.getContactName().isBlank()
                || order.getContactPhone() == null || order.getContactPhone().isBlank()) {
            return Response.error(400, "联系人和联系电话不能为空");
        }
        order.setUserId(currentUser.getId());
        order.setMerchantId(service.getMerchantId());
        Order created = orderService.createOrder(order);
        OrderDTO orderDTO = OrderDTO.fromOrder(created);
        // 获取服务名称
        service = serviceService.getServiceById(created.getServiceId());
        if (service != null) {
            orderDTO.setServiceName(service.getTitle());
        }
        return Response.success(orderDTO);
    }

    /**
     * 获取用户订单列表
     * @param userId 用户ID或错误信息
     * @param page 页码
     * @param size 每页大小
     * @param status 订单状态
     * @return 订单实体列表或错误信息
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN') or #userId == principal.id")
    public Response<java.util.Map<String, Object>> getOrdersByUserId(
            @PathVariable Long userId,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        if (!isValidPage(page, size)) {
            return Response.error(400, "page must be >= 1 and size must be between 1 and 100");
        }
        long total = orderService.countOrdersByUserId(userId, status);
        List<Order> paginatedOrders = orderService.getOrdersByUserId(userId, page, size, status);
        
        // 转换为DTO
        List<OrderDTO> orderDTOs = paginatedOrders.stream().map(order -> {
            OrderDTO dto = OrderDTO.fromOrder(order);
            // 获取服务名称
            ServiceEntity service = serviceService.getServiceById(order.getServiceId());
            if (service != null) {
                dto.setServiceName(service.getTitle());
            }
            // 获取用户名称
            User user = userService.getById(order.getUserId());
            if (user != null) {
                dto.setUserName(user.getUsername() != null ? user.getUsername() : user.getNickname());
            }
            return dto;
        }).collect(Collectors.toList());
        
        // 构建响应对象
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("records", orderDTOs);
        response.put("total", total);
        
        return Response.success(response);
    }

    /**
     * 获取商家订单列表
     * @param merchantId 商家ID或错误信息
     * @param page 页码
     * @param size 每页大小
     * @param status 订单状态
     * @return 订单实体列表或错误信息
     */
    @GetMapping("/merchant/{merchantId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MERCHANT')")
    public Response<java.util.Map<String, Object>> getOrdersByMerchantId(
            @PathVariable Long merchantId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) Integer status,
            @AuthenticationPrincipal User currentUser) {
        if (page == null) page = 1;
        if (size == null) size = 10;
        if (!isValidPage(page, size)) {
            return Response.error(400, "page must be >= 1 and size must be between 1 and 100");
        }
        if (!isAdmin(currentUser)) {
            var merchant = merchantService.getByUserId(currentUser.getId());
            if (merchant == null || !merchantId.equals(merchant.getId())) {
                return Response.error(403, "无权访问该商家订单");
            }
        }
        List<Order> orders = orderService.getOrdersByMerchantId(merchantId, page, size, status);
        List<OrderDTO> orderDTOs = orders.stream().map(order -> {
            OrderDTO dto = OrderDTO.fromOrder(order);
            // 获取服务名称
            ServiceEntity service = serviceService.getServiceById(order.getServiceId());
            if (service != null) {
                dto.setServiceName(service.getTitle());
            }
            // 获取用户名称
            User user = userService.getById(order.getUserId());
            if (user != null) {
                dto.setUserName(user.getUsername() != null ? user.getUsername() : user.getNickname());
            }
            return dto;
        }).collect(Collectors.toList());
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("records", orderDTOs);
        response.put("total", orderService.countOrdersByMerchantId(merchantId, status));
        return Response.success(response);
    }

    /**
     * 获取订单详情
     * @param orderId 订单ID或错误信息
     * @return 订单实体或错误信息
     */
    @GetMapping("/{orderId}")
    @PreAuthorize("isAuthenticated()")
    public Response<OrderDTO> getOrderById(@PathVariable Long orderId, @AuthenticationPrincipal User currentUser) {
        Order order = orderService.getOrderById(orderId);
        if (order == null) {
            return Response.error(404, "订单不存在");
        }
        if (!isOrderParticipant(order, currentUser)) {
            return Response.error(403, "无权访问该订单");
        }
        OrderDTO orderDTO = OrderDTO.fromOrder(order);
        // 获取服务名称
        ServiceEntity service = serviceService.getServiceById(order.getServiceId());
        if (service != null) {
            orderDTO.setServiceName(service.getTitle());
        }
        // 获取用户名称
        User user = userService.getById(order.getUserId());
        if (user != null) {
            orderDTO.setUserName(user.getUsername() != null ? user.getUsername() : user.getNickname());
        }
        return Response.success(orderDTO);
    }

    /**
     * 根据订单号获取订单详情，供订单通知跳转使用。
     */
    @GetMapping("/no/{orderNo}")
    @PreAuthorize("isAuthenticated()")
    public Response<OrderDTO> getOrderByNo(@PathVariable String orderNo, @AuthenticationPrincipal User currentUser) {
        Order order = orderService.getByOrderNo(orderNo);
        if (order == null) {
            return Response.error(404, "订单不存在");
        }
        if (!isOrderParticipant(order, currentUser)) {
            return Response.error(403, "无权访问该订单");
        }
        OrderDTO orderDTO = OrderDTO.fromOrder(order);
        ServiceEntity service = serviceService.getServiceById(order.getServiceId());
        if (service != null) {
            orderDTO.setServiceName(service.getTitle());
        }
        User user = userService.getById(order.getUserId());
        if (user != null) {
            orderDTO.setUserName(user.getUsername() != null ? user.getUsername() : user.getNickname());
        }
        return Response.success(orderDTO);
    }

    /**
     * 更新订单状态
     * @param orderId 订单ID或错误信息
     * @param status 订单状态或错误信息
     * @return 是否更新成功
     */
    @PutMapping("/status/{orderId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MERCHANT')")
    public Response<Boolean> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam Integer status,
            @AuthenticationPrincipal User currentUser) {
        Order order = orderService.getOrderById(orderId);
        if (order == null || (!isAdmin(currentUser) && !isMerchantOwner(order, currentUser))) {
            return Response.error(403, "无权更新该订单");
        }
        boolean result = orderService.updateOrderStatus(orderId, status, currentUser.getRole());
        return result ? Response.success(true) : Response.error(400, "订单状态不允许进行此变更");
    }

    @PutMapping("/reject/{orderId}")
    @PreAuthorize("hasRole('MERCHANT')")
    public Response<Boolean> rejectOrder(@PathVariable Long orderId, @AuthenticationPrincipal User currentUser) {
        Order order = orderService.getOrderById(orderId);
        if (order == null || !isMerchantOwner(order, currentUser)) {
            return Response.error(403, "无权拒绝该订单");
        }
        boolean result = orderService.rejectOrder(orderId);
        return result ? Response.success(true) : Response.error(400, "只有待接单订单可以拒绝");
    }

    /**
     * 支付订单
     * @param orderId 订单ID或错误信息
     * @param paymentMethod 支付方式或错误信息
     * @return 是否支付成功
     */
    @PutMapping("/pay/{orderId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
    public Response<Boolean> payOrder(
            @PathVariable Long orderId,
            @RequestParam Integer paymentMethod,
            @AuthenticationPrincipal User currentUser) {
        Order order = orderService.getOrderById(orderId);
        if (order == null || (!isAdmin(currentUser) && !currentUser.getId().equals(order.getUserId()))) {
            return Response.error(403, "无权支付该订单");
        }
        boolean result = orderService.markOrderPaid(orderId, paymentMethod, null);
        return result ? Response.success(true) : Response.error(400, "订单当前状态不允许支付");
    }

    /**
     * 取消订单
     * @param orderId 订单ID或错误信息
     * @return 是否取消成功
     */
    @PutMapping("/cancel/{orderId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
    public Response<Boolean> cancelOrder(@PathVariable Long orderId, @AuthenticationPrincipal User currentUser) {
        Order order = orderService.getOrderById(orderId);
        if (order == null || (!isAdmin(currentUser) && !currentUser.getId().equals(order.getUserId()))) {
            return Response.error(403, "无权取消该订单");
        }
        boolean result = orderService.cancelOrder(orderId, isAdmin(currentUser));
        return result ? Response.success(true) : Response.error(400, "订单当前状态不允许取消");
    }

    /**
     * 完成订单
     * @param orderId 订单ID或错误信息
     * @return 是否完成成功
     */
    @PutMapping("/complete/{orderId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
    public Response<Boolean> completeOrder(@PathVariable Long orderId, @AuthenticationPrincipal User currentUser) {
        Order order = orderService.getOrderById(orderId);
        if (order == null || (!isAdmin(currentUser) && !currentUser.getId().equals(order.getUserId()))) {
            return Response.error(403, "无权完成该订单");
        }
        boolean result = orderService.completeOrder(orderId);
        return result ? Response.success(true) : Response.error(400, "订单当前状态不允许确认完成");
    }
    
    /**
     * 获取所有订单（管理员使用）
     * @param page 页码
     * @param size 每页大小
     * @param status 订单状态
     * @return 订单实体列表或错误信息
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<java.util.Map<String, Object>> getAllOrders(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        if (!isValidPage(page, size)) {
            return Response.error(400, "page must be >= 1 and size must be between 1 and 100");
        }
        QueryWrapper<Order> query = new QueryWrapper<>();
        if (status != null) {
            query.eq("status", status);
        }
        query.orderByDesc("create_time");
        IPage<Order> orderPage = orderService.page(new Page<>(page, size), query);
        List<Order> paginatedOrders = orderPage.getRecords();
        
        // 转换为DTO
        List<OrderDTO> orderDTOs = paginatedOrders.stream().map(order -> {
            OrderDTO dto = OrderDTO.fromOrder(order);
            // 获取服务名称
            ServiceEntity service = serviceService.getServiceById(order.getServiceId());
            if (service != null) {
                dto.setServiceName(service.getTitle());
            }
            // 获取用户名称
            User user = userService.getById(order.getUserId());
            if (user != null) {
                dto.setUserName(user.getUsername() != null ? user.getUsername() : user.getNickname());
            }
            return dto;
        }).collect(Collectors.toList());
        
        // 构建响应对象
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("data", orderDTOs);
        response.put("total", orderPage.getTotal());
        
        return Response.success(response);
    }

    private boolean isAdmin(User user) {
        return user != null && Integer.valueOf(1).equals(user.getRole());
    }

    private boolean isValidPage(Integer page, Integer size) {
        return page != null && size != null && page >= 1 && size >= 1 && size <= 100;
    }

    private boolean isMerchantOwner(Order order, User user) {
        if (user == null || order == null) {
            return false;
        }
        var merchant = merchantService.getByUserId(user.getId());
        return merchant != null && merchant.getId().equals(order.getMerchantId());
    }

    private boolean isOrderParticipant(Order order, User user) {
        return isAdmin(user)
                || (user != null && user.getId().equals(order.getUserId()))
                || isMerchantOwner(order, user);
    }
}
