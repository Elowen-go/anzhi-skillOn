import request from './request'

export const refundApi = {
  applyForRefund: (data: any) => {
    return request({
      url: '/api/refunds',
      method: 'post',
      data
    })
  },

  getByOrderId: (orderId: string) => {
    return request({
      url: `/api/refunds/order/${orderId}`,
      method: 'get'
    })
  },

  getByUserId: (userId: number | string) => {
    return request({
      url: `/api/refunds/user/${userId}`,
      method: 'get'
    })
  },

  getById: (id: number) => {
    return request({
      url: `/api/refunds/${id}`,
      method: 'get'
    })
  },

  processRefund: (id: number, status: number, processingNotes: string) => {
    return request({
      url: `/api/refunds/process/${id}`,
      method: 'put',
      params: { status, processingNotes }
    })
  },

  deleteRefund: (id: number) => {
    return request({
      url: `/api/refunds/${id}`,
      method: 'delete'
    })
  }
}