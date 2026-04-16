package com.skillon.controller;

import com.skillon.entity.Refund;
import com.skillon.entity.Response;
import com.skillon.service.RefundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 退款控制器
 */
@RestController
@RequestMapping("/api/refunds")
public class RefundController {

    @Autowired
    private RefundService refundService;

    @PostMapping
    public Response<Boolean> applyForRefund(@RequestBody Refund refund) {
        boolean result = refundService.applyForRefund(refund);
        return Response.success(result);
    }

    /**
     * 获取订单退款
     * @param orderId 订单ID或错误信息
     * @return 退款实体或错误信息
     */
    @GetMapping("/order/{orderId}")
    public Response<Refund> getByOrderId(@PathVariable Long orderId) {
        Refund refund = refundService.getByOrderId(orderId);
        return Response.success(refund);
    }

    /**
     * 获取用户退款
     * @param userId 用户ID或错误信息
     * @return 退款实体列表或错误信息
     */ 
    @GetMapping("/user/{userId}")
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
    public Response<Boolean> processRefund(@PathVariable Long id, @RequestParam Integer status, @RequestParam String processingNotes) {
        boolean result = refundService.processRefund(id, status, processingNotes);
        return Response.success(result);
    }

    /**
     * 获取退款详情
     * @param id 退款ID或错误信息
     * @return 退款实体或错误信息
     */ 
    @GetMapping("/{id}")
    public Response<Refund> getById(@PathVariable Long id) {
        Refund refund = refundService.getById(id);
        return Response.success(refund);
    }

    /**
     * 删除退款
     * @param id 退款ID或错误信息
     * @return 是否删除成功或错误信息
     */ 
    @DeleteMapping("/{id}")
    public Response<Boolean> delete(@PathVariable Long id) {
        boolean result = refundService.removeById(id);
        return Response.success(result);
    }
}
