export const ORDER_STATUS = {
  UNPAID: 0,
  PAID: 1,
  WAITING_ACCEPTANCE: 2,
  WAITING_SERVICE: 3,
  IN_SERVICE: 4,
  WAITING_CONFIRMATION: 5,
  COMPLETED: 6,
  AFTER_SALE: 7,
  REFUNDED: 8,
  CANCELLED: 9
} as const

export type OrderStatusCode = typeof ORDER_STATUS[keyof typeof ORDER_STATUS]

export const canEvaluateOrder = (
  order: { status: number; isEvaluated?: number | boolean } | null | undefined
): boolean => order?.status === ORDER_STATUS.COMPLETED && !order.isEvaluated

export const ORDER_STATUS_TEXT: Record<number, string> = {
  [ORDER_STATUS.UNPAID]: '待支付',
  [ORDER_STATUS.PAID]: '已支付',
  [ORDER_STATUS.WAITING_ACCEPTANCE]: '待接单',
  [ORDER_STATUS.WAITING_SERVICE]: '待服务',
  [ORDER_STATUS.IN_SERVICE]: '服务中',
  [ORDER_STATUS.WAITING_CONFIRMATION]: '待验收',
  [ORDER_STATUS.COMPLETED]: '已完成',
  [ORDER_STATUS.AFTER_SALE]: '售后中',
  [ORDER_STATUS.REFUNDED]: '已退款',
  [ORDER_STATUS.CANCELLED]: '已取消'
}

export const ORDER_STATUS_TYPE: Record<number, string> = {
  [ORDER_STATUS.UNPAID]: 'danger',
  [ORDER_STATUS.PAID]: 'primary',
  [ORDER_STATUS.WAITING_ACCEPTANCE]: 'warning',
  [ORDER_STATUS.WAITING_SERVICE]: 'warning',
  [ORDER_STATUS.IN_SERVICE]: 'success',
  [ORDER_STATUS.WAITING_CONFIRMATION]: 'warning',
  [ORDER_STATUS.COMPLETED]: 'success',
  [ORDER_STATUS.AFTER_SALE]: 'danger',
  [ORDER_STATUS.REFUNDED]: 'danger',
  [ORDER_STATUS.CANCELLED]: 'info'
}
