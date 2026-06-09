import { get } from '../../utils/request';
import { API_URLS, ORDER_STATUS_MAP, ORDER_STATUS_COLOR } from '../../utils/config';
Page({
  data: {
    order: {}
  },
  onLoad(options) {
    const orderId = options?.id;
    if (orderId) {
      this.loadOrderDetail(orderId);
    }
  },
  async loadOrderDetail(orderId) {
    try {
      const data = await get(API_URLS.order.detail + orderId, {}, false);
      this.setData({ order: data });
    }
    catch (error) {
      console.error('加载订单详情失败:', error);
      this.loadMockDetail();
    }
  },
  loadMockDetail() {
    const mockOrder = {
      id: 1,
      orderNo: 'SKL20240115001',
      serviceName: '专业UI界面设计 APP界面设计',
      price: 299,
      status: 0,
      createTime: '2024-01-15 14:30:00'
    };
    this.setData({ order: mockOrder });
  },
  getStatusText(status) {
    return ORDER_STATUS_MAP[status] || '未知';
  },
  getStatusColor(status) {
    return ORDER_STATUS_COLOR[status] || '#999999';
  },
  goToChat() {
    wx.navigateTo({
      url: '/pages/chat/list'
    });
  },
  goBack() {
    wx.navigateBack();
  },
  payNow() {
    wx.showToast({ title: '支付功能开发中', icon: 'none' });
  },
  confirmComplete() {
    wx.showModal({
      title: '确认完成',
      content: '确认服务已完成？',
      success: async (res) => {
        if (res.confirm) {
          wx.showToast({ title: '确认成功', icon: 'success' });
          setTimeout(() => {
            wx.navigateBack();
          }, 1500);
        }
      }
    });
  }
});