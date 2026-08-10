package com.skillon.constant;

public final class OrderStatus {
    public static final int UNPAID = 0;
    public static final int PAID = 1;
    public static final int WAITING_ACCEPTANCE = 2;
    public static final int WAITING_SERVICE = 3;
    /** Backward-compatible name for the merchant acceptance result. */
    public static final int ACCEPTED = WAITING_SERVICE;
    public static final int IN_SERVICE = 4;
    public static final int WAITING_CONFIRMATION = 5;
    public static final int COMPLETED = 6;
    public static final int AFTER_SALE = 7;
    public static final int REFUNDED = 8;
    public static final int CANCELLED = 9;

    private OrderStatus() {
    }

    public static boolean canMerchantTransition(int from, int to) {
        return (from == WAITING_ACCEPTANCE && to == WAITING_SERVICE)
                || (from == WAITING_SERVICE && to == IN_SERVICE)
                || (from == IN_SERVICE && to == WAITING_CONFIRMATION);
    }

    public static boolean canAdminTransition(int from, int to) {
        return (to == CANCELLED && canCancelBeforeService(from))
                || (to == COMPLETED && from == WAITING_CONFIRMATION);
    }

    public static boolean canUserCancel(int from) {
        return from == UNPAID || from == PAID || from == WAITING_ACCEPTANCE;
    }

    public static boolean isRefundable(Integer status) {
        return status != null && status == COMPLETED;
    }

    public static boolean canCancelBeforeService(int from) {
        return from == UNPAID || from == PAID || from == WAITING_ACCEPTANCE || from == WAITING_SERVICE;
    }
}
