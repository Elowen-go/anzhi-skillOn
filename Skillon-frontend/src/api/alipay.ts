import request from './request'

export interface PaymentResult {
  orderId: number
  orderStatus: number
  paid: boolean
  tradeStatus: string | null
}

export const alipayApi = {
  createPayment: (orderId: string) => request.post<{ data: string }>(`/alipay/pay/${orderId}`),
  syncPayment: (orderId: string) =>
    request.post<{ data: PaymentResult }>(`/alipay/sync/${orderId}`)
}
