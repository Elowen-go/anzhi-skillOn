package com.skillon.controller;

import com.alipay.api.internal.util.AlipaySignature;
import com.skillon.config.AlipayConfig;
import com.skillon.entity.Order;
import com.skillon.entity.User;
import com.skillon.service.AlipayService;
import com.skillon.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlipayControllerTest {
    @Mock private AlipayService alipayService;
    @Mock private OrderService orderService;
    private AlipayController controller;

    @BeforeEach
    void setUp() {
        AlipayConfig config = new AlipayConfig();
        config.setAppId("APP10");
        config.setPublicKey("PUBLIC");
        controller = new AlipayController(alipayService, orderService, config);
    }

    @Test
    void cannotQueryAnotherUsersPayment() {
        when(orderService.getById(10L)).thenReturn(order());
        User user = new User();
        user.setId(999L);
        assertEquals(403, controller.sync(10L, user).getCode());
        verifyNoInteractions(alipayService);
    }

    @Test
    void cannotQueryWithoutAnIdentity() {
        when(orderService.getById(10L)).thenReturn(order());
        assertEquals(403, controller.sync(10L, null).getCode());
        verifyNoInteractions(alipayService);
    }

    @Test
    void ownerCanReconcilePayment() throws Exception {
        Order order = order();
        when(orderService.getById(10L)).thenReturn(order);
        when(alipayService.syncPayment(order)).thenReturn(new AlipayService.PaymentResult(10L, 2, true, "TRADE_SUCCESS"));
        assertTrue(controller.sync(10L, user()).getData().paid());
    }

    @Test
    void settlementConflictIsNotReturnedAsUnpaid() throws Exception {
        Order order = order();
        when(orderService.getById(10L)).thenReturn(order);
        when(alipayService.syncPayment(order)).thenThrow(new IllegalStateException("payment conflict"));
        assertEquals(409, controller.sync(10L, user()).getCode());
    }

    @Test
    void browserReturnUsesHttpRedirectAndNeverSettlesFromQueryParameters() {
        when(orderService.getByOrderNo("ORDER10")).thenReturn(order());
        when(alipayService.buildReturnUrl(10L, null)).thenReturn("http://localhost:5173/user/payment-result?alipayOrderId=10");
        var response = controller.returnUrl("ORDER10");
        assertEquals(302, response.getStatusCode().value());
        assertEquals("http://localhost:5173/user/payment-result?alipayOrderId=10", response.getHeaders().getLocation().toString());
        verify(alipayService, never()).confirmPayment(anyString(), anyString(), anyString());
    }

    @Test
    void signedNotificationUsesTheSameSettlementAsActiveQuery() throws Exception {
        try (var signature = mockStatic(AlipaySignature.class)) {
            signature.when(() -> AlipaySignature.rsaCheckV1(anyMap(), eq("PUBLIC"), eq("UTF-8"), eq("RSA2"))).thenReturn(true);
            assertEquals("success", controller.notifyUrl(notification("APP10")));
            verify(alipayService).confirmPayment("ORDER10", "ALI10", "25.50");
        }
    }

    @Test
    void invalidSignatureCannotChangeOrder() {
        try (var signature = mockStatic(AlipaySignature.class)) {
            assertEquals("fail", controller.notifyUrl(notification("APP10")));
            verifyNoInteractions(alipayService);
        }
    }

    @Test
    void notificationFromAnotherAppCannotChangeOrder() throws Exception {
        try (var signature = mockStatic(AlipaySignature.class)) {
            signature.when(() -> AlipaySignature.rsaCheckV1(anyMap(), eq("PUBLIC"), eq("UTF-8"), eq("RSA2"))).thenReturn(true);
            assertEquals("fail", controller.notifyUrl(notification("OTHER")));
            verifyNoInteractions(alipayService);
        }
    }

    @Test
    void failedNotificationSettlementIsNotAcknowledged() throws Exception {
        try (var signature = mockStatic(AlipaySignature.class)) {
            signature.when(() -> AlipaySignature.rsaCheckV1(anyMap(), eq("PUBLIC"), eq("UTF-8"), eq("RSA2"))).thenReturn(true);
            doThrow(new IllegalStateException("amount mismatch")).when(alipayService).confirmPayment("ORDER10", "ALI10", "25.50");
            assertEquals("fail", controller.notifyUrl(notification("APP10")));
        }
    }

    private MockHttpServletRequest notification(String appId) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        Map.of("app_id", appId, "out_trade_no", "ORDER10", "trade_no", "ALI10",
                "total_amount", "25.50", "trade_status", "TRADE_SUCCESS").forEach(request::addParameter);
        return request;
    }

    private Order order() {
        Order order = new Order();
        order.setId(10L);
        order.setUserId(20L);
        return order;
    }

    private User user() {
        User user = new User();
        user.setId(20L);
        return user;
    }
}
