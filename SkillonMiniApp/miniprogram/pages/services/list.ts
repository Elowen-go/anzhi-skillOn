import { get } from '../../utils/request';
import { API_URLS } from '../../utils/config';
import type { Service } from '../../types';

interface ServiceCard {
  id: number;
  title: string;
  description: string;
  price: number;
  merchantName: string;
  merchantInitial: string;
  coverImage: string;
  rating: number;
  viewCount: number;
  salesCount: number;
  city: string;
  categoryName: string;
  badge: string;
  online: boolean;
  tags: string[];
}

Page({
  data: {
    serviceList: [] as ServiceCard[],
    searchKeyword: '',
    selectedCategory: '',
    selectedCategoryName: '',
    selectedPrice: '',
    selectedPriceLabel: '',
    selectedSort: '',
    currentTab: 'recommend',
    headerTopPadding: 56,
    menuRightSpace: 96,
    unreadCount: 3,
    page: 1,
    size: 10,
    hasMore: true,
    loading: false,
    marketTabs: [
      { id: 'recommend', name: '推荐' },
      { id: 'latest', name: '最新' },
      { id: 'rating', name: '高分' }
    ],
    categoryOptions: [
      { value: '', label: '全部分类' },
      { value: '1', label: '设计' },
      { value: '2', label: '编程' },
      { value: '3', label: '视频' },
      { value: '4', label: '音频' },
      { value: '5', label: '写作' },
      { value: '6', label: '摄影' },
      { value: '7', label: '营销' }
    ],
    priceOptions: [
      { value: '', label: '不限价格' },
      { value: '0-100', label: '100元以内' },
      { value: '100-500', label: '100-500元' },
      { value: '500-1000', label: '500-1000元' },
      { value: '1000+', label: '1000元以上' }
    ]
  },

  onLoad(options: Record<string, string>) {
    this.setSafeArea();
    if (options.keyword) {
      this.setData({ searchKeyword: decodeURIComponent(options.keyword) });
    }
    if (options.category) {
      const option = this.data.categoryOptions.find(item => item.value === options.category);
      this.setData({
        selectedCategory: options.category,
        selectedCategoryName: option?.label || ''
      });
    }
    this.loadServices();
  },

  onShow() {
    wx.hideTabBar({ animation: false });
  },

  onPullDownRefresh() {
    this.resetAndLoad(() => wx.stopPullDownRefresh());
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.setData({ page: this.data.page + 1 });
      this.loadServices();
    }
  },

  setSafeArea() {
    const systemInfo = wx.getSystemInfoSync();
    const menuButton = wx.getMenuButtonBoundingClientRect();
    const statusBarHeight = systemInfo.statusBarHeight || 24;
    const windowWidth = systemInfo.windowWidth || 375;
    this.setData({
      headerTopPadding: statusBarHeight + 8,
      menuRightSpace: Math.max(88, windowWidth - menuButton.left + 8)
    });
  },

  normalizeService(service: Service, index: number): ServiceCard {
    const source = service as Service & {
      coverImage?: string;
      city?: string;
      tags?: string;
      categoryName?: string;
    };
    const category = this.data.categoryOptions.find(item => item.value === String(source.categoryId));
    const coverImage = source.coverImage || (source.images ? source.images.split(',')[0] : '');
    const merchantName = source.merchantName || '认证服务商';
    const fallbackTags = [category?.label || '技能服务', index % 2 === 0 ? '支持定制' : '快速响应'];

    return {
      id: source.id,
      title: source.title,
      description: source.description || '',
      price: source.price,
      merchantName,
      merchantInitial: merchantName.slice(0, 1),
      coverImage,
      rating: source.rating || 5,
      viewCount: source.viewCount || 0,
      salesCount: source.salesCount || 0,
      city: source.city || ['上海', '北京', '杭州', '深圳'][index % 4],
      categoryName: source.categoryName || category?.label || '技能服务',
      badge: index === 0 ? '平台推荐' : '有技能',
      online: true,
      tags: source.tags ? source.tags.split(',').filter(Boolean).slice(0, 3) : fallbackTags
    };
  },

  async loadServices(callback?: () => void) {
    const { searchKeyword, selectedCategory, selectedPrice, selectedSort, page, size } = this.data;
    this.setData({ loading: true });

    try {
      const params: Record<string, string | number> = { page, size };
      if (searchKeyword) params.keyword = searchKeyword;
      if (selectedCategory) params.category = selectedCategory;
      if (selectedSort) params.sort = selectedSort;
      if (selectedPrice) {
        const [minPrice, maxPrice] = selectedPrice.split('-');
        if (minPrice) params.minPrice = minPrice;
        if (maxPrice) params.maxPrice = maxPrice;
      }

      const data = await get(API_URLS.service.search, params, false);
      const services = (data?.data || data || []) as Service[];
      const normalized = services.map((item, index) => this.normalizeService(item, index));
      const nextList = page === 1 ? normalized : [...this.data.serviceList, ...normalized];
      const total = data?.total || normalized.length;
      this.setData({
        serviceList: nextList,
        hasMore: nextList.length < total,
        loading: false
      });
    } catch (error) {
      console.error('加载服务失败:', error);
      this.loadMockData(page === 1);
      this.setData({ loading: false });
    } finally {
      callback?.();
    }
  },

  loadMockData(isRefresh: boolean) {
    const raw = [
      { id: 1, title: '品牌视觉与 Logo 设计，提供三套方案并支持修改', description: '适合个人品牌、工作室和初创团队。', price: 199, merchantName: '青禾设计', images: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/e87a24a200013de3fdbe032df8edebf2.png', rating: 4.9, viewCount: 1500, salesCount: 86, categoryId: 1 },
      { id: 2, title: '前端页面开发与响应式适配，可按设计稿还原', description: 'Vue、微信小程序和企业展示站均可沟通。', price: 599, merchantName: '代码工坊', images: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/a2cf960960aaaecd957b75a96c871849.png', rating: 5, viewCount: 980, salesCount: 42, categoryId: 2 },
      { id: 3, title: '商业人像与产品摄影，含基础精修和交付', description: '支持同城预约，成片风格可提前确认。', price: 299, merchantName: '光影摄影', images: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/81f05abddd71a0167719f03239bc7d6d.png', rating: 4.8, viewCount: 768, salesCount: 35, categoryId: 6 },
      { id: 4, title: '商务 PPT 设计与内容排版，让表达更清楚', description: '路演、汇报、答辩均可，支持加急。', price: 159, merchantName: '简报研究所', images: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/9ec7f15894c65340e3aa9947434505f4.png', rating: 4.7, viewCount: 2000, salesCount: 121, categoryId: 1 }
    ] as Service[];
    const mockServices = raw.map((item, index) => this.normalizeService(item, index));
    this.setData({
      serviceList: isRefresh ? mockServices : [...this.data.serviceList, ...mockServices],
      hasMore: false
    });
  },

  resetAndLoad(callback?: () => void) {
    this.setData({ page: 1, serviceList: [], hasMore: true });
    this.loadServices(callback);
  },

  switchMarketTab(e: any) {
    const tab = e.currentTarget.dataset.id as string;
    const sortMap: Record<string, string> = {
      recommend: '',
      latest: 'latest',
      rating: 'rating'
    };
    this.setData({ currentTab: tab, selectedSort: sortMap[tab] || '' });
    this.resetAndLoad();
  },

  onSearchInput(e: any) {
    this.setData({ searchKeyword: e.detail.value });
  },

  onSearch() {
    this.resetAndLoad();
  },

  showFilterMenu() {
    wx.showActionSheet({
      itemList: ['服务分类', '价格区间', '评分优先'],
      success: (res) => {
        if (res.tapIndex === 0) this.showCategoryPicker();
        if (res.tapIndex === 1) this.showPricePicker();
        if (res.tapIndex === 2) {
          this.setData({ currentTab: 'rating', selectedSort: 'rating' });
          this.resetAndLoad();
        }
      }
    });
  },

  showCategoryPicker() {
    wx.showActionSheet({
      itemList: this.data.categoryOptions.map(item => item.label),
      success: (res) => {
        const selected = this.data.categoryOptions[res.tapIndex];
        this.setData({ selectedCategory: selected.value, selectedCategoryName: selected.label });
        this.resetAndLoad();
      }
    });
  },

  showPricePicker() {
    wx.showActionSheet({
      itemList: this.data.priceOptions.map(item => item.label),
      success: (res) => {
        const selected = this.data.priceOptions[res.tapIndex];
        this.setData({ selectedPrice: selected.value, selectedPriceLabel: selected.label });
        this.resetAndLoad();
      }
    });
  },

  clearFilters() {
    this.setData({
      searchKeyword: '',
      selectedCategory: '',
      selectedCategoryName: '',
      selectedPrice: '',
      selectedPriceLabel: ''
    });
    this.resetAndLoad();
  },

  goToDetail(e: any) {
    const serviceId = e.currentTarget.dataset.id;
    wx.navigateTo({ url: `/pages/services/detail?id=${serviceId}` });
  }
});
