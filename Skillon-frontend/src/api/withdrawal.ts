import request from './request';
import type { WithdrawalApply } from '../types';

/**
 * 提现申请API
 */
export const withdrawalApi = {
  /**
   * 提交提现申请
   */
  submitWithdrawalApply: async (data: Partial<WithdrawalApply>) => {
    return request.post('/withdrawal-applies', data);
  },

  /**
   * 获取商家的提现申请列表
   */
  getMerchantWithdrawalApplies: async (merchantId: string | number) => {
    return request.get(`/withdrawal-applies/merchant`, {
      params: { merchantId }
    });
  },

  /**
   * 处理提现申请
   */
  processWithdrawalApply: async (id: string | number, status: number, processingNotes?: string) => {
    return request.put(`/withdrawal-applies/process/${id}`, null, {
      params: { status, processingNotes }
    });
  },

  /**
   * 获取所有提现申请（管理员）
   */
  getAllWithdrawalApplies: async () => {
    return request.get('/withdrawal-applies/all');
  }
};
