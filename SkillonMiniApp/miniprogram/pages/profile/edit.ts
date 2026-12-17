import { updateProfile } from '../../api/user';
import { getUserInfo, setUserInfo } from '../../utils/storage';

Page({
  data: { headerTopPadding: 52, nickname: '', phone: '', email: '', city: '', bio: '', saving: false },
  onLoad() { const user = getUserInfo() || {}; const system = wx.getSystemInfoSync(); this.setData({ headerTopPadding: (system.statusBarHeight || 24) + 8, nickname: user.nickname || '', phone: user.phone || '', email: user.email || '', city: user.city || '', bio: user.bio || '' }); },
  goBack() { wx.navigateBack(); },
  onInput(e: WechatMiniprogram.Input) { this.setData({ [e.currentTarget.dataset.field]: e.detail.value }); },
  async save() { if (this.data.saving || !this.data.nickname.trim()) { wx.showToast({ title: '请填写昵称', icon: 'none' }); return; } this.setData({ saving: true }); try { const user = await updateProfile({ nickname: this.data.nickname.trim(), phone: this.data.phone.trim(), email: this.data.email.trim(), city: this.data.city.trim(), bio: this.data.bio.trim() }); setUserInfo(user); wx.showToast({ title: '资料已保存', icon: 'success' }); setTimeout(() => wx.navigateBack(), 700); } catch (_error) { } finally { this.setData({ saving: false }); } }
});
