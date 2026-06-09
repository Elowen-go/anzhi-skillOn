import { get, post } from '../../utils/request';
import { API_URLS } from '../../utils/config';
import type { Service } from '../../types';

Page({
  data: {
    service: null as Service | null,
    isCollected: false,
    reviewList: [
      { id: 1, username: '用户A', rating: 5, content: '服务非常好，设计师很专业，沟通顺畅，交付准时，非常满意！', createTime: '2024-01-15' },
      { id: 2, username: '用户B', rating: 4, content: '整体满意，设计风格很符合我们的需求，推荐！', createTime: '2024-01-12' },
      { id: 3, username: '用户C', rating: 5, content: '第三次合作了，一如既往的好，信赖！', createTime: '2024-01-10' }
    ]
  },

  onLoad(options: any) {
    const serviceId = options?.id;
    if (serviceId) {
      this.loadServiceDetail(serviceId);
    }
  },

  async loadServiceDetail(serviceId: number) {
    try {
      const data = await get(API_URLS.service.detail + serviceId, {}, false);
      this.setData({ service: data });
    } catch (error) {
      console.error('加载服务详情失败:', error);
      this.loadMockDetail();
    }
  },

  loadMockDetail() {
    const mockService: Service = {
      id: 1,
      title: '专业UI界面设计 APP界面设计 网页设计',
      description: '拥有5年UI设计经验，专注于移动端APP设计、网页设计、小程序设计，擅长简约现代风格设计，注重用户体验和交互设计。',
      price: 299,
      categoryId: 1,
      merchantId: 1,
      merchantName: '设计师小王',
      images: 'https://design.gemcoder.com/staticResource/echoAiSystemImages/9ec7f15894c65340e3aa9947434505f4.png',
      status: 1,
      viewCount: 2300,
      salesCount: 236,
      rating: 4.8,
      isLimited: false,
      stock: 100
    };
    this.setData({ service: mockService });
  },

  toggleCollect() {
    this.setData({ isCollected: !this.data.isCollected });
    wx.showToast({
      title: this.data.isCollected ? '已收藏' : '已取消收藏',
      icon: 'none'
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

  goToChat() {
    wx.navigateTo({
      url: '/pages/chat/list'
    });
  },

  buyNow() {
    const service = this.data.service;
    if (!service) return;
    
    wx.navigateTo({
      url: `/pages/orders/create?serviceId=${service.id}&price=${service.price}&title=${encodeURIComponent(service.title)}`
    });
  }
});