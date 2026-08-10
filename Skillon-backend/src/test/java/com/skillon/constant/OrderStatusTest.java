package com.skillon.constant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderStatusTest {

    @Test
    void persistedCodesMatchTheDatabaseContract() {
        assertEquals(0, OrderStatus.UNPAID);
        assertEquals(1, OrderStatus.PAID);
        assertEquals(2, OrderStatus.WAITING_ACCEPTANCE);
        assertEquals(3, OrderStatus.WAITING_SERVICE);
        assertEquals(4, OrderStatus.IN_SERVICE);
        assertEquals(5, OrderStatus.WAITING_CONFIRMATION);
        assertEquals(6, OrderStatus.COMPLETED);
        assertEquals(7, OrderStatus.AFTER_SALE);
        assertEquals(8, OrderStatus.REFUNDED);
        assertEquals(9, OrderStatus.CANCELLED);
    }

    @Test
    void merchantCanFollowTheServiceLifecycle() {
        assertTrue(OrderStatus.canMerchantTransition(OrderStatus.WAITING_ACCEPTANCE, OrderStatus.ACCEPTED));
        assertTrue(OrderStatus.canMerchantTransition(OrderStatus.ACCEPTED, OrderStatus.IN_SERVICE));
        assertTrue(OrderStatus.canMerchantTransition(OrderStatus.IN_SERVICE, OrderStatus.WAITING_CONFIRMATION));
        assertFalse(OrderStatus.canMerchantTransition(OrderStatus.UNPAID, OrderStatus.COMPLETED));
    }

    @Test
    void cancellationAndRefundRulesDoNotAllowTerminalStates() {
        assertTrue(OrderStatus.canUserCancel(OrderStatus.UNPAID));
        assertTrue(OrderStatus.canUserCancel(OrderStatus.WAITING_ACCEPTANCE));
        assertFalse(OrderStatus.canUserCancel(OrderStatus.COMPLETED));
        assertTrue(OrderStatus.isRefundable(OrderStatus.COMPLETED));
        assertFalse(OrderStatus.isRefundable(OrderStatus.REFUNDED));
        assertFalse(OrderStatus.isRefundable(null));
    }

    @Test
    void rolesCannotSkipTheServiceLifecycle() {
        assertTrue(OrderStatus.canMerchantTransition(OrderStatus.WAITING_ACCEPTANCE, OrderStatus.WAITING_SERVICE));
        assertTrue(OrderStatus.canMerchantTransition(OrderStatus.WAITING_SERVICE, OrderStatus.IN_SERVICE));
        assertTrue(OrderStatus.canMerchantTransition(OrderStatus.IN_SERVICE, OrderStatus.WAITING_CONFIRMATION));
        assertFalse(OrderStatus.canMerchantTransition(OrderStatus.PAID, OrderStatus.IN_SERVICE));
        assertFalse(OrderStatus.canAdminTransition(OrderStatus.IN_SERVICE, OrderStatus.COMPLETED));
        assertTrue(OrderStatus.canAdminTransition(OrderStatus.WAITING_CONFIRMATION, OrderStatus.COMPLETED));
    }
}
