import request from './request'
import type { Id } from '../types'

export const refundApi = {
  applyForRefund: (data: any) => {
    return request({
      url: '/refunds',
      method: 'post',
      data
    })
  },

  getByOrderId: (orderId: Id) => {
    return request({
      url: `/refunds/order/${orderId}`,
      method: 'get'
    })
  },

  getByUserId: (userId: Id) => {
    return request({
      url: `/refunds/user/${userId}`,
      method: 'get'
    })
  },

  getMerchantRefunds: () => request({ url: '/refunds/merchant', method: 'get' }),

  respondAsMerchant: (id: Id, merchantStatus: number, merchantNotes: string) => request({
    url: `/refunds/${id}/merchant-response`,
    method: 'put',
    params: { merchantStatus, merchantNotes }
  }),

  getById: (id: Id) => {
    return request({
      url: `/refunds/${id}`,
      method: 'get'
    })
  },

  processRefund: (id: Id, status: number, processingNotes: string) => {
    return request({
      url: `/refunds/process/${id}`,
      method: 'put',
      params: { status, processingNotes }
    })
  },

  deleteRefund: (id: Id) => {
    return request({
      url: `/refunds/${id}`,
      method: 'delete'
    })
  }
}
