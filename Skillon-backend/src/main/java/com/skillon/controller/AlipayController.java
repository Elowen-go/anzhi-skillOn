package com.skillon.controller;

import com.alipay.api.AlipayApiException;
import com.alipay.api.internal.util.AlipaySignature;
import com.skillon.config.AlipayConfig;
import com.skillon.entity.Order;
import com.skillon.constant.OrderStatus;
import com.skillon.entity.Response;
import com.skillon.service.AlipayService;
import com.skillon.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/alipay")
@Slf4j
public class AlipayController {
    
    private final AlipayService alipayService;
    private final OrderService orderService;
    private final AlipayConfig alipayConfig;
    @org.springframework.beans.factory.annotation.Value("${alipay.return-url:http://localhost:5173/user/orders}")
    private String alipayReturnUrl;
    
    public AlipayController(AlipayService alipayService, OrderService orderService, AlipayConfig alipayConfig) {
        this.alipayService = alipayService;
        this.orderService = orderService;
        this.alipayConfig = alipayConfig;
    }
    
    @PostMapping("/pay/{orderId}")
    @PreAuthorize("isAuthenticated()")
    public Response<String> pay(@PathVariable Long orderId, @AuthenticationPrincipal com.skillon.entity.User currentUser) {
        try {
            Order order = orderService.getById(orderId);
            if (order == null) {
                return Response.error("订单不存在");
            }
            if (!currentUser.getId().equals(order.getUserId())) {
                return Response.error(403, "无权支付该订单");
            }
            if (!Integer.valueOf(OrderStatus.UNPAID).equals(order.getStatus())) {
                return Response.error(400, "当前订单状态不可支付");
            }
            String payForm = alipayService.createPayOrder(order);
            return Response.success(payForm);
        } catch (AlipayApiException e) {
            log.error("Alipay payment creation failed for order {}", orderId, e);
            return Response.error("支付创建失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected payment creation failure for order {}", orderId, e);
            return Response.error("支付创建失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/return")
    public String returnUrl() {
        String safeUrl = alipayReturnUrl.replace("\\", "\\\\").replace("'", "\\'");
        return "<script>window.location.href='" + safeUrl + "'</script>";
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
            
            // 验证签名
            boolean signVerified = AlipaySignature.rsaCheckV1(params, alipayConfig.getPublicKey(), "UTF-8", "RSA2");
            
            if (!signVerified) {
                log.warn("Alipay notify signature verification failed");
                return "fail";
            }
            
            // 获取交易状态
            String tradeStatus = params.get("trade_status");
            String outTradeNo = params.get("out_trade_no");
            String tradeNo = params.get("trade_no");
            String totalAmount = params.get("total_amount");

            if (!alipayConfig.getAppId().equals(params.get("app_id"))
                    || outTradeNo == null || totalAmount == null || tradeNo == null) {
                return "fail";
            }
            
            // 交易成功
            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                // 查询订单
                Order order = orderService.getByOrderNo(outTradeNo);
                if (order == null) {
                    log.warn("Alipay order not found for callback: {}", outTradeNo);
                    return "success"; // 返回success，避免支付宝重复通知
                }

                if (order.getPrice() == null
                        || new BigDecimal(totalAmount).compareTo(order.getPrice()) != 0) {
                    log.warn("Alipay amount mismatch for order: {}", outTradeNo);
                    return "fail";
                }

                // 已支付订单重复通知直接幂等返回
                if (order.getStatus() != null && order.getStatus() == OrderStatus.WAITING_ACCEPTANCE) {
                    log.info("Alipay duplicate callback for paid order: {}", outTradeNo);
                    return "success";
                }

                if (order.getStatus() != null && order.getStatus() != OrderStatus.UNPAID) {
                    return "fail";
                }
                
                // 更新订单状态为待接单
                order.setStatus(OrderStatus.WAITING_ACCEPTANCE);
                order.setPaymentMethod(3); // 3-支付宝
                order.setPaymentTime(LocalDateTime.now());
                order.setTradeNo(tradeNo);
                order.setUpdateTime(LocalDateTime.now());
                
                boolean updated = orderService.markOrderPaid(order.getId(), 3, tradeNo);
                
                if (updated) {
                    return "success";
                } else {
                    return "fail";
                }
            }
            
            return "success";
        } catch (Exception e) {
            log.error("Alipay notify processing failed", e);
            return "fail";
        }
    }
}
