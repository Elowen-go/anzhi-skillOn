import request from './request'

export const merchantApi = {
  // 根据用户ID获取商家信息
  getMerchantByUserId: async (userId: number) => {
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
  }
}
