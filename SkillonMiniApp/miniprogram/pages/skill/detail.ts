import { getSkill, getSkills } from '../../api/skill';
import type { SkillExchange } from '../../types';
import { addBrowseHistory } from '../../utils/history';
import { requireLogin } from '../../utils/auth';

Page({
  data: {
    skill: null as SkillExchange | null,
    userInitial: '技',
    relatedSkills: [] as SkillExchange[]
  },

  goBack() { wx.navigateBack(); },

  onLoad(options: any) {
    const skillId = options?.id;
    if (skillId) {
      this.loadSkillDetail(skillId);
    }
  },

  async loadSkillDetail(skillId: string | number) {
    try {
      const data = await getSkill(skillId);
      addBrowseHistory({ type: 'skill', id: String(data.id), title: data.title, image: data.coverImage });
      const name = data.userNickname || data.username || '技能用户';
      this.setData({ skill: data, userInitial: name.slice(0, 1) });
      try {
        const related = await getSkills({ page: 1, size: 4, ...(data.city ? { city: data.city } : {}) });
        this.setData({ relatedSkills: related.records.filter(item => String(item.id) !== String(data.id)).slice(0, 3) });
      } catch (_error) { this.setData({ relatedSkills: [] }); }
    } catch (error) {
      console.error('加载技能详情失败:', error);
      wx.showToast({ title: '技能详情加载失败', icon: 'none' });
    }
  },

  goToChat() {
    const skill = this.data.skill;
    if (!skill || !requireLogin(`/pages/skill/detail?id=${skill.id}`)) return;
    wx.navigateTo({ url: `/pages/chat/list?targetUserId=${skill.userId}` });
  },

  goToShare() {
    wx.showShareMenu({
      withShareTicket: true
    });
    wx.showToast({
      title: '点击右上角分享',
      icon: 'none'
    });
  },

  goToApply() {
    const skill = this.data.skill;
    if (!skill) return;
    
    wx.navigateTo({
      url: `/pages/skill/apply?id=${skill.id}&title=${encodeURIComponent(skill.title || '')}&provide=${encodeURIComponent(skill.iCan)}&want=${encodeURIComponent(skill.iWant)}`
    });
  }
});
