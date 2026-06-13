import request from './request'

export const merchantApi = {
  // 商家入驻申请
  applyForMerchant: async (data: {
    userId: number | string
    merchantName: string
    contactName: string
    contactPhone: string
    contactEmail: string
    businessLicense: string
    description: string
    address: string
  }) => {
    return request.post('/merchants/apply', data)
  },

  // 根据用户ID获取商家信息
  getMerchantByUserId: async (userId: number | string) => {
    return request.get(`/merchants/user/${userId}`)
  },

  // 根据商家ID获取商家信息
  getMerchantById: async (merchantId: number) => {
    return request.get(`/merchants/${merchantId}`)
  },

  // 更新商家信息
  updateMerchant: async (merchantId: number, data: any) => {
    return request.put(`/merchants/${merchantId}`, data)
  },

  // 获取商家总数
  getMerchantCount: async () => {
    return request.get('/merchants/count')
  },

  // 获取商家列表（管理端）
  getMerchantList: async (params: {
    page?: number
    size?: number
    name?: string
    phone?: string
    status?: number
  }) => {
    return request.get('/merchants/list', { params })
  },

  // 更新商家状态（管理端）
  updateMerchantStatus: async (id: number, status: number) => {
    return request.put(`/merchants/status/${id}`, {}, { params: { isEnabled: status } })
  },

  // 删除商家（管理端）
  deleteMerchant: async (id: number) => {
    return request.delete(`/merchants/${id}`)
  },
  
  // 审核商家通过（管理端）
  approveMerchant: async (id: number) => {
    return request.put(`/merchants/audit/${id}/approve`)
  },
  
  // 审核商家拒绝（管理端）
  rejectMerchant: async (id: number, reason: string) => {
    return request.put(`/merchants/audit/${id}/reject`, {}, { params: { reason } })
  }
}