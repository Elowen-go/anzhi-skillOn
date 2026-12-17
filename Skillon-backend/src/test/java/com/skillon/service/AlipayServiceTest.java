package com.skillon.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.skillon.config.AlipayConfig;
import com.skillon.constant.OrderStatus;
import com.skillon.entity.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlipayServiceTest {
    @Mock private AlipayClient client;
    @Mock private ServiceService serviceService;
    @Mock private OrderService orderService;
    private AlipayConfig config;
    private AlipayService service;

    @BeforeEach
    void setUp() {
        config = new AlipayConfig();
        config.setReturnUrl("http://localhost:5173/user/payment-result");
        config.setNotifyUrl("https://callback.example.com/alipay/notify");
        service = spy(new AlipayService(config, serviceService, orderService));
    }

    @ParameterizedTest
    @ValueSource(strings = {"TRADE_SUCCESS", "TRADE_FINISHED"})
    void queryRecoversPaidOrderWithoutNotification(String status) throws Exception {
        Order order = order(OrderStatus.UNPAID);
        queryResponse(status);
        when(orderService.getByOrderNo("ORDER10")).thenReturn(order);
        when(orderService.markOrderPaid(10L, 3, "ALI10")).thenAnswer(invocation -> {
            order.setStatus(OrderStatus.WAITING_ACCEPTANCE);
            order.setTradeNo("ALI10");
            order.setPaymentMethod(3);
            return true;
        });
        when(orderService.getById(10L)).thenReturn(order);

        AlipayService.PaymentResult result = service.syncPayment(order);

        assertTrue(result.paid());
        assertEquals(OrderStatus.WAITING_ACCEPTANCE, result.orderStatus());
        verify(orderService).markOrderPaid(10L, 3, "ALI10");
    }

    @ParameterizedTest
    @ValueSource(strings = {"WAIT_BUYER_PAY", "TRADE_CLOSED"})
    void pendingAndClosedTradesNeverSettleAnOrder(String status) throws Exception {
        queryResponse(status);
        assertFalse(service.syncPayment(order(0)).paid());
        verifyNoInteractions(orderService);
    }

    @Test
    void absentTradeRemainsUnpaid() throws Exception {
        AlipayTradeQueryResponse response = queryResponse(null);
        response.setCode("40004");
        response.setSubCode("ACQ.TRADE_NOT_EXIST");
        assertEquals("TRADE_NOT_EXIST", service.syncPayment(order(0)).tradeStatus());
        verifyNoInteractions(orderService);
    }

    @Test
    void gatewayFailureIsNotShownAsUnpaid() throws Exception {
        AlipayTradeQueryResponse response = queryResponse(null);
        response.setCode("40004");
        response.setSubCode("ACQ.SYSTEM_ERROR");
        assertThrows(AlipayApiException.class, () -> service.syncPayment(order(0)));
        verifyNoInteractions(orderService);
    }

    @Test
    void rejectsWrongOrderReturnedByGateway() throws Exception {
        queryResponse("TRADE_SUCCESS").setOutTradeNo("OTHER");
        assertThrows(IllegalStateException.class, () -> service.syncPayment(order(0)));
        verifyNoInteractions(orderService);
    }

    @Test
    void rejectsWrongAmount() throws Exception {
        queryResponse("TRADE_SUCCESS").setTotalAmount("0.01");
        when(orderService.getByOrderNo("ORDER10")).thenReturn(order(0));
        assertThrows(IllegalStateException.class, () -> service.syncPayment(order(0)));
        verify(orderService, never()).markOrderPaid(anyLong(), anyInt(), anyString());
    }

    @Test
    void canceledOrderCannotBeRevivedEvenWhenGatewayHasReceivedPayment() throws Exception {
        queryResponse("TRADE_SUCCESS");
        when(orderService.getByOrderNo("ORDER10")).thenReturn(order(OrderStatus.CANCELLED));
        assertThrows(IllegalStateException.class, () -> service.syncPayment(order(OrderStatus.CANCELLED)));
        verify(orderService, never()).markOrderPaid(anyLong(), anyInt(), anyString());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5, 6, 7, 8})
    void lateNotificationsDoNotRegressPaidOrderStatus(int status) {
        Order order = recordedPayment(status);
        when(orderService.getByOrderNo("ORDER10")).thenReturn(order);
        service.confirmPayment("ORDER10", "ALI10", "25.50");
        assertEquals(status, order.getStatus());
        verify(orderService, never()).markOrderPaid(anyLong(), anyInt(), anyString());
    }

    @Test
    void recordedPaymentDoesNotNeedGatewayAgain() throws Exception {
        assertTrue(service.syncPayment(recordedPayment(OrderStatus.IN_SERVICE)).paid());
        verifyNoInteractions(client, orderService);
    }

    @Test
    void duplicateCallbackWithDifferentTradeNumberIsRejected() {
        when(orderService.getByOrderNo("ORDER10")).thenReturn(recordedPayment(2));
        assertThrows(IllegalStateException.class, () -> service.confirmPayment("ORDER10", "OTHER", "25.50"));
    }

    @Test
    void unknownOrderIsNotSilentlyAcknowledged() {
        assertThrows(IllegalStateException.class, () -> service.confirmPayment("UNKNOWN", "ALI10", "25.50"));
    }

    @Test
    void concurrentNotificationAndQuerySettleOnlyOnce() {
        when(orderService.getByOrderNo("ORDER10")).thenReturn(order(0));
        when(orderService.markOrderPaid(10L, 3, "ALI10")).thenReturn(false);
        when(orderService.getById(10L)).thenReturn(recordedPayment(3));
        assertDoesNotThrow(() -> service.confirmPayment("ORDER10", "ALI10", "25.50"));
    }

    @Test
    void failedSettlementIsNotReportedAsSuccess() {
        when(orderService.getByOrderNo("ORDER10")).thenReturn(order(0));
        when(orderService.getById(10L)).thenReturn(order(0));
        assertThrows(IllegalStateException.class, () -> service.confirmPayment("ORDER10", "ALI10", "25.50"));
    }

    @Test
    void returnUrlCarriesOrderContextAndPreservesLocalLoginOrigin() {
        assertEquals("http://127.0.0.1:5173/user/payment-result?alipayOrderId=10",
                service.buildReturnUrl(10L, "http://127.0.0.1:5173"));
        assertEquals("http://localhost:5174/user/payment-result?alipayOrderId=10",
                service.buildReturnUrl(10L, "http://localhost:5174"));
        assertEquals("http://localhost:5173/user/payment-result?alipayOrderId=10",
                service.buildReturnUrl(10L, "https://attacker.example.com"));
        assertEquals("http://localhost:5173/user/payment-result?alipayOrderId=10",
                service.buildReturnUrl(10L, "http://localhost:9999"));
        config.setReturnUrl("https://shop.example.com/user/orders?source=alipay");
        assertEquals("https://shop.example.com/user/orders?source=alipay&alipayOrderId=10",
                service.buildReturnUrl(10L, "http://localhost:5173"));
    }

    @Test
    void pagePaymentUsesPersistedOrderNumberAndExactDecimalAmount() throws Exception {
        doReturn(client).when(service).createClient();
        AlipayTradePagePayResponse response = new AlipayTradePagePayResponse();
        response.setBody("<form></form>");
        when(client.pageExecute(any(AlipayTradePagePayRequest.class))).thenReturn(response);
        assertEquals("<form></form>", service.createPayOrder(order(0)));
        ArgumentCaptor<AlipayTradePagePayRequest> request = ArgumentCaptor.forClass(AlipayTradePagePayRequest.class);
        verify(client).pageExecute(request.capture());
        AlipayTradePagePayModel model = (AlipayTradePagePayModel) request.getValue().getBizModel();
        assertEquals("25.50", model.getTotalAmount());
        assertEquals("ORDER10", model.getOutTradeNo());
        assertTrue(request.getValue().getReturnUrl().endsWith("?alipayOrderId=10"));
        assertEquals(config.getNotifyUrl(), request.getValue().getNotifyUrl());
    }

    @Test
    void missingOrderNumberIsNotReplacedWithAnUntrackedRandomNumber() {
        Order order = order(0);
        order.setOrderNo(null);
        assertThrows(IllegalStateException.class, () -> service.createPayOrder(order));
        verifyNoInteractions(client);
    }

    private AlipayTradeQueryResponse queryResponse(String status) throws Exception {
        doReturn(client).when(service).createClient();
        AlipayTradeQueryResponse response = new AlipayTradeQueryResponse();
        response.setCode("10000");
        response.setTradeStatus(status);
        response.setOutTradeNo("ORDER10");
        response.setTradeNo("ALI10");
        response.setTotalAmount("25.50");
        when(client.execute(any(AlipayTradeQueryRequest.class))).thenReturn(response);
        return response;
    }

    private Order order(int status) {
        Order order = new Order();
        order.setId(10L);
        order.setOrderNo("ORDER10");
        order.setPrice(new BigDecimal("25.50"));
        order.setStatus(status);
        return order;
    }

    private Order recordedPayment(int status) {
        Order order = order(status);
        order.setTradeNo("ALI10");
        order.setPaymentMethod(3);
        return order;
    }
}
