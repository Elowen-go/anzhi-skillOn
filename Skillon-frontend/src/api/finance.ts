import axios from './request';

// 财务相关API
const financeApi = {
  // 获取商家财务记录
  getFinanceRecords: (merchantId: string | number, page?: number, size?: number, type?: number, status?: number) => {
    return axios.get(`/finance/merchant/${merchantId}`, {
      params: { page, size, type, status }
    });
  },
  
  // 创建提现申请
  createWithdrawal: (merchantId: string | number, amount: number, remark?: string) => {
    return axios.post(`/finance/withdrawal/${merchantId}`, {}, {
      params: { amount, remark }
    });
  },
  
  // 获取财务统计
  getFinanceStats: (merchantId: string | number, period: string) => {
    return axios.get(`/finance/stats/${merchantId}`, {
      params: { period }
    });
  },
  
  // 获取商家余额
  getMerchantBalance: (merchantId: string | number) => {
    return axios.get(`/finance/balance/${merchantId}`);
  }
};

export default financeApi;
