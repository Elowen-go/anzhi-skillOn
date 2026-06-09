import { get } from '../../utils/request';
import { API_URLS } from '../../utils/config';
import type { Service } from '../../types';

Page({
  data: {
    serviceList: [] as Service[],
    searchKeyword: '',
    selectedCategory: '',
    selectedPrice: '',
    selectedSort: '',
    page: 1,
    size: 10,
    hasMore: true,
    loading: false,
    categoryOptions: [
      { value: '', label: '全部' },
      { value: '1', label: '设计' },
      { value: '2', label: '编程' },
      { value: '3', label: '视频' },
      { value: '4', label: '音频' },
      { value: '5', label: '写作' },
      { value: '6', label: '摄影' },
      { value: '7', label: '营销' }
    ],
    priceOptions: [
      { value: '', label: '任意' },
      { value: '0-100', label: '0-100元' },
      { value: '100-500', label: '100-500元' },
      { value: '500-1000', label: '500-1000元' },
      { value: '1000+', label: '1000元以上' }
    ],
    sortOptions: [
      { value: '', label: '综合' },
      { value: 'price_asc', label: '价格升序' },
      { value: 'price_desc', label: '价格降序' },
      { value: 'sales', label: '销量优先' },
      { value: 'rating', label: '评分优先' }
    ]
  },

  onLoad(options: any) {
    if (options?.keyword) {
      this.setData({ searchKeyword: decodeURIComponent(options.keyword) });
    }
    if (options?.category) {
      this.setData({ selectedCategory: options.category });
    }
    this.loadServices();
  },

  onPullDownRefresh() {
    this.setData({ page: 1, serviceList: [], hasMore: true });
    this.loadServices(() => {
      wx.stopPullDownRefresh();
    });
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadMore();
    }
  },

  async loadServices(callback?: () => void) {
    const { searchKeyword, selectedCategory, selectedPrice, selectedSort, page, size } = this.data;
    
    try {
      this.setData({ loading: true });
      
      const params: Record<string, any> = {
        page,
        size
      };
      
      if (searchKeyword) params.keyword = searchKeyword;
      if (selectedCategory) params.category = selectedCategory;
      if (selectedSort) params.sort = selectedSort;
      
      if (selectedPrice) {
        const priceRange = selectedPrice.split('-');
        if (priceRange[0]) params.minPrice = priceRange[0];
        if (priceRange[1] && priceRange[1] !== '+') params.maxPrice = priceRange[1];
      }
      
      const data = await get(API_URLS.service.search, params, false);
      
      const services = data.data || data;
      const total = data.total || services.length;
      
      if (page === 1) {
        this.setData({ serviceList: services });
      } else {
        this.setData({ serviceList: [...this.data.serviceList, ...services] });
      }
      
      this.setData({ 
        hasMore: this.data.serviceList.length < total,
        loading: false 
      });
      
      callback?.();
    } catch (error) {
      console.error('加载服务失败:', error);
      this.setData({ loading: false });
      this.loadMockData(page === 1);
      callback?.();
    }
  },

  loadMockData(isRefresh: boolean) {
    const mockServices: Service[] = [
      { id: 1, title: '品牌Logo设计 企业商标设计 原创设计', price: 199, images: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/e87a24a200013de3fdbe032df8edebf2.png', rating: 4.3, merchantName: '设计师小王', viewCount: 1500 },
      { id: 2, title: '网站SEO优化 搜索引擎排名优化', price: 899, images: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/11c17e3299cbf81af4f39079dd68f0b6.png', rating: 4.7, merchantName: '营销专家', viewCount: 800 },
      { id: 3, title: '原创插画设计 人物插画 商业插画定制', price: 399, images: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/2e340bf2036957f7b0f320805044a2e4.png', rating: 4.4, merchantName: '插画师阿雅', viewCount: 1200 },
      { id: 4, title: '原生APP开发 iOS安卓应用定制开发', price: 5999, images: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/a2cf960960aaaecd957b75a96c871849.png', rating: 5.0, merchantName: '程技术团队', viewCount: 600 },
      { id: 5, title: '专业PPT设计 商务演示文稿制作', price: 159, images: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/9ec7f15894c65340e3aa9947434505f4.png', rating: 4.6, merchantName: 'PPT达人', viewCount: 2000 },
      { id: 6, title: 'UI/UX设计 用户体验设计 界面优化', price: 499, images: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/52faed28f9dcd272721f1887ec72b736.png', rating: 4.8, merchantName: '设计工作室', viewCount: 900 }
    ];
    
    if (isRefresh) {
      this.setData({ serviceList: mockServices, hasMore: false });
    } else {
      this.setData({ serviceList: [...this.data.serviceList, ...mockServices], hasMore: false });
    }
  },

  loadMore() {
    this.setData({ page: this.data.page + 1 });
    this.loadServices();
  },

  onSearchInput(e: any) {
    this.setData({ searchKeyword: e.detail.value });
  },

  onSearch() {
    this.setData({ page: 1, serviceList: [], hasMore: true });
    this.loadServices();
  },

  showCategoryPicker() {
    wx.showActionSheet({
      itemList: this.data.categoryOptions.map(item => item.label),
      success: (res) => {
        const selected = this.data.categoryOptions[res.tapIndex];
        this.setData({ selectedCategory: selected.value, page: 1, serviceList: [], hasMore: true });
        this.loadServices();
      }
    });
  },

  showPricePicker() {
    wx.showActionSheet({
      itemList: this.data.priceOptions.map(item => item.label),
      success: (res) => {
        const selected = this.data.priceOptions[res.tapIndex];
        this.setData({ selectedPrice: selected.value, page: 1, serviceList: [], hasMore: true });
        this.loadServices();
      }
    });
  },

  showSortPicker() {
    wx.showActionSheet({
      itemList: this.data.sortOptions.map(item => item.label),
      success: (res) => {
        const selected = this.data.sortOptions[res.tapIndex];
        this.setData({ selectedSort: selected.value, page: 1, serviceList: [], hasMore: true });
        this.loadServices();
      }
    });
  },

  getCategoryName(value: string) {
    const option = this.data.categoryOptions.find(opt => opt.value === value);
    return option?.label || '全部';
  },

  getSortName(value: string) {
    const option = this.data.sortOptions.find(opt => opt.value === value);
    return option?.label || '综合';
  },

  goToDetail(e: any) {
    const serviceId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/services/detail?id=${serviceId}`
    });
  }
});