import { getUserCoupons, type UserCouponView } from '../../api/coupon';
import { getCurrentUserId } from '../../utils/storage';
import { getSubpageHeaderTopPadding, goBackOrSwitchTab } from '../../utils/subpage-navigation';

Page({
  data: { couponList: [] as UserCouponView[], allCoupons: [] as UserCouponView[], currentStatus: '0', currentStatusLabel: '未使用', loading: true, headerTopPadding: 52, couponStatusOptions: [{ value: '', label: '全部' }, { value: '0', label: '未使用' }, { value: '1', label: '已使用' }, { value: '2', label: '已过期' }] },
  onLoad() { this.setData({ headerTopPadding: getSubpageHeaderTopPadding() }); this.loadCoupons(); },
  goBack() { goBackOrSwitchTab('/pages/profile/index'); },
  async loadCoupons() { const userId = getCurrentUserId(); if (!userId) { this.setData({ loading: false }); return; } this.setData({ loading: true }); try { const coupons = await getUserCoupons(userId); this.setData({ allCoupons: coupons, loading: false }); this.applyFilter(); } catch (_error) { this.setData({ couponList: [], allCoupons: [], loading: false }); } },
  applyFilter() { const { currentStatus, allCoupons } = this.data; this.setData({ couponList: currentStatus === '' ? allCoupons : allCoupons.filter(item => String(item.status) === currentStatus) }); },
  switchStatus(e: WechatMiniprogram.TouchEvent) { const value = String(e.currentTarget.dataset.value ?? ''); const option = this.data.couponStatusOptions.find(item => item.value === value); this.setData({ currentStatus: value, currentStatusLabel: option?.label || '全部' }); this.applyFilter(); },
  useCoupon() { wx.switchTab({ url: '/pages/services/list' }); }
});
