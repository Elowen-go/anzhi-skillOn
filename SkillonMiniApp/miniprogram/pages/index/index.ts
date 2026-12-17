import { getCategoryTree } from '../../api/category';
import { getSkillCities, getSkills } from '../../api/skill';
import type { SkillExchange } from '../../types';
import { getUserInfo } from '../../utils/storage';

interface HomeTopic {
  id: string;
  name: string;
  icon: string;
  categoryId?: number;
}

Page({
  data: {
    searchKeyword: '',
    searchFocused: false,
    activeSearchKeyword: '',
    // Fallback values keep the first paint below the status bar while the
    // device metrics are being read. They are replaced in onLoad.
    headerTopPadding: 58,
    menuRightSpace: 98,
    location: '全国',
    locationValue: '',
    currentTopic: 'recommend',
    currentTopicName: '推荐',
    sortMode: 'latest',
    sortLabel: '最新',
    unreadCount: 0,
    topicList: [{ id: 'recommend', name: '推荐', icon: '' }] as HomeTopic[],
    cityOptions: ['全国'],
    hotSkills: [] as SkillExchange[],
    loading: false,
    loadError: false
  },

  searchTimer: undefined as ReturnType<typeof setTimeout> | undefined,
  feedRequestId: 0,
  unloaded: false,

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

    const userCity = String(getUserInfo()?.city || '').trim();
    this.setData({
      headerTopPadding: topPadding,
      menuRightSpace,
      location: userCity || '全国',
      locationValue: userCity
    });
    this.initializeFilters();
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
    this.unloaded = true;
    this.cancelSearchTimer();
    this.feedRequestId += 1;
  },

  async loadFeed() {
    if (this.unloaded) return;
    this.cancelSearchTimer();
    const requestId = ++this.feedRequestId;
    const keyword = this.data.searchKeyword.trim();
    this.setData({ loading: true, loadError: false, activeSearchKeyword: keyword });
    try {
      const topic = this.data.topicList.find(item => item.id === this.data.currentTopic);
      const params: Record<string, string | number> = {
        page: 1,
        size: 8,
        sort: this.data.sortMode
      };
      if (keyword) params.keyword = keyword;
      if (this.data.locationValue) params.city = this.data.locationValue;
      if (topic?.categoryId) params.categoryId = topic.categoryId;

      const data = await getSkills(params);
      if (this.unloaded || requestId !== this.feedRequestId) return;
      this.setData({ hotSkills: data.records, loading: false, loadError: false });
    } catch (error) {
      if (this.unloaded || requestId !== this.feedRequestId) return;
      console.error('加载首页技能失败:', error);
      this.setData({ loading: false, hotSkills: [], loadError: true });
    }
  },

  async initializeFilters() {
    try {
      const [categories, cities] = await Promise.all([getCategoryTree(), getSkillCities()]);
      const topicList: HomeTopic[] = [
        { id: 'recommend', name: '推荐', icon: '' },
        ...categories.map(category => ({
          id: `category-${category.id}`,
          name: category.name,
          icon: '',
          categoryId: category.id
        }))
      ];
      const cityOptions = Array.from(new Set([
        '全国',
        this.data.locationValue,
        ...cities.map(city => city.trim()).filter(Boolean)
      ].filter(Boolean)));
      if (!this.unloaded) this.setData({ topicList, cityOptions });
    } catch (error) {
      console.error('加载首页筛选项失败:', error);
    } finally {
      this.loadFeed();
    }
  },

  cancelSearchTimer() {
    if (this.searchTimer !== undefined) {
      clearTimeout(this.searchTimer);
      this.searchTimer = undefined;
    }
  },

  onSearchInput(e: WechatMiniprogram.CustomEvent<{ value: string }>) {
    this.setData({ searchKeyword: e.detail.value });
    this.cancelSearchTimer();
    // Invalidate in-flight results as soon as the query changes.
    this.feedRequestId += 1;
    this.searchTimer = setTimeout(() => {
      this.searchTimer = undefined;
      this.loadFeed();
    }, 600);
  },

  onSearch() {
    const searchKeyword = this.data.searchKeyword.trim();
    this.setData({ searchKeyword, searchFocused: false }, () => this.loadFeed());
  },

  clearSearch() {
    this.setData({ searchKeyword: '', searchFocused: true }, () => this.loadFeed());
  },

  focusSearch() {
    this.setData({ searchFocused: true });
  },

  onSearchBlur() {
    this.setData({ searchFocused: false });
  },

  chooseLocation() {
    const cities = this.data.cityOptions;
    if (cities.length <= 1) {
      wx.showToast({ title: '暂无可选城市', icon: 'none' });
      return;
    }
    wx.showActionSheet({
      itemList: cities,
      success: (res) => {
        const location = cities[res.tapIndex];
        this.setData({
          location,
          locationValue: location === '全国' ? '' : location
        }, () => this.loadFeed());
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
    if (!topic || topicId === this.data.currentTopic) return;
    this.setData({ currentTopic: topicId, currentTopicName: topic.name }, () => this.loadFeed());
  },

  showFeedFilter() {
    const filters = [
      { mode: 'latest', label: '最新' },
      { mode: 'views', label: '浏览最多' },
      { mode: 'applications', label: '申请最多' }
    ];
    wx.showActionSheet({
      itemList: filters.map(item => item.label),
      success: (res) => {
        const selected = filters[res.tapIndex];
        this.setData({ sortMode: selected.mode, sortLabel: selected.label }, () => this.loadFeed());
      }
    });
  },

  refreshFeed() {
    this.loadFeed();
  },

  handleEmptyAction() {
    if (this.data.loadError) {
      this.refreshFeed();
      return;
    }
    if (this.data.activeSearchKeyword) {
      this.clearSearch();
      return;
    }
    this.openPublish();
  },

  openPublish() {
    wx.navigateTo({ url: '/pages/skill/create?mode=exchange' });
  },

  applySkill(e: any) {
    const skillId = e.currentTarget.dataset.id;
    wx.navigateTo({ url: `/pages/skill/detail?id=${skillId}` });
  },

  stopCardTap() {
    // Intentionally empty; catchtap keeps stat controls from opening details.
  },

  onAvatarError(e: WechatMiniprogram.ImageError) {
    const index = Number(e.currentTarget.dataset.index);
    if (!Number.isInteger(index) || !this.data.hotSkills[index]) return;
    this.setData({ [`hotSkills[${index}].userAvatar`]: '' });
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
