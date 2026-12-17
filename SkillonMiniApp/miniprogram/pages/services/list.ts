import { getServices } from '../../api/service';
import type { Service } from '../../types';

interface ServiceCard {
  id: string | number;
  title: string;
  description: string;
  price: number;
  merchantName: string;
  merchantInitial: string;
  coverImage: string;
  rating: number;
  ratingText: string;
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
    unreadCount: 0,
    page: 1,
    size: 10,
    hasMore: true,
    loading: false,
    loadError: false,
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
      { value: '1000-999999', label: '1000元以上' }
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

  normalizeService(service: Service): ServiceCard {
    const source = service as Service & {
      coverImage?: string;
      city?: string;
      tags?: string;
      categoryName?: string;
    };
    const category = this.data.categoryOptions.find(item => item.value === String(source.categoryId));
    const coverImage = source.coverImage || (source.images ? source.images.split(',')[0] : '');
    const merchantName = source.merchantName || '认证服务商';
    const fallbackTags = [category?.label || '技能服务'];

    return {
      id: source.id,
      title: source.title,
      description: source.description || '',
      price: source.price,
      merchantName,
      merchantInitial: merchantName.slice(0, 1),
      coverImage,
      rating: source.rating || 0,
      ratingText: source.rating ? `${Number(source.rating).toFixed(1)} 分` : '暂无评分',
      viewCount: source.viewCount || 0,
      salesCount: source.salesCount || 0,
      city: source.city || '位置未填写',
      categoryName: source.categoryName || category?.label || '技能服务',
      badge: '技能服务',
      online: false,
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
      if (selectedPrice) params.priceRange = selectedPrice;

      const data = await getServices(params);
      const normalized = data.records.map(item => this.normalizeService(item));
      const nextList = page === 1 ? normalized : [...this.data.serviceList, ...normalized];
      const total = data.total;
      this.setData({
        serviceList: nextList,
        hasMore: nextList.length < total,
        loading: false,
        loadError: false
      });
    } catch (error) {
      console.error('加载服务失败:', error);
      this.setData({ loading: false, loadError: true, serviceList: page === 1 ? [] : this.data.serviceList });
    } finally {
      callback?.();
    }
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
