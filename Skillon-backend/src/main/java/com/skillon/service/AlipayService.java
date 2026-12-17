package com.skillon.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.domain.AlipayTradeQueryModel;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.skillon.config.AlipayConfig;
import com.skillon.constant.OrderStatus;
import com.skillon.entity.Order;
import com.skillon.entity.ServiceEntity;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.util.Objects;

@Service
@Slf4j
public class AlipayService {
    
    private final AlipayConfig alipayConfig;
    private final ServiceService serviceService;
    private final OrderService orderService;
    
    public AlipayService(AlipayConfig alipayConfig, ServiceService serviceService, OrderService orderService) {
        this.alipayConfig = alipayConfig;
        this.serviceService = serviceService;
        this.orderService = orderService;
    }
    
    public String createPayOrder(Order order) throws AlipayApiException {
        return createPayOrder(order, null);
    }

    public String createPayOrder(Order order, String clientOrigin) throws AlipayApiException {
        if (order.getOrderNo() == null || order.getOrderNo().isBlank()
                || order.getPrice() == null || order.getPrice().signum() <= 0) {
            throw new IllegalStateException("订单编号或金额无效");
        }
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setReturnUrl(buildReturnUrl(order.getId(), clientOrigin));
        request.setNotifyUrl(alipayConfig.getNotifyUrl());
        
        String subject = "技能服务订单";
        if (order.getServiceId() != null) {
            ServiceEntity service = serviceService.getById(order.getServiceId());
            if (service != null && service.getTitle() != null && !service.getTitle().isEmpty()) {
                subject = service.getTitle();
            }
        }
        AlipayTradePagePayModel model = new AlipayTradePagePayModel();
        model.setOutTradeNo(order.getOrderNo());
        model.setTotalAmount(order.getPrice().setScale(2, RoundingMode.UNNECESSARY).toPlainString());
        model.setSubject(subject);
        model.setProductCode("FAST_INSTANT_TRADE_PAY");
        request.setBizModel(model);
        return createClient().pageExecute(request).getBody();
    }

    public record PaymentResult(Long orderId, Integer orderStatus, boolean paid, String tradeStatus) {}

    public PaymentResult syncPayment(Order order) throws AlipayApiException {
        if (hasRecordedPayment(order)) {
            return new PaymentResult(order.getId(), order.getStatus(), true, "TRADE_SUCCESS");
        }
        if (order.getOrderNo() == null || order.getOrderNo().isBlank()) {
            throw new IllegalStateException("订单编号缺失，无法核对支付结果");
        }
        AlipayTradeQueryModel model = new AlipayTradeQueryModel();
        model.setOutTradeNo(order.getOrderNo());
        AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
        request.setBizModel(model);
        // SDK execute verifies the signed response; browser return parameters never settle an order.
        AlipayTradeQueryResponse response = createClient().execute(request);
        if (!response.isSuccess()) {
            if ("ACQ.TRADE_NOT_EXIST".equals(response.getSubCode())) {
                return new PaymentResult(order.getId(), order.getStatus(), false, "TRADE_NOT_EXIST");
            }
            log.warn("Alipay query failed for order {}: {} / {}", order.getId(), response.getCode(), response.getSubCode());
            throw new AlipayApiException("支付宝暂时无法查询交易，请稍后重试");
        }
        if (!Objects.equals(order.getOrderNo(), response.getOutTradeNo())) {
            throw new IllegalStateException("支付宝交易与订单不匹配，请联系客服核实");
        }
        boolean paid = "TRADE_SUCCESS".equals(response.getTradeStatus()) || "TRADE_FINISHED".equals(response.getTradeStatus());
        if (paid) {
            confirmPayment(response.getOutTradeNo(), response.getTradeNo(), response.getTotalAmount());
            order = orderService.getById(order.getId());
        }
        return new PaymentResult(order.getId(), order.getStatus(), paid, response.getTradeStatus());
    }

    public void confirmPayment(String orderNo, String tradeNo, String totalAmount) {
        Order order = orderService.getByOrderNo(orderNo);
        if (order == null || tradeNo == null || tradeNo.isBlank() || totalAmount == null
                || order.getPrice() == null || new BigDecimal(totalAmount).compareTo(order.getPrice()) != 0) {
            throw new IllegalStateException("支付订单或金额校验失败，请联系客服核实");
        }
        if (hasRecordedPayment(order) && tradeNo.equals(order.getTradeNo())) {
            return;
        }
        if (!Integer.valueOf(OrderStatus.UNPAID).equals(order.getStatus())) {
            throw new IllegalStateException("支付宝已收款，但订单状态异常，请勿重复支付并联系客服");
        }
        // Retain the existing Alipay payment-method value for stored-order compatibility.
        if (orderService.markOrderPaid(order.getId(), 3, tradeNo)) {
            return;
        }
        Order latest = orderService.getById(order.getId());
        if (!hasRecordedPayment(latest) || !tradeNo.equals(latest.getTradeNo())) {
            throw new IllegalStateException("支付宝已收款，订单同步未完成，请重试查询或联系客服");
        }
    }

    private boolean hasRecordedPayment(Order order) {
        return order != null && order.getStatus() != null
                && order.getStatus() >= OrderStatus.PAID && order.getStatus() <= OrderStatus.REFUNDED
                && Integer.valueOf(3).equals(order.getPaymentMethod())
                && order.getTradeNo() != null && !order.getTradeNo().isBlank();
    }

    public String buildReturnUrl(Long orderId, String clientOrigin) {
        URI configured = URI.create(alipayConfig.getReturnUrl());
        UriComponentsBuilder builder = UriComponentsBuilder.fromUri(configured);
        if (clientOrigin != null) {
            URI origin = URI.create(clientOrigin);
            // Localhost aliases must keep their login storage, without permitting arbitrary redirects.
            if (isLoopback(configured.getHost()) && isLoopback(origin.getHost())
                    && Objects.equals(configured.getScheme(), origin.getScheme())
                    && (configured.getPort() == origin.getPort()
                        || alipayConfig.getLocalReturnOrigins().contains(clientOrigin))
                    && origin.getUserInfo() == null) {
                builder.host(origin.getHost()).port(origin.getPort());
            }
        }
        if (orderId != null) {
            builder.replaceQueryParam("alipayOrderId", orderId);
        }
        return builder.build().toUriString();
    }

    private boolean isLoopback(String host) {
        return "localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host);
    }

    protected AlipayClient createClient() {
        String publicKey = alipayConfig.getPublicKey();
        if (publicKey != null) {
            publicKey = publicKey.replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "").replaceAll("\\s+", "");
        }
        return new DefaultAlipayClient(alipayConfig.getGatewayUrl(), alipayConfig.getAppId(),
                alipayConfig.getPrivateKey(), "json", "UTF-8", publicKey, "RSA2");
    }
}
