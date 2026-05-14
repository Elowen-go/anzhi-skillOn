package com.skillon.controller;

import com.alipay.api.AlipayApiException;
import com.skillon.entity.Order;
import com.skillon.entity.Response;
import com.skillon.service.AlipayService;
import com.skillon.service.OrderService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/alipay")
public class AlipayController {
    
    private final AlipayService alipayService;
    private final OrderService orderService;
    
    public AlipayController(AlipayService alipayService, OrderService orderService) {
        this.alipayService = alipayService;
        this.orderService = orderService;
    }
    
    @PostMapping("/pay/{orderId}")
    public Response<String> pay(@PathVariable Long orderId) {
        try {
            Order order = orderService.getById(orderId);
            if (order == null) {
                return Response.error("订单不存在");
            }
            String payForm = alipayService.createPayOrder(order);
            System.out.println("Alipay payForm length: " + (payForm != null ? payForm.length() : 0));
            if (payForm != null && payForm.length() > 0 && payForm.contains("<form")) {
                System.out.println("Alipay form created successfully");
            }
            return Response.success(payForm);
        } catch (AlipayApiException e) {
            e.printStackTrace();
            return Response.error("支付创建失败: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Response.error("支付创建失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/return")
    public String returnUrl() {
        return "<script>window.location.href='http://localhost:5173/user/orders'</script>";
    }
    
    @PostMapping("/notify")
    public String notifyUrl() {
        return "success";
    }
}
