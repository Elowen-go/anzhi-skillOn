package com.skillon.controller;

import com.skillon.entity.Order;
import com.skillon.entity.Response;
import com.skillon.entity.ServiceEntity;
import com.skillon.entity.User;
import com.skillon.entity.dto.OrderDTO;
import com.skillon.service.OrderService;
import com.skillon.service.ServiceService;
import com.skillon.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;
    private final ServiceService serviceService;
    private final UserService userService;

    public OrderController(OrderService orderService, ServiceService serviceService, UserService userService) {
        this.orderService = orderService;
        this.serviceService = serviceService;
        this.userService = userService;
    }

    /**
     * 创建订单
     * @param order 订单实体或错误信息
     * @return 创建后的订单实体或错误信息
     */
    @PostMapping
    public Response<OrderDTO> createOrder(@RequestBody Order order) {
        Order created = orderService.createOrder(order);
        OrderDTO orderDTO = OrderDTO.fromOrder(created);
        // 获取服务名称
        ServiceEntity service = serviceService.getServiceById(created.getServiceId());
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
    public Response<List<OrderDTO>> getOrdersByUserId(
            @PathVariable Long userId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) Integer status) {
        List<Order> orders = orderService.getOrdersByUserId(userId, page, size, status);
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
        return Response.success(orderDTOs);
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
    public Response<List<OrderDTO>> getOrdersByMerchantId(
            @PathVariable Long merchantId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) Integer status) {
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
        return Response.success(orderDTOs);
    }

    /**
     * 获取订单详情
     * @param orderId 订单ID或错误信息
     * @return 订单实体或错误信息
     */
    @GetMapping("/{orderId}")
    public Response<OrderDTO> getOrderById(@PathVariable Long orderId) {
        Order order = orderService.getOrderById(orderId);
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
     * 更新订单状态
     * @param orderId 订单ID或错误信息
     * @param status 订单状态或错误信息
     * @return 是否更新成功
     */
    @PutMapping("/status/{orderId}")
    public Response<Boolean> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam Integer status) {
        boolean result = orderService.updateOrderStatus(orderId, status);
        return Response.success(result);
    }

    /**
     * 支付订单
     * @param orderId 订单ID或错误信息
     * @param paymentMethod 支付方式或错误信息
     * @return 是否支付成功
     */
    @PutMapping("/pay/{orderId}")
    public Response<Boolean> payOrder(
            @PathVariable Long orderId,
            @RequestParam Integer paymentMethod) {
        boolean result = orderService.payOrder(orderId, paymentMethod);
        return Response.success(result);
    }

    /**
     * 取消订单
     * @param orderId 订单ID或错误信息
     * @return 是否取消成功
     */
    @PutMapping("/cancel/{orderId}")
    public Response<Boolean> cancelOrder(@PathVariable Long orderId) {
        boolean result = orderService.cancelOrder(orderId);
        return Response.success(result);
    }

    /**
     * 完成订单
     * @param orderId 订单ID或错误信息
     * @return 是否完成成功
     */
    @PutMapping("/complete/{orderId}")
    public Response<Boolean> completeOrder(@PathVariable Long orderId) {
        boolean result = orderService.completeOrder(orderId);
        return Response.success(result);
    }
}