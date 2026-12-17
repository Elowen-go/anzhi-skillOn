import { API_URLS, BASE_URL } from '../utils/config';
import { get } from '../utils/request';

export interface CouponDetail { id: string | number; name: string; type: number; value: number; minOrderAmount: number; merchantId?: string | number; startTime: string; endTime: string; }
export interface UserCouponView { id: string | number; couponId: string | number; status: number; claimTime?: string; coupon?: CouponDetail; }

export const getUserCoupons = async (userId: string): Promise<UserCouponView[]> => {
  const rows = await get<UserCouponView[]>(`${API_URLS.coupon.userCoupons}${userId}`, {}, false);
  return Promise.all((rows || []).map(async row => {
    try { return { ...row, coupon: await get<CouponDetail>(`${BASE_URL}/coupons/${row.couponId}`, {}, false) }; }
    catch (_error) { return row; }
  }));
};
