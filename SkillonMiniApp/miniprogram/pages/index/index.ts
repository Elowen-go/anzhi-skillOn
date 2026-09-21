import { get } from '../../utils/request';
import { API_URLS } from '../../utils/config';
import type { SkillExchange } from '../../types';

Page({
  data: {
    searchKeyword: '',
    // Fallback values keep the first paint below the status bar while the
    // device metrics are being read. They are replaced in onLoad.
    headerTopPadding: 58,
    menuRightSpace: 98,
    location: '安庆',
    currentTopic: 'recommend',
    currentTopicName: '推荐',
    unreadCount: 3,
    defaultAvatar: 'https://mmbiz.qpic.cn/mmbiz/icTdbqWNOwNRna42FI242Lcia07jQodd2FJGIYQfG0LAJGFxM4FbnQP6yfMxBgJ0F3YRqJCJ1aPAK2dQagdusBZg/0',
    topicList: [
      { id: 'recommend', name: '推荐', icon: '' },
      { id: 'following', name: '关注', icon: '' },
      { id: 'design', name: '设计', icon: '✿' },
      { id: 'photo', name: '相机', icon: '▣' },
      { id: 'language', name: '语言', icon: '▮' },
      { id: 'coding', name: '编程', icon: '⌘' }
    ],
    hotSkills: [] as SkillExchange[],
    loading: false
  },

  onLoad() {
    const systemInfo = wx.getSystemInfoSync();
    const menuButton = wx.getMenuButtonBoundingClientRect?.();
    const statusBarHeight = systemInfo.statusBarHeight || 24;
    const windowWidth = systemInfo.windowWidth || 375;
    const menuRightSpace = menuButton
      ? Math.max(86, windowWidth - menuButton.left + 8)
      : 98;
    const horizontalPadding = 28 * windowWidth / 750;
    const topPadding = statusBarHeight + horizontalPadding;

    this.setData({
      headerTopPadding: topPadding,
      menuRightSpace
    });
    this.loadHotSkills();
  },

  onShow() {
    // The home page owns its visual navigation bar. Hide the native bar here
    // so the floating publish action does not create a second bottom nav.
    wx.hideTabBar({ animation: false });
  },

  onHide() {
    // Keep the native tab bar hidden; all four main pages use app-tab-bar.
  },

  onUnload() {
    // Non-tab pages do not render the native tab bar.
  },

  async loadHotSkills() {
    this.setData({ loading: true });
    try {
      const data = await get(API_URLS.skill.hot, { topN: 8 }, false);
      this.setData({ hotSkills: Array.isArray(data) ? data : [], loading: false });
    } catch (error) {
      console.error('加载热门技能失败:', error);
      this.setData({
        loading: false,
        hotSkills: [
          { id: 1, provideSkill: '编程', wantSkill: '摄影', city: '安庆', description: '我来自安庆，希望找到喜欢摄影的伙伴，一起分享编程入门和创作经验。', viewCount: 328, userNickname: '安之', userAvatar: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/3b377f1239031c2f1cc37226e12684a3.png', title: '初来乍到，请多关照！', userId: 1, status: 1, createTime: '', updateTime: '' },
          { id: 2, provideSkill: '程序设计', wantSkill: '摄影技能', city: '上海', description: '程序员、摄影爱好者，也喜欢研究 AIGC。想深入学习摄影、日语和 UI 设计。', viewCount: 256, userNickname: 'time', userAvatar: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/81f05abddd71a0167719f03239bc7d6d.png', title: '寻找长期技能交换伙伴', userId: 2, status: 1, createTime: '', updateTime: '' },
          { id: 3, provideSkill: 'UI设计', wantSkill: '前端开发', city: '北京', description: '5年设计经验，擅长移动端界面设计，希望寻找前端开发工程师长期交流。', viewCount: 189, userNickname: '张明设计师', userAvatar: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/948a63b7023a6b5c3308b22193c75f03.png', title: '设计师的技能交换', userId: 3, status: 1, createTime: '', updateTime: '' }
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

  focusSearch() {
    // Tapping the shell is enough to focus the native input on the next frame.
  },

  chooseLocation() {
    const cities = ['安庆', '北京', '上海', '广州', '深圳', '杭州'];
    wx.showActionSheet({
      itemList: cities,
      success: (res) => {
        this.setData({ location: cities[res.tapIndex] });
      }
    });
  },

  showMore() {
    wx.showActionSheet({
      itemList: ['附近的人', '只看线上', '发布规则'],
      success: (res) => {
        if (res.tapIndex === 2) {
          wx.showModal({
            title: '技能交换规则',
            content: '请尊重彼此时间，友好沟通，不发布与技能交换无关的内容。',
            showCancel: false
          });
        }
      }
    });
  },

  selectTopic(e: any) {
    const topicId = e.currentTarget.dataset.id as string;
    const topic = this.data.topicList.find(item => item.id === topicId);
    this.setData({ currentTopic: topicId, currentTopicName: topic?.name || '推荐' });
  },

  showFeedFilter() {
    wx.showActionSheet({
      itemList: ['最新发布', '浏览最多', '距离最近'],
      success: () => {
        wx.showToast({ title: '筛选已更新', icon: 'success' });
      }
    });
  },

  refreshFeed() {
    this.loadHotSkills();
  },

  openPublish() {
    wx.showActionSheet({
      itemList: ['发布技能交换', '发布学习需求'],
      success: (res) => {
        if (res.tapIndex === 0) {
          wx.showToast({ title: '发布页面开发中', icon: 'none' });
        } else {
          wx.showToast({ title: '需求发布开发中', icon: 'none' });
        }
      }
    });
  },

  applySkill(e: any) {
    const skillId = e.currentTarget.dataset.id;
    wx.navigateTo({ url: `/pages/skill/detail?id=${skillId}` });
  },

  stopCardTap() {
    // Intentionally empty; catchtap keeps stat controls from opening details.
  },

  goHome() {},

  goToMessages() {
    wx.switchTab({ url: '/pages/messages/index' });
  },

  goToProfile() {
    wx.switchTab({ url: '/pages/profile/index' });
  },

  goToServices() {
    wx.switchTab({ url: '/pages/services/list' });
  },

  goToSkillExchange() {
    wx.navigateTo({ url: '/pages/skill/list' });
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
