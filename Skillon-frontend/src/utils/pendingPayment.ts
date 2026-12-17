const storageKey = () => `skillon:alipay:pending:${localStorage.getItem('userId') || 'anonymous'}`
const paymentWindows = new Map<string, Window>()

export const rememberPaymentWindow = (orderId: string, cashier: Window) => {
  paymentWindows.set(orderId, cashier)
}

export const closePaymentWindow = (orderId: string) => {
  const cashier = paymentWindows.get(orderId)
  paymentWindows.delete(orderId)
  try {
    if (cashier && !cashier.closed) cashier.close()
  } catch {
    // Browser window isolation must not invalidate an already confirmed payment.
  }
}

export const getPendingPayments = (): string[] => {
  try {
    const value: unknown = JSON.parse(localStorage.getItem(storageKey()) || '[]')
    return Array.isArray(value) ? value.filter((id): id is string => typeof id === 'string' && /^\d+$/.test(id)) : []
  } catch {
    return []
  }
}

export const rememberPendingPayment = (orderId: string) => {
  localStorage.setItem(storageKey(), JSON.stringify([...new Set([...getPendingPayments(), orderId])]))
}

export const forgetPendingPayment = (orderId: string) => {
  localStorage.setItem(storageKey(), JSON.stringify(getPendingPayments().filter(id => id !== orderId)))
}

export const paymentResultLocation = (orderId: string) => ({
  path: '/user/payment-result', query: { alipayOrderId: orderId }
})
