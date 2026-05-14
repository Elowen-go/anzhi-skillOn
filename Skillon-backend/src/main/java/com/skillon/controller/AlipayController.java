package com.skillon.controller;

import com.alipay.api.AlipayApiException;
import com.alipay.api.internal.util.AlipaySignature;
import com.skillon.config.AlipayConfig;
import com.skillon.entity.Order;
import com.skillon.entity.Response;
import com.skillon.service.AlipayService;
import com.skillon.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/alipay")
public class AlipayController {
    
    private final AlipayService alipayService;
    private final OrderService orderService;
    private final AlipayConfig alipayConfig;
    
    public AlipayController(AlipayService alipayService, OrderService orderService, AlipayConfig alipayConfig) {
        this.alipayService = alipayService;
        this.orderService = orderService;
        this.alipayConfig = alipayConfig;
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
    public String notifyUrl(HttpServletRequest request) {
        try {
            // 获取支付宝回调参数
            Map<String, String> params = new HashMap<>();
            Map<String, String[]> requestParams = request.getParameterMap();
            for (String name : requestParams.keySet()) {
                String[] values = requestParams.get(name);
                String valueStr = "";
                for (int i = 0; i < values.length; i++) {
                    valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
                }
                params.put(name, valueStr);
            }
            
            System.out.println("Alipay notify params: " + params);
            
            // 验证签名
            boolean signVerified = AlipaySignature.rsaCheckV1(params, alipayConfig.getPublicKey(), "UTF-8", "RSA2");
            
            if (!signVerified) {
                System.out.println("Alipay notify sign verification failed");
                return "fail";
            }
            
            // 获取交易状态
            String tradeStatus = params.get("trade_status");
            String outTradeNo = params.get("out_trade_no");
            String tradeNo = params.get("trade_no");
            String totalAmount = params.get("total_amount");
            
            System.out.println("Alipay notify - tradeStatus: " + tradeStatus + ", outTradeNo: " + outTradeNo);
            
            // 交易成功
            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                // 查询订单
                Order order = orderService.getByOrderNo(outTradeNo);
                if (order == null) {
                    System.out.println("Order not found: " + outTradeNo);
                    return "success"; // 返回success，避免支付宝重复通知
                }
                
                // 检查订单是否已支付
                if (order.getStatus() != null && order.getStatus() == 1) {
                    System.out.println("Order already paid: " + outTradeNo);
                    return "success";
                }
                
                // 更新订单状态为待接单
                order.setStatus(2); // 2-待接单
                order.setPaymentMethod(3); // 3-支付宝
                order.setPaymentTime(LocalDateTime.now());
                order.setTradeNo(tradeNo);
                order.setUpdateTime(LocalDateTime.now());
                
                boolean updated = orderService.updateById(order);
                System.out.println("Order updated: " + updated + ", orderNo: " + outTradeNo);
                
                if (updated) {
                    return "success";
                } else {
                    return "fail";
                }
            }
            
            return "success";
        } catch (Exception e) {
            e.printStackTrace();
            return "fail";
        }
    }
}
