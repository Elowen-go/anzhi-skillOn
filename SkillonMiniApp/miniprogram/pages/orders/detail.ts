import { completeOrder, getOrder, payOrder } from '../../api/order';
import { getCurrentUserId } from '../../utils/storage';
import { requireLogin } from '../../utils/auth';
import type { Order } from '../../types';

Page({
  data: { order: null as Order | null, loading: true, loadError: false, paying: false, statusText: '' },
  onLoad(options: Record<string, string>) { if (options.id) this.loadOrder(options.id); else this.setData({ loading: false, loadError: true }); },
  async loadOrder(id: string) {
    this.setData({ loading: true });
    try { const order = await getOrder(id); this.setData({ order, statusText: this.getStatusText(order.status), loading: false, loadError: false }); }
    catch (_error) { this.setData({ order: null, loading: false, loadError: true }); }
  },
  retry() { const id = this.data.order?.id; if (id) this.loadOrder(String(id)); },
  getStatusText(status: number) { return ({ 0: '待支付', 1: '已支付', 2: '待接单', 3: '待服务', 4: '服务中', 5: '待确认', 6: '已完成', 7: '售后中', 8: '已退款', 9: '已取消' } as Record<number, string>)[status] || '未知'; },
  goBack() { wx.navigateBack(); },
  goToChat() { if (requireLogin('/pages/chat/list')) wx.navigateTo({ url: '/pages/chat/list' }); },
  async payNow() {
    const order = this.data.order;
    if (!order || !getCurrentUserId()) return;
    this.setData({ paying: true });
    try { await payOrder(order.id, 1); wx.showToast({ title: '支付成功', icon: 'success' }); this.loadOrder(String(order.id)); }
    catch (_error) { }
    finally { this.setData({ paying: false }); }
  },
  confirmComplete() {
    const order = this.data.order;
    if (!order) return;
    wx.showModal({ title: '确认完成', content: '确认服务已完成？', success: async ({ confirm }) => {
      if (!confirm) return;
      try { await completeOrder(order.id); wx.showToast({ title: '已确认完成', icon: 'success' }); this.loadOrder(String(order.id)); } catch (_error) { }
    } });
  },
  evaluate() { const order = this.data.order; if (order) wx.navigateTo({ url: `/pages/evaluations/create?orderId=${order.id}` }); },
  complain() { const order = this.data.order; if (order) wx.navigateTo({ url: `/pages/complaints/create?orderId=${order.id}` }); }
});
