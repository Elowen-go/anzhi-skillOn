import { getOrder } from '../../api/order';
import { createEvaluation } from '../../api/evaluation';
import { evaluateSkill } from '../../api/skill';
import type { Order } from '../../types';

Page({
  data: { order: null as Order | null, skillExchangeId: '', evaluateeId: '', subjectTitle: '技能交换', rating: 5, content: '', submitting: false, headerTopPadding: 52 },
  onLoad(options: Record<string, string>) {
    const system = wx.getSystemInfoSync();
    this.setData({ headerTopPadding: (system.statusBarHeight || 24) + 8 });
    if (options.orderId) this.loadOrder(options.orderId);
    if (options.skillExchangeId && options.evaluateeId) this.setData({ skillExchangeId: options.skillExchangeId, evaluateeId: options.evaluateeId });
  },
  async loadOrder(id: string) { try { const order = await getOrder(id); this.setData({ order, subjectTitle: order.serviceName || '服务订单' }); } catch (_error) { } },
  goBack() { wx.navigateBack(); },
  selectRating(e: WechatMiniprogram.TouchEvent) { this.setData({ rating: Number(e.currentTarget.dataset.rating) }); },
  onContentInput(e: WechatMiniprogram.Input) { this.setData({ content: e.detail.value }); },
  async submit() {
    const { order, skillExchangeId, evaluateeId, rating, content } = this.data;
    if (!order && !skillExchangeId) return;
    if (!content.trim()) { wx.showToast({ title: '请填写评价内容', icon: 'none' }); return; }
    this.setData({ submitting: true });
    try {
      if (order) await createEvaluation({ orderId: order.id, serviceId: order.serviceId, rating, content: content.trim() });
      else await evaluateSkill(skillExchangeId, evaluateeId, rating, content.trim());
      wx.showToast({ title: '评价成功', icon: 'success' });
      setTimeout(() => wx.navigateBack(), 800);
    } catch (_error) { }
    finally { this.setData({ submitting: false }); }
  }
});
