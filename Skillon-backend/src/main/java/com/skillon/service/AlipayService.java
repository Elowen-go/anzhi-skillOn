package com.skillon.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.skillon.config.AlipayConfig;
import com.skillon.entity.Order;
import com.skillon.entity.ServiceEntity;
import org.springframework.stereotype.Service;

@Service
public class AlipayService {
    
    private final AlipayConfig alipayConfig;
    private final ServiceService serviceService;
    
    public AlipayService(AlipayConfig alipayConfig, ServiceService serviceService) {
        this.alipayConfig = alipayConfig;
        this.serviceService = serviceService;
    }
    
    public String createPayOrder(Order order) throws AlipayApiException {
        String privateKey = alipayConfig.getPrivateKey();
        String publicKey = formatPublicKey(alipayConfig.getPublicKey());
        
        AlipayClient alipayClient = new DefaultAlipayClient(
            alipayConfig.getGatewayUrl(),
            alipayConfig.getAppId(),
            privateKey,
            "json",
            "UTF-8",
            publicKey,
            "RSA2"
        );
        
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setReturnUrl(alipayConfig.getReturnUrl());
        request.setNotifyUrl(alipayConfig.getNotifyUrl());
        
        String subject = "技能服务订单";
        if (order.getServiceId() != null) {
            ServiceEntity service = serviceService.getById(order.getServiceId());
            if (service != null && service.getTitle() != null && !service.getTitle().isEmpty()) {
                subject = service.getTitle();
            }
        }
        subject = subject.replaceAll("[\"\\\\]", "");
        
        String totalAmount = order.getPrice() != null ? 
            String.format("%.2f", order.getPrice().doubleValue()) : "0.00";
        
        String outTradeNo = order.getOrderNo();
        if (outTradeNo == null || outTradeNo.isEmpty()) {
            outTradeNo = "ORDER" + System.currentTimeMillis() + 
                java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
        
        String bizContent = "{" +
            "\"out_trade_no\":\"" + outTradeNo + "\"," +
            "\"total_amount\":\"" + totalAmount + "\"," +
            "\"subject\":\"" + subject + "\"," +
            "\"product_code\":\"FAST_INSTANT_TRADE_PAY\"" +
            "}";
        
        System.out.println("Alipay bizContent: " + bizContent);
        
        request.setBizContent(bizContent);
        
        return alipayClient.pageExecute(request).getBody();
    }
    
    private String formatPublicKey(String publicKey) {
        if (publicKey == null || publicKey.isEmpty()) {
            return publicKey;
        }
        publicKey = publicKey.trim();
        publicKey = publicKey.replace("-----BEGIN PUBLIC KEY-----", "");
        publicKey = publicKey.replace("-----END PUBLIC KEY-----", "");
        publicKey = publicKey.replaceAll("\\s+", "");
        return "-----BEGIN PUBLIC KEY-----\n" + publicKey + "\n-----END PUBLIC KEY-----";
    }
}