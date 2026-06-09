import { get } from '../../utils/request';
import { API_URLS } from '../../utils/config';
import type { SkillExchange } from '../../types';

Page({
  data: {
    skill: null as SkillExchange | null,
    relatedSkills: [
      { id: 1, provideSkill: '前端开发', wantSkill: 'UI设计', city: '北京' },
      { id: 2, provideSkill: '摄影', wantSkill: '视频剪辑', city: '上海' },
      { id: 3, provideSkill: '写作', wantSkill: '英语口语', city: '深圳' }
    ]
  },

  onLoad(options: any) {
    const skillId = options?.id;
    if (skillId) {
      this.loadSkillDetail(skillId);
    }
  },

  async loadSkillDetail(skillId: number) {
    try {
      const data = await get(API_URLS.skill.detail + skillId, {}, false);
      this.setData({ skill: data });
    } catch (error) {
      console.error('加载技能详情失败:', error);
      this.loadMockDetail();
    }
  },

  loadMockDetail() {
    const mockSkill: SkillExchange = {
      id: 1,
      title: 'UI设计技能交换',
      description: '5年UI设计经验，擅长移动端APP界面设计、网页设计、小程序设计。熟悉Figma、Sketch等设计工具，希望找到前端开发工程师互相学习，共同进步。',
      provideSkill: 'UI设计',
      wantSkill: '前端开发',
      userId: 1,
      userNickname: '张明设计师',
      userAvatar: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/3b377f1239031c2f1cc37226e12684a3.png',
      city: '北京',
      status: 1,
      viewCount: 328
    };
    this.setData({ skill: mockSkill });
  },

  goToChat() {
    wx.navigateTo({
      url: '/pages/chat/list'
    });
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
      url: `/pages/skill/apply?id=${skill.id}&title=${encodeURIComponent(skill.title || '')}&provide=${encodeURIComponent(skill.provideSkill)}&want=${encodeURIComponent(skill.wantSkill)}`
    });
  }
});