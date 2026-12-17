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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/alipay")
@Slf4j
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
    @PreAuthorize("isAuthenticated()")
    public Response<String> pay(@PathVariable Long orderId, @AuthenticationPrincipal com.skillon.entity.User currentUser,
                                @RequestHeader(value = "Origin", required = false) String origin) {
        try {
            Order order = orderService.getById(orderId);
            if (order == null) {
                return Response.error("订单不存在");
            }
            if (currentUser == null || !currentUser.getId().equals(order.getUserId())) {
                return Response.error(403, "无权支付该订单");
            }
            if (!Integer.valueOf(OrderStatus.UNPAID).equals(order.getStatus())) {
                return Response.error(400, "当前订单状态不可支付");
            }
            String payForm = alipayService.createPayOrder(order, origin);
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
    public ResponseEntity<Void> returnUrl(@RequestParam(value = "out_trade_no", required = false) String orderNo) {
        Order order = orderNo == null ? null : orderService.getByOrderNo(orderNo);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(alipayService.buildReturnUrl(order == null ? null : order.getId(), null))).build();
    }

    @PostMapping("/sync/{orderId}")
    @PreAuthorize("isAuthenticated()")
    public Response<AlipayService.PaymentResult> sync(@PathVariable Long orderId,
            @AuthenticationPrincipal com.skillon.entity.User currentUser) {
        Order order = orderService.getById(orderId);
        if (order == null) {
            return Response.error(404, "订单不存在");
        }
        if (currentUser == null || !currentUser.getId().equals(order.getUserId())) {
            return Response.error(403, "无权查询该订单支付结果");
        }
        try {
            return Response.success(alipayService.syncPayment(order));
        } catch (IllegalStateException e) {
            log.warn("Alipay payment reconciliation rejected for order {}: {}", orderId, e.getMessage());
            return Response.error(409, e.getMessage());
        } catch (Exception e) {
            log.error("Alipay payment query failed for order {}", orderId, e);
            return Response.error("暂时无法核对支付结果，请勿重复支付，稍后重试查询");
        }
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
                alipayService.confirmPayment(outTradeNo, tradeNo, totalAmount);
            }
            
            return "success";
        } catch (Exception e) {
            log.error("Alipay notify processing failed", e);
            return "fail";
        }
    }
}
