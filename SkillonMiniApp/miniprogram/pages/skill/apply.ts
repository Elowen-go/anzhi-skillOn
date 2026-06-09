import { post } from '../../utils/request';
import { API_URLS } from '../../utils/config';

Page({
  data: {
    skillId: '',
    skillTitle: '',
    provideSkill: '',
    wantSkill: '',
    applyDescription: '',
    phone: ''
  },

  onLoad(options: any) {
    if (options?.id) this.setData({ skillId: options.id });
    if (options?.title) this.setData({ skillTitle: decodeURIComponent(options.title) });
    if (options?.provide) this.setData({ provideSkill: decodeURIComponent(options.provide) });
    if (options?.want) this.setData({ wantSkill: decodeURIComponent(options.want) });
  },

  onDescriptionInput(e: any) {
    this.setData({ applyDescription: e.detail.value });
  },

  onPhoneInput(e: any) {
    this.setData({ phone: e.detail.value });
  },

  async submitApply() {
    const { skillId, applyDescription, phone } = this.data;
    
    if (!applyDescription.trim()) {
      wx.showToast({ title: '请填写技能介绍', icon: 'none' });
      return;
    }
    
    if (!phone || phone.length !== 11) {
      wx.showToast({ title: '请填写正确的手机号', icon: 'none' });
      return;
    }
    
    try {
      const data = await post(API_URLS.skill.apply + skillId, {
        applyDescription,
        phone
      });
      
      wx.showToast({ title: '申请成功', icon: 'success' });
      setTimeout(() => {
        wx.navigateBack();
      }, 1500);
    } catch (error) {
      console.error('提交申请失败:', error);
      wx.showToast({ title: '申请失败，请稍后重试', icon: 'none' });
    }
  }
});