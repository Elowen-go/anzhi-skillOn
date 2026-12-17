import { getService } from '../../api/service';
import { createOrder } from '../../api/order';
import { getUserInfo } from '../../utils/storage';
import type { Service } from '../../types';
import { getUserCoupons, type UserCouponView } from '../../api/coupon';
import { getCurrentUserId } from '../../utils/storage';

Page({
  data: {
    headerTopPadding: 52,
    service: null as Service | null,
    serviceId: '',
    contactName: '',
    contactPhone: '',
    serviceAddress: '',
    serviceTime: '',
    serviceTimePickerRange: [
      [] as string[],
      [] as string[]
    ],
    serviceTimePickerValue: [0, 2],
    remark: '',
    coupons: [] as UserCouponView[],
    userCouponId: '',
    couponLabel: '不使用优惠券',
    submitting: false
  },

  onLoad(options: Record<string, string>) {
    const user = getUserInfo() || {};
    const system = wx.getSystemInfoSync();
    this.setData({
      serviceId: options.serviceId || '',
      headerTopPadding: (system.statusBarHeight || 24) + 8,
      contactName: user.nickname || user.username || '',
      contactPhone: user.phone || '',
      serviceTimePickerRange: this.buildServiceTimePickerRange()
    });
    if (options.serviceId) this.loadService(options.serviceId);
    this.loadCoupons();
  },

  async loadCoupons() { const userId = getCurrentUserId(); if (!userId) return; try { const coupons = await getUserCoupons(userId); this.setData({ coupons: coupons.filter(item => item.status === 0 && !!item.coupon) }); } catch (_error) { this.setData({ coupons: [] }); } },
  chooseCoupon() { const options = ['不使用优惠券', ...this.data.coupons.map(item => item.coupon?.name || '优惠券')]; wx.showActionSheet({ itemList: options, success: ({ tapIndex }) => { const selected = tapIndex > 0 ? this.data.coupons[tapIndex - 1] : undefined; this.setData({ userCouponId: selected ? String(selected.id) : '', couponLabel: selected?.coupon?.name || '不使用优惠券' }); } }); },

  async loadService(id: string) {
    try {
      this.setData({ service: await getService(id) });
    } catch (_error) {
      wx.showToast({ title: '服务信息加载失败', icon: 'none' });
    }
  },

  goBack() { wx.navigateBack(); },
  onInput(e: WechatMiniprogram.Input) { this.setData({ [e.currentTarget.dataset.field]: e.detail.value }); },

  chooseServiceTime() {
    // The picker is rendered in WXML; this method is kept for compatibility with
    // older compiled templates that still bind the whole field.
    const range = this.data.serviceTimePickerRange;
    if (!range[0].length || !range[1].length) this.setData({ serviceTimePickerRange: this.buildServiceTimePickerRange() });
  },

  buildServiceTimePickerRange(): string[][] {
    const dates: string[] = [];
    const date = new Date();
    date.setHours(0, 0, 0, 0);
    for (let index = 1; index <= 90; index += 1) {
      const value = new Date(date.getTime() + index * 24 * 60 * 60 * 1000);
      dates.push(this.formatDateOnly(value));
    }
    const times: string[] = [];
    for (let hour = 9; hour <= 20; hour += 1) {
      times.push(`${String(hour).padStart(2, '0')}:00`);
      if (hour < 20) times.push(`${String(hour).padStart(2, '0')}:30`);
    }
    return [dates, times];
  },

  onServiceTimeChange(e: WechatMiniprogram.PickerChange) {
    const value = e.detail.value as number[];
    const range = this.data.serviceTimePickerRange;
    const date = range[0][value[0]];
    const time = range[1][value[1]];
    if (!date || !time) return;
    this.setData({
      serviceTimePickerValue: value,
      serviceTime: `${date} ${time}:00`
    });
  },

  formatDateOnly(value: Date) {
    const pad = (part: number) => String(part).padStart(2, '0');
    return `${value.getFullYear()}-${pad(value.getMonth() + 1)}-${pad(value.getDate())}`;
  },

  async submit() {
    if (this.data.submitting) return;
    const { serviceId, contactName, contactPhone, serviceAddress, serviceTime, remark, userCouponId } = this.data;
    if (!serviceId || !contactName.trim() || !contactPhone.trim()) {
      wx.showToast({ title: '请填写联系人和联系电话', icon: 'none' });
      return;
    }
    if (!serviceTime) {
      wx.showToast({ title: '请选择服务时间', icon: 'none' });
      return;
    }
    const effectiveServiceTime = serviceTime;
    this.setData({ submitting: true });
    try {
      const order = await createOrder({
        serviceId,
        contactName: contactName.trim(),
        contactPhone: contactPhone.trim(),
        serviceAddress: serviceAddress.trim(),
        serviceTime: effectiveServiceTime,
        remark: remark.trim(),
        ...(userCouponId ? { userCouponId } : {})
      });
      wx.redirectTo({ url: `/pages/orders/detail?id=${order.id}` });
    } catch (_error) {
      // Request layer reports the backend reason.
    } finally {
      this.setData({ submitting: false });
    }
  }
});
