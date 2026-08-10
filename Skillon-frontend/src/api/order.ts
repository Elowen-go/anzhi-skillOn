import request from './request'

export const orderApi = {
  // 获取订单列表
  getOrders: async (params?: {
    page?: number
    size?: number
    status?: number
    customerId?: number | string
    merchantId?: string | number
    userId?: number | string
  }) => {
    const { page, size, status, ...restParams } = params || {}
    
    if (restParams.customerId || restParams.userId) {
      const id = restParams.customerId || restParams.userId
      return request.get(`/order/user/${id}`, { params: { page, size, status } })
    } else if (restParams.merchantId) {
      return request.get(`/order/merchant/${restParams.merchantId}`, { params: { page, size, status } })
    }
    throw new Error('必须提供 customerId、userId 或 merchantId')
  },
  
  // 获取所有订单（管理员使用）
  getAllOrders: async (params?: {
    page?: number
    size?: number
    status?: number
  }) => {
    return request.get('/order/all', { params })
  },
  
  // 获取订单详情
  getOrderDetail: async (id: string) => {
    return request.get(`/order/${id}`)
  },
  
  // 创建订单
  createOrder: async (data: {
    serviceId: string | number
    contactName: string
    contactPhone: string
    serviceAddress: string
    serviceTime: string
    remark: string
    userCouponId?: string | number | null
  }) => {
    return request.post('/order', data)
  },
  
  // 支付订单
  payOrder: async (id: string, paymentMethod: number = 1) => {
    return request.put(`/order/pay/${id}`, {}, { params: { paymentMethod } })
  },
  
  // 完成订单
  completeOrder: async (id: string) => {
    return request.put(`/order/complete/${id}`)
  },
  
  // 取消订单
  cancelOrder: async (id: string) => {
    return request.put(`/order/cancel/${id}`)
  },

  rejectOrder: async (id: string) => {
    return request.put(`/order/reject/${id}`)
  },
  
  // 更新订单状态
  updateOrderStatus: async (id: string, status: number) => {
    return request.put(`/order/status/${id}`, {}, { params: { status } })
  },
  
  // 获取商家信息
  getMerchantById: async (id: string | number) => {
    return request.get(`/merchants/${id}`)
  }
}
