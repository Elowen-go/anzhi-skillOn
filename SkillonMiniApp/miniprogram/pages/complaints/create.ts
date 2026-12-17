import { submitComplaint } from '../../api/complaint';
import { getSubpageHeaderTopPadding, goBackOrSwitchTab } from '../../utils/subpage-navigation';
Page({
  data: { orderId: '', complaintType: 0, content: '', submitting: false, headerTopPadding: 52 },
  onLoad(options: Record<string, string>) { this.setData({ orderId: options.orderId || '', headerTopPadding: getSubpageHeaderTopPadding() }); },
  goBack() { goBackOrSwitchTab('/pages/profile/index'); },
  onInput(e: WechatMiniprogram.Input) { this.setData({ content: e.detail.value }); },
  chooseType() { wx.showActionSheet({ itemList: ['服务质量', '商家行为'], success: ({ tapIndex }) => this.setData({ complaintType: tapIndex }) }); },
  async submit() { const { content, orderId, complaintType } = this.data; if (!content.trim()) { wx.showToast({ title: '请填写投诉内容', icon: 'none' }); return; } this.setData({ submitting: true }); try { await submitComplaint({ orderId, content: content.trim(), complaintType, evidence: '' }); wx.showToast({ title: '投诉已提交', icon: 'success' }); setTimeout(() => wx.navigateBack(), 800); } catch (_error) { } finally { this.setData({ submitting: false }); } }
});
