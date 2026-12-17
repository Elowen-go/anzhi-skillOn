package com.skillon.controller;

import com.skillon.entity.Refund;
import com.skillon.entity.Response;
import com.skillon.service.RefundService;
import com.skillon.service.OrderService;
import com.skillon.entity.Order;
import com.skillon.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.util.List;

/**
 * 退款控制器
 */
@RestController
@RequestMapping("/refunds")
public class RefundController {

    @Autowired
    private RefundService refundService;

    @Autowired
    private OrderService orderService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> applyForRefund(@RequestBody Refund refund, @AuthenticationPrincipal User user) {
        Order order = orderService.getById(refund.getOrderId());
        if (order == null || !user.getId().equals(order.getUserId())) {
            return Response.error(403, "鏃犳潈鐢宠璇ヨ鍗曢€€娆?");
        }
        refund.setUserId(user.getId());
        boolean result = refundService.applyForRefund(refund);
        return result ? Response.success(true) : Response.error(400, "订单当前状态不允许申请退款");
    }

    @GetMapping("/merchant")
    @PreAuthorize("hasRole('MERCHANT')")
    public Response<List<Refund>> getMerchantRefunds(@AuthenticationPrincipal User user) {
        return Response.success(refundService.getByMerchantUserId(user.getId()));
    }

    @PutMapping("/{id}/merchant-response")
    @PreAuthorize("hasRole('MERCHANT')")
    public Response<Boolean> respondToRefund(@PathVariable Long id,
                                             @RequestParam Integer merchantStatus,
                                             @RequestParam(required = false) String merchantNotes,
                                             @AuthenticationPrincipal User user) {
        boolean result = refundService.respondToRefund(id, user.getId(), merchantStatus, merchantNotes);
        return result ? Response.success(true) : Response.error(400, "退款申请已处理或不属于当前商家");
    }

    /**
     * 获取订单退款
     * @param orderId 订单ID或错误信息
     * @return 退款实体或错误信息
     */
    @GetMapping("/order/{orderId}")
    @PreAuthorize("isAuthenticated()")
    public Response<Refund> getByOrderId(@PathVariable Long orderId, @AuthenticationPrincipal User user) {
        Order order = orderService.getById(orderId);
        if (order == null || (!Integer.valueOf(1).equals(user.getRole()) && !user.getId().equals(order.getUserId()))) {
            return Response.error(403, "鏃犳潈璁块棶璇ラ€€娆?");
        }
        Refund refund = refundService.getByOrderId(orderId);
        return Response.success(refund);
    }

    /**
     * 获取用户退款
     * @param userId 用户ID或错误信息
     * @return 退款实体列表或错误信息
     */ 
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN') or #userId == principal.id")
    public Response<List<Refund>> getByUserId(@PathVariable Long userId) {
        List<Refund> refunds = refundService.getByUserId(userId);
        return Response.success(refunds);
    }

    /**
     * 获取退款状态
     * @param status 退款状态或错误信息
     * @return 退款实体列表或错误信息
     */ 
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<List<Refund>> getByStatus(@PathVariable Integer status) {
        List<Refund> refunds = refundService.getByStatus(status);
        return Response.success(refunds);
    }

    /**
     * 处理退款
     * @param id 退款ID或错误信息
     * @param status 退款状态或错误信息
     * @param processingNotes 处理备注或错误信息
     * @return 是否处理成功或错误信息
     */ 
    @PutMapping("/process/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Boolean> processRefund(@PathVariable Long id, @RequestParam Integer status,
                                           @RequestParam(required = false) String processingNotes) {
        boolean result = refundService.processRefund(id, status, processingNotes);
        return result ? Response.success(true) : Response.error(400, "退款状态不允许进行此变更");
    }

    /**
     * 获取退款详情
     * @param id 退款ID或错误信息
     * @return 退款实体或错误信息
     */ 
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Response<Refund> getById(@PathVariable Long id,
                                    @AuthenticationPrincipal User user) {
        Refund refund = refundService.getById(id);
        if (refund == null || (!Integer.valueOf(1).equals(user.getRole())
                && !user.getId().equals(refund.getUserId()))) {
            throw new AccessDeniedException("Unauthorized refund access");
        }
        return Response.success(refund);
    }

    /**
     * 删除退款
     * @param id 退款ID或错误信息
     * @return 是否删除成功或错误信息
     */ 
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Boolean> delete(@PathVariable Long id) {
        boolean result = refundService.removeById(id);
        return Response.success(result);
    }
}
