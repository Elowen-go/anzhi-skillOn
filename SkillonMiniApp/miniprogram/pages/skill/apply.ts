import { applySkill } from '../../api/skill';
import { requireLogin } from '../../utils/auth';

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

  goBack() {
    if (getCurrentPages().length > 1) {
      wx.navigateBack();
      return;
    }

    const { skillId } = this.data;
    wx.redirectTo({
      url: skillId ? `/pages/skill/detail?id=${skillId}` : '/pages/skill/list'
    });
  },

  onDescriptionInput(e: any) {
    this.setData({ applyDescription: e.detail.value });
  },

  onPhoneInput(e: any) {
    this.setData({ phone: e.detail.value });
  },

  async submitApply() {
    const { skillId, applyDescription } = this.data;
    
    if (!applyDescription.trim()) {
      wx.showToast({ title: '请填写技能介绍', icon: 'none' });
      return;
    }
    
    if (!requireLogin(`/pages/skill/apply?id=${skillId}`)) return;
    
    try {
      await applySkill(skillId, applyDescription);
      
      wx.showToast({ title: '申请成功', icon: 'success' });
      setTimeout(() => {
        this.goBack();
      }, 1500);
    } catch (error) {
      console.error('提交申请失败:', error);
      wx.showToast({ title: '申请失败，请稍后重试', icon: 'none' });
    }
  }
});
