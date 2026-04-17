import axios from 'axios';
import type { WithdrawalApply } from '../types';

/**
 * 提现申请API
 */
export const withdrawalApi = {
  /**
   * 提交提现申请
   */
  submitWithdrawalApply: async (data: Partial<WithdrawalApply>) => {
    const response = await axios.post('/api/withdrawal-applies', data);
    return response.data;
  },

  /**
   * 获取商家的提现申请列表
   */
  getMerchantWithdrawalApplies: async (merchantId: number) => {
    const response = await axios.get(`/api/withdrawal-applies/merchant?merchantId=${merchantId}`);
    return response.data;
  },

  /**
   * 处理提现申请
   */
  processWithdrawalApply: async (id: number, status: number, processingNotes?: string) => {
    const response = await axios.put(`/api/withdrawal-applies/process/${id}`, null, {
      params: { status, processingNotes }
    });
    return response.data;
  },

  /**
   * 获取所有提现申请（管理员）
   */
  getAllWithdrawalApplies: async () => {
    const response = await axios.get('/api/withdrawal-applies/all');
    return response.data;
  }
};
