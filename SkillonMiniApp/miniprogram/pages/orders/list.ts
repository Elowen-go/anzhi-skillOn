import { get, post } from '../../utils/request';
import { API_URLS, ORDER_STATUS_MAP, ORDER_STATUS_COLOR } from '../../utils/config';
import type { Order } from '../../types';

Page({
  data: {
    orderList: [] as Order[],
    currentStatus: '',
    orderStatusOptions: [
      { value: '', label: '全部' },
      { value: '0', label: '待支付' },
      { value: '1', label: '待接单' },
      { value: '2', label: '待接单' },
      { value: '3', label: '进行中' },
      { value: '4', label: '已完成' },
      { value: '9', label: '已取消' }
    ],
    currentStatusLabel: '全部'
  },

  onLoad() {
    this.loadOrders();
  },

  onShow() {
    this.loadOrders();
  },

  async loadOrders() {
    const { currentStatus } = this.data;
    
    try {
      const params: Record<string, any> = {};
      if (currentStatus) params.status = currentStatus;
      
      const data = await get(API_URLS.order.list + '1', params, false);
      const orders = data.data || data;
      this.setData({ orderList: orders });
    } catch (error) {
      console.error('加载订单失败:', error);
      this.loadMockOrders();
    }
  },

  loadMockOrders() {
    const mockOrders: Order[] = [
      { id: 1, orderNo: 'SKL20240115001', serviceName: '专业UI界面设计 APP界面设计', price: 299, status: 0, createTime: '2024-01-15 14:30:00' },
      { id: 2, orderNo: 'SKL20240114002', serviceName: '品牌Logo设计 企业商标设计', price: 199, status: 2, createTime: '2024-01-14 10:20:00' },
      { id: 3, orderNo: 'SKL20240113003', serviceName: '专业PPT设计 商务演示文稿', price: 159, status: 3, createTime: '2024-01-13 16:45:00' },
      { id: 4, orderNo: 'SKL20240112004', serviceName: '原创插画设计 人物插画', price: 399, status: 4, createTime: '2024-01-12 09:15:00' },
      { id: 5, orderNo: 'SKL20240110005', serviceName: '网站SEO优化 搜索引擎排名', price: 899, status: 9, createTime: '2024-01-10 11:30:00' }
    ];
    
    const filteredOrders = this.data.currentStatus 
      ? mockOrders.filter(order => order.status.toString() === this.data.currentStatus)
      : mockOrders;
    
    this.setData({ orderList: filteredOrders });
  },

  switchStatus(e: any) {
    const value = e.currentTarget.dataset.value;
    const option = this.data.orderStatusOptions.find(opt => opt.value === value);
    this.setData({ 
      currentStatus: value, 
      currentStatusLabel: option?.label || '全部' 
    });
    this.loadOrders();
  },

  getStatusText(status: number) {
    return ORDER_STATUS_MAP[status] || '未知';
  },

  getStatusColor(status: number) {
    return ORDER_STATUS_COLOR[status] || '#999999';
  },

  cancelOrder(e: any) {
    const orderId = e.currentTarget.dataset.id;
    wx.showModal({
      title: '取消订单',
      content: '确定要取消该订单吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            await post(API_URLS.order.cancel + orderId, {});
            wx.showToast({ title: '取消成功', icon: 'success' });
            this.loadOrders();
          } catch (error) {
            wx.showToast({ title: '取消失败', icon: 'none' });
          }
        }
      }
    });
  },

  payOrder(e: any) {
    const orderId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/orders/detail?id=${orderId}`
    });
  },

  confirmOrder(e: any) {
    const orderId = e.currentTarget.dataset.id;
    wx.showModal({
      title: '确认完成',
      content: '确认服务已完成？',
      success: async (res) => {
        if (res.confirm) {
          try {
            await post(API_URLS.order.complete + orderId, {});
            wx.showToast({ title: '确认成功', icon: 'success' });
            this.loadOrders();
          } catch (error) {
            wx.showToast({ title: '确认失败', icon: 'none' });
          }
        }
      }
    });
  },

  goToEvaluate(e: any) {
    const orderId = e.currentTarget.dataset.id;
    wx.showToast({ title: '评价功能开发中', icon: 'none' });
  },

  goToChat() {
    wx.navigateTo({
      url: '/pages/chat/list'
    });
  }
});