import { getMySkills, getSkillMatches, getSkills } from '../../api/skill';
import type { SkillExchange, SkillExchangeMatch } from '../../types';
import { requireLogin } from '../../utils/auth';
import { getCurrentUserId } from '../../utils/storage';

interface MatchCard extends SkillExchangeMatch {
  key: string;
  matchPercent: number;
}

Page({
  data: {
    skillList: [] as SkillExchange[],
    searchKeyword: '',
    selectedCity: '',
    selectedSkill: '',
    page: 1,
    size: 10,
    hasMore: true,
    loading: false,
    loadError: false,
    matchingMode: false,
    matchList: [] as MatchCard[],
    publishedSkillCount: 0,
    matchEmptyReason: '' as '' | 'no-skill' | 'no-match',
    headerTopPadding: 48,
    cityOptions: [
      { value: '', label: '全部' },
      { value: '北京', label: '北京' },
      { value: '上海', label: '上海' },
      { value: '广州', label: '广州' },
      { value: '深圳', label: '深圳' },
      { value: '杭州', label: '杭州' },
      { value: '成都', label: '成都' }
    ],
    skillOptions: [
      { value: '', label: '全部' },
      { value: 'UI设计', label: 'UI设计' },
      { value: '前端开发', label: '前端开发' },
      { value: '后端开发', label: '后端开发' },
      { value: '摄影', label: '摄影' },
      { value: '写作', label: '写作' },
      { value: '视频剪辑', label: '视频剪辑' },
      { value: '音乐制作', label: '音乐制作' }
    ]
  },

  onLoad(options: Record<string, string>) {
    const systemInfo = wx.getSystemInfoSync();
    this.setData({ headerTopPadding: (systemInfo.statusBarHeight || 24) + 14 });

    if (options.mode === 'match') {
      this.setData({ matchingMode: true });
      if (!requireLogin('/pages/skill/list?mode=match')) return;
      this.loadMatches();
      return;
    }
    this.loadSkills();
  },

  async loadMatches() {
    const userId = getCurrentUserId();
    if (!userId) {
      requireLogin('/pages/skill/list?mode=match');
      return;
    }
    this.setData({ loading: true, loadError: false, matchEmptyReason: '' });
    try {
      const [skills, matches] = await Promise.all([
        getMySkills(userId),
        getSkillMatches(userId)
      ]);
      const publishedSkillCount = skills.filter(item => item.status === 1).length;
      const matchList = matches.map(item => ({
        ...item,
        key: String(item.skillExchange.id),
        matchPercent: Math.max(1, Math.min(100, Math.round(item.matchScore * 100)))
      }));
      this.setData({
        matchList,
        publishedSkillCount,
        matchEmptyReason: publishedSkillCount === 0 ? 'no-skill' : matchList.length === 0 ? 'no-match' : '',
        loading: false,
        hasMore: false,
        loadError: false
      });
    } catch (error) {
      console.error('加载技能匹配失败:', error);
      this.setData({ matchList: [], loading: false, hasMore: false, loadError: true });
    }
  },

  onPullDownRefresh() {
    if (this.data.matchingMode) { this.loadMatches().finally(() => wx.stopPullDownRefresh()); return; }
    this.setData({ page: 1, skillList: [], hasMore: true });
    this.loadSkills(() => {
      wx.stopPullDownRefresh();
    });
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadMore();
    }
  },

  async loadSkills(callback?: () => void) {
    const { searchKeyword, selectedCity, selectedSkill, page, size } = this.data;
    
    try {
      this.setData({ loading: true });
      
      const params: Record<string, any> = {
        page,
        size
      };
      
      if (searchKeyword || selectedSkill) params.keyword = searchKeyword || selectedSkill;
      if (selectedCity) params.city = selectedCity;
      
      const data = await getSkills(params);
      const skills = data.records;
      const total = data.total;
      
      if (page === 1) {
        this.setData({ skillList: skills });
      } else {
        this.setData({ skillList: [...this.data.skillList, ...skills] });
      }
      
      this.setData({ 
        hasMore: this.data.skillList.length < total,
        loading: false,
        loadError: false
      });
      
      callback?.();
    } catch (error) {
      console.error('加载技能交换失败:', error);
      this.setData({ loading: false, loadError: true, skillList: page === 1 ? [] : this.data.skillList });
      callback?.();
    }
  },

  loadMore() {
    this.setData({ page: this.data.page + 1 });
    this.loadSkills();
  },

  onSearchInput(e: any) {
    this.setData({ searchKeyword: e.detail.value });
  },

  onSearch() {
    this.setData({ page: 1, skillList: [], hasMore: true });
    this.loadSkills();
  },

  showCityPicker() {
    wx.showActionSheet({
      itemList: this.data.cityOptions.map(item => item.label),
      success: (res) => {
        const selected = this.data.cityOptions[res.tapIndex];
        this.setData({ selectedCity: selected.value, page: 1, skillList: [], hasMore: true });
        this.loadSkills();
      }
    });
  },

  showSkillPicker() {
    wx.showActionSheet({
      itemList: this.data.skillOptions.map(item => item.label),
      success: (res) => {
        const selected = this.data.skillOptions[res.tapIndex];
        this.setData({ selectedSkill: selected.value, page: 1, skillList: [], hasMore: true });
        this.loadSkills();
      }
    });
  },

  goToPublish() {
    wx.navigateTo({ url: '/pages/skill/create?mode=exchange' });
  },

  goBack() {
    if (getCurrentPages().length > 1) {
      wx.navigateBack();
      return;
    }
    wx.switchTab({ url: '/pages/index/index' });
  },

  retryMatches() {
    this.loadMatches();
  },

  goToMySkills() {
    wx.navigateTo({ url: '/pages/skill/mine' });
  },

  goToDetail(e: any) {
    const skillId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/skill/detail?id=${skillId}`
    });
  },

  onAvatarError(e: WechatMiniprogram.ImageError) {
    const index = Number(e.currentTarget.dataset.index);
    if (!Number.isInteger(index) || !this.data.skillList[index]) return;
    this.setData({ [`skillList[${index}].userAvatar`]: '' });
  },

  onMatchAvatarError(e: WechatMiniprogram.ImageError) {
    const index = Number(e.currentTarget.dataset.index);
    if (!Number.isInteger(index) || !this.data.matchList[index]) return;
    this.setData({ [`matchList[${index}].skillExchange.userAvatar`]: '' });
  }
});
