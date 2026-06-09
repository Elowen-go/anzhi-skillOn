import { get } from '../../utils/request';
import { API_URLS } from '../../utils/config';
import type { SkillExchange } from '../../types';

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

  onLoad() {
    this.loadSkills();
  },

  onPullDownRefresh() {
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
      
      if (searchKeyword) params.keyword = searchKeyword;
      if (selectedCity) params.city = selectedCity;
      if (selectedSkill) params.skill = selectedSkill;
      
      const data = await get(API_URLS.skill.search, params, false);
      
      const skills = data.data || data;
      const total = data.total || skills.length;
      
      if (page === 1) {
        this.setData({ skillList: skills });
      } else {
        this.setData({ skillList: [...this.data.skillList, ...skills] });
      }
      
      this.setData({ 
        hasMore: this.data.skillList.length < total,
        loading: false 
      });
      
      callback?.();
    } catch (error) {
      console.error('加载技能交换失败:', error);
      this.setData({ loading: false });
      this.loadMockData(page === 1);
      callback?.();
    }
  },

  loadMockData(isRefresh: boolean) {
    const mockSkills: SkillExchange[] = [
      { id: 1, provideSkill: 'UI设计', wantSkill: '前端开发', city: '北京', description: '5年设计经验，擅长移动端界面设计，希望寻找前端开发工程师交换技能，互相学习', viewCount: 328, userNickname: '张明设计师', userAvatar: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/3b377f1239031c2f1cc37226e12684a3.png' },
      { id: 2, provideSkill: '商业摄影', wantSkill: '后期修图', city: '上海', description: '商业摄影师，擅长产品和人像摄影，寻找后期修图师交流学习', viewCount: 256, userNickname: '李摄影', userAvatar: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/81f05abddd71a0167719f03239bc7d6d.png' },
      { id: 3, provideSkill: 'Python开发', wantSkill: '数据分析', city: '深圳', description: '3年Python开发经验，希望学习数据分析技能，可教授Python编程', viewCount: 189, userNickname: '程序员小陈', userAvatar: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/948a63b7023a6b5c3308b22193c75f03.png' },
      { id: 4, provideSkill: '视频剪辑', wantSkill: '文案写作', city: '杭州', description: '短视频剪辑达人，希望学习文案写作技巧，可分享剪辑经验', viewCount: 412, userNickname: '剪辑师阿杰', userAvatar: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/6099190596b86e2010f66b553a02b4c9.png' },
      { id: 5, provideSkill: '英语口语', wantSkill: '吉他教学', city: '成都', description: '英语专业八级，可教英语口语，想学吉他弹唱', viewCount: 167, userNickname: '英语老师Lisa', userAvatar: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/948a63b7023a6b5c3308b22193c75f03.png' }
    ];
    
    if (isRefresh) {
      this.setData({ skillList: mockSkills, hasMore: false });
    } else {
      this.setData({ skillList: [...this.data.skillList, ...mockSkills], hasMore: false });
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
    wx.showToast({ title: '发布功能开发中', icon: 'none' });
  },

  goToDetail(e: any) {
    const skillId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/skill/detail?id=${skillId}`
    });
  }
});