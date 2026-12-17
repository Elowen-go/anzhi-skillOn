import { cancelOrder, completeOrder, getOrders } from '../../api/order';
import { getCurrentUserId } from '../../utils/storage';
import { requireLogin } from '../../utils/auth';
import type { Order } from '../../types';
import { getSubpageHeaderTopPadding, goBackOrSwitchTab } from '../../utils/subpage-navigation';
interface OrderCard extends Order { statusText: string; }

const STATUS_LABELS: Record<string, string> = {
  '': '全部', '0': '待支付', '1': '已支付', '2': '待接单', '3': '待服务',
  '4': '服务中', '5': '待确认', '6': '已完成', '7': '售后中', '8': '已退款', '9': '已取消'
};

Page({
  data: {
    orderList: [] as OrderCard[], currentStatus: '', currentStatusLabel: '全部', loading: true, loadError: false, headerTopPadding: 52,
    orderStatusOptions: Object.entries(STATUS_LABELS).map(([value, label]) => ({ value, label }))
  },

  onLoad() { this.setData({ headerTopPadding: getSubpageHeaderTopPadding() }); this.loadOrders(); },
  goBack() { goBackOrSwitchTab('/pages/profile/index'); },
  onShow() { if (getCurrentUserId()) this.loadOrders(); },

  async loadOrders() {
    const userId = getCurrentUserId();
    if (!userId) { this.setData({ loading: false }); return; }
    this.setData({ loading: true, loadError: false });
    try {
      const page = await getOrders(userId, this.data.currentStatus ? { status: this.data.currentStatus, page: 1, size: 30 } : { page: 1, size: 30 });
      this.setData({ orderList: page.records.map(item => ({ ...item, statusText: STATUS_LABELS[String(item.status)] || '未知' })), loading: false });
    } catch (_error) {
      this.setData({ orderList: [], loading: false, loadError: true });
    }
  },

  retry() { this.loadOrders(); },
  switchStatus(e: WechatMiniprogram.TouchEvent) {
    const value = String(e.currentTarget.dataset.value || '');
    this.setData({ currentStatus: value, currentStatusLabel: STATUS_LABELS[value] || '全部' });
    this.loadOrders();
  },
  getStatusText(status: number) { return STATUS_LABELS[String(status)] || '未知'; },
  getStatusColor(status: number) { return status === 0 ? '#e37c5d' : status === 6 ? '#13a981' : '#72807a'; },
  noop() { },

  openDetail(e: WechatMiniprogram.TouchEvent) { wx.navigateTo({ url: `/pages/orders/detail?id=${e.currentTarget.dataset.id}` }); },
  cancelOrder(e: WechatMiniprogram.TouchEvent) {
    const id = e.currentTarget.dataset.id as string;
    wx.showModal({ title: '取消订单', content: '确定要取消该订单吗？', success: async ({ confirm }) => {
      if (!confirm) return;
      try { await cancelOrder(id); wx.showToast({ title: '已取消', icon: 'success' }); this.loadOrders(); } catch (_error) { }
    } });
  },
  payOrder(e: WechatMiniprogram.TouchEvent) { wx.navigateTo({ url: `/pages/orders/detail?id=${e.currentTarget.dataset.id}` }); },
  confirmOrder(e: WechatMiniprogram.TouchEvent) {
    const id = e.currentTarget.dataset.id as string;
    wx.showModal({ title: '确认完成', content: '确认服务已完成？', success: async ({ confirm }) => {
      if (!confirm) return;
      try { await completeOrder(id); wx.showToast({ title: '已完成', icon: 'success' }); this.loadOrders(); } catch (_error) { }
    } });
  },
  goToEvaluate(e: WechatMiniprogram.TouchEvent) { wx.navigateTo({ url: `/pages/evaluations/create?orderId=${e.currentTarget.dataset.id}` }); },
  goToChat() { if (requireLogin('/pages/chat/list')) wx.navigateTo({ url: '/pages/chat/list' }); }
});
