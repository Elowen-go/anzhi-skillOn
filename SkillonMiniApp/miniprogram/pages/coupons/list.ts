import { get } from '../../utils/request';
import { API_URLS } from '../../utils/config';

interface Coupon {
  id: number;
  name: string;
  discount: number;
  minAmount: number;
  merchantName: string;
  startTime: string;
  endTime: string;
  status: number;
}

Page({
  data: {
    couponList: [] as Coupon[],
    currentStatus: '1',
    currentStatusLabel: '未使用',
    couponStatusOptions: [
      { value: '', label: '全部' },
      { value: '1', label: '未使用' },
      { value: '2', label: '已使用' },
      { value: '3', label: '已过期' }
    ]
  },

  onLoad() {
    this.loadCoupons();
  },

  async loadCoupons() {
    try {
      const params: Record<string, any> = {};
      if (this.data.currentStatus) params.status = this.data.currentStatus;
      
      const data = await get(API_URLS.coupon.userCoupons + '1', params, false);
      const coupons = data.data || data;
      this.setData({ couponList: coupons });
    } catch (error) {
      console.error('加载优惠券失败:', error);
      this.loadMockCoupons();
    }
  },

  loadMockCoupons() {
    const mockCoupons: Coupon[] = [
      { id: 1, name: '新人专享券', discount: 50, minAmount: 200, merchantName: '全部商家', startTime: '2024-01-01', endTime: '2024-12-31', status: 1 },
      { id: 2, name: '设计服务优惠券', discount: 30, minAmount: 100, merchantName: '设计工作室', startTime: '2024-01-10', endTime: '2024-02-10', status: 1 },
      { id: 3, name: '技能交换优惠券', discount: 10, minAmount: 50, merchantName: '全部商家', startTime: '2024-01-01', endTime: '2024-06-30', status: 1 },
      { id: 4, name: '满减券', discount: 100, minAmount: 500, merchantName: '全部商家', startTime: '2024-01-01', endTime: '2024-01-15', status: 3 },
      { id: 5, name: '首单优惠', discount: 20, minAmount: 100, merchantName: '全部商家', startTime: '2024-01-01', endTime: '2024-01-10', status: 2 }
    ];
    
    const filteredCoupons = this.data.currentStatus 
      ? mockCoupons.filter(coupon => coupon.status.toString() === this.data.currentStatus)
      : mockCoupons;
    
    this.setData({ couponList: filteredCoupons });
  },

  switchStatus(e: any) {
    const value = e.currentTarget.dataset.value;
    const option = this.data.couponStatusOptions.find(opt => opt.value === value);
    this.setData({ 
      currentStatus: value, 
      currentStatusLabel: option?.label || '全部' 
    });
    this.loadCoupons();
  },

  useCoupon(e: any) {
    const couponId = e.currentTarget.dataset.id;
    wx.switchTab({ url: '/pages/services/list' });
  }
});