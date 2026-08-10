import request from './request'

// 支付方式相关API
export const paymentMethodApi = {
  // 获取支付方式列表
  getPaymentMethods: async (merchantId?: string | number) => {
    if (merchantId) {
      return request.get(`/payment-methods/merchant/${merchantId}`)
    }
    return request.get('/payment-methods')
  },
  
  // 添加支付方式
  addPaymentMethod: async (paymentMethod: any) => {
    return request.post('/payment-methods', paymentMethod)
  },
  
  // 更新支付方式
  updatePaymentMethod: async (id: string | number, paymentMethod: any) => {
    return request.put(`/payment-methods/${id}`, paymentMethod)
  },
  
  // 删除支付方式
  deletePaymentMethod: async (id: string | number) => {
    return request.delete(`/payment-methods/${id}`)
  }
}

// 提现账户相关API
export const withdrawalAccountApi = {
  // 获取提现账户列表
  getWithdrawalAccounts: async () => {
    return request.get('/withdrawal-accounts')
  },
  
  // 添加提现账户
  addWithdrawalAccount: async (account: any) => {
    return request.post('/withdrawal-accounts', account)
  },
  
  // 更新提现账户
  updateWithdrawalAccount: async (id: string | number, account: any) => {
    return request.put(`/withdrawal-accounts/${id}`, account)
  },
  
  // 删除提现账户
  deleteWithdrawalAccount: async (id: string | number) => {
    return request.delete(`/withdrawal-accounts/${id}`)
  },
  
  // 设置默认提现账户
  setDefaultWithdrawalAccount: async (id: string | number) => {
    return request.put(`/withdrawal-accounts/${id}/default`)
  }
}
