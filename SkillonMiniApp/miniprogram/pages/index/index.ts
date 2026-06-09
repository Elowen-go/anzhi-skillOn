import { get } from '../../utils/request';
import { API_URLS } from '../../utils/config';
import type { Service, SkillExchange } from '../../types';

Page({
  data: {
    searchKeyword: '',
    bannerList: [
      { id: 1, image: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/2133de8eb1b31eb6d3ac5f5493747ed6.png' },
      { id: 2, image: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/84b0b8da105f6b8205eea314b60a8608.png' },
      { id: 3, image: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/ea1dec87f205b5d03662e83da0189948.png' }
    ],
    currentBanner: 0,
    categoryList: [
      { id: 1, name: '设计', icon: '🎨', bgColor: '#fef2f2' },
      { id: 2, name: '编程', icon: '💻', bgColor: '#eff6ff' },
      { id: 3, name: '视频', icon: '🎬', bgColor: '#f0fdf4' },
      { id: 4, name: '音频', icon: '🎵', bgColor: '#fffbeb' },
      { id: 5, name: '写作', icon: '✍️', bgColor: '#faf5ff' },
      { id: 6, name: '摄影', icon: '📷', bgColor: '#fdf2f8' },
      { id: 7, name: '营销', icon: '📊', bgColor: '#eef2ff' }
    ],
    hotServices: [] as Service[],
    hotSkills: [] as SkillExchange[]
  },

  onLoad() {
    this.loadHotServices();
    this.loadHotSkills();
    this.startBannerAutoPlay();
  },

  onShow() {
    this.startBannerAutoPlay();
  },

  onHide() {
    this.stopBannerAutoPlay();
  },

  onUnload() {
    this.stopBannerAutoPlay();
  },

  bannerTimer: null as number | null,

  startBannerAutoPlay() {
    if (this.bannerTimer) return;
    this.bannerTimer = setInterval(() => {
      const { bannerList, currentBanner } = this.data;
      const nextIndex = (currentBanner + 1) % bannerList.length;
      this.setData({ currentBanner: nextIndex });
    }, 3000) as unknown as number;
  },

  stopBannerAutoPlay() {
    if (this.bannerTimer) {
      clearInterval(this.bannerTimer);
      this.bannerTimer = null;
    }
  },

  async loadHotServices() {
    try {
      const data = await get(API_URLS.service.hot, { topN: 4 }, false);
      const services = data.map((item: Service) => ({
        ...item,
        tag: Math.random() > 0.7 ? '热门' : Math.random() > 0.5 ? '新品' : ''
      }));
      this.setData({ hotServices: services });
    } catch (error) {
      console.error('加载热门服务失败:', error);
      this.setData({
        hotServices: [
          { id: 1, title: '专业UI界面设计 APP界面设计 网页设计', price: 299, images: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/9ec7f15894c65340e3aa9947434505f4.png', rating: 4.8, viewCount: 2300, tag: '热门' },
          { id: 2, title: '全栈网站开发 响应式HTML页面定制开发', price: 1599, images: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/52faed28f9dcd272721f1887ec72b736.png', rating: 5.0, viewCount: 1800, tag: '新品' },
          { id: 3, title: '专业视频剪辑 调色 短视频制作', price: 129, images: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/a4c97d3b2a554ae223f0738c92a38945.png', rating: 4.2, viewCount: 1200 },
          { id: 4, title: '原创文案撰写 软文 产品文案 品牌故事', price: 89, images: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/7b4e5fbb09c8ace7d6dc2265ade0c561.png', rating: 4.5, viewCount: 985 }
        ]
      });
    }
  },

  async loadHotSkills() {
    try {
      const data = await get(API_URLS.skill.hot, { topN: 2 }, false);
      this.setData({ hotSkills: data });
    } catch (error) {
      console.error('加载热门技能失败:', error);
      this.setData({
        hotSkills: [
          { id: 1, provideSkill: 'UI设计', wantSkill: '前端开发', city: '北京', description: '5年设计经验，擅长移动端界面设计，希望寻找前端开发工程师交换技能', viewCount: 328, userNickname: '张明设计师', userAvatar: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/3b377f1239031c2f1cc37226e12684a3.png' },
          { id: 2, provideSkill: '商业摄影', wantSkill: '后期修图', city: '上海', description: '商业摄影师，擅长产品和人像摄影，寻找后期修图师交流学习', viewCount: 256, userNickname: '李摄影', userAvatar: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/81f05abddd71a0167719f03239bc7d6d.png' }
        ]
      });
    }
  },

  onSearchInput(e: any) {
    this.setData({ searchKeyword: e.detail.value });
  },

  onSearch() {
    const { searchKeyword } = this.data;
    if (searchKeyword.trim()) {
      wx.navigateTo({
        url: `/pages/services/list?keyword=${encodeURIComponent(searchKeyword)}`
      });
    }
  },

  goToServices() {
    wx.switchTab({ url: '/pages/services/list' });
  },

  goToSkillExchange() {
    wx.switchTab({ url: '/pages/skill/list' });
  },

  goToActivities() {
    wx.showToast({ title: '活动中心开发中', icon: 'none' });
  },

  goToCategory() {
    wx.navigateTo({ url: '/pages/services/list' });
  },

  goToCategoryServices(e: any) {
    const categoryId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/services/list?category=${categoryId}`
    });
  },

  goToServiceDetail(e: any) {
    const serviceId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/services/detail?id=${serviceId}`
    });
  },

  goToSkillDetail(e: any) {
    const skillId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/skill/detail?id=${skillId}`
    });
  }
});