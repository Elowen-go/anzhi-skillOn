import request from './request'

// 支付方式相关API
export const paymentMethodApi = {
  // 获取支付方式列表
  getPaymentMethods: async (merchantId?: number) => {
    if (merchantId) {
      return request.get(`/payment-methods/merchant/${merchantId}`)
    }
    return request.get('/payment-methods')
  },
  
  // 添加支付方式
  addPaymentMethod: async (paymentMethod: any) => {
    return request.post('/api/payment-methods', paymentMethod)
  },
  
  // 更新支付方式
  updatePaymentMethod: async (id: number, paymentMethod: any) => {
    return request.put(`/api/payment-methods/${id}`, paymentMethod)
  },
  
  // 删除支付方式
  deletePaymentMethod: async (id: number) => {
    return request.delete(`/api/payment-methods/${id}`)
  }
}

// 提现账户相关API
export const withdrawalAccountApi = {
  // 获取提现账户列表
  getWithdrawalAccounts: async () => {
    return request.get('/api/withdrawal-accounts')
  },
  
  // 添加提现账户
  addWithdrawalAccount: async (account: any) => {
    return request.post('/api/withdrawal-accounts', account)
  },
  
  // 更新提现账户
  updateWithdrawalAccount: async (id: number, account: any) => {
    return request.put(`/api/withdrawal-accounts/${id}`, account)
  },
  
  // 删除提现账户
  deleteWithdrawalAccount: async (id: number) => {
    return request.delete(`/api/withdrawal-accounts/${id}`)
  },
  
  // 设置默认提现账户
  setDefaultWithdrawalAccount: async (id: number) => {
    return request.put(`/api/withdrawal-accounts/${id}/default`)
  }
}
