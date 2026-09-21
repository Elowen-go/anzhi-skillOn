import { getUserInfo, isLoggedIn } from '../../utils/storage';

Page({
  data: {
    userInfo: {} as Record<string, any>,
    isLoggedIn: false,
    headerTopPadding: 78,
    avatarUrl: 'https://mmbiz.qpic.cn/mmbiz/icTdbqWNOwNRna42FI242Lcia07jQodd2FJGIYQfG0LAJGFxM4FbnQP6yfMxBgJ0F3YRqJCJ1aPAK2dQagdusBZg/0',
    displayName: '安之',
    creditScore: 100,
    followingCount: 0,
    followerCount: 0,
    couponCount: 3,
    orderCount: 0,
    unreadCount: 3,
    skillTags: ['编程', '摄影'],
    shortcutList: [
      { action: 'liked', icon: '♥', label: '我喜欢的', color: 'pink' },
      { action: 'favorites', icon: '★', label: '我的收藏', color: 'yellow' },
      { action: 'history', icon: '●', label: '浏览足迹', color: 'green' },
      { action: 'matching', icon: '⌁', label: '技能匹配', color: 'blue' }
    ]
  },

  onLoad() {
    this.setSafeArea();
    this.checkLogin();
  },

  onShow() {
    wx.hideTabBar({ animation: false });
    this.checkLogin();
  },

  setSafeArea() {
    const systemInfo = wx.getSystemInfoSync();
    const menuButton = wx.getMenuButtonBoundingClientRect();
    const statusBarHeight = systemInfo.statusBarHeight || 24;
    this.setData({
      headerTopPadding: Math.max(statusBarHeight + 52, menuButton.bottom + 18)
    });
  },

  checkLogin() {
    const loggedIn = isLoggedIn();
    const user = getUserInfo() || {};
    this.setData({
      isLoggedIn: loggedIn,
      userInfo: user,
      avatarUrl: user.avatar || this.data.avatarUrl,
      displayName: loggedIn ? (user.nickname || user.username || '技能用户') : '点击登录',
      creditScore: user.creditScore || 100
    });
  },

  editProfile() {
    wx.showToast({
      title: this.data.isLoggedIn ? '资料编辑页待接入' : '登录功能待接入',
      icon: 'none'
    });
  },

  shareProfile() {
    wx.showShareMenu({ withShareTicket: true });
    wx.showToast({ title: '可通过右上角分享', icon: 'none' });
  },

  enableNotifications() {
    wx.showToast({ title: '已开启站内消息提醒', icon: 'success' });
  },

  handleAction(e: any) {
    const action = e.currentTarget.dataset.action as string;
    const routes: Record<string, string> = {
      wallet: '/pages/coupons/list',
      orders: '/pages/orders/list',
      skills: '/pages/skill/create?mode=exchange',
      matching: '/pages/skill/list'
    };

    if (routes[action]) {
      wx.navigateTo({ url: routes[action] });
      return;
    }

    const messages: Record<string, string> = {
      liked: '喜欢列表待接入',
      favorites: '收藏列表待接入',
      history: '浏览足迹待接入',
      evaluation: '评价页面待接入',
      service: '客服功能待接入',
      settings: '设置页面待接入'
    };
    wx.showToast({ title: messages[action] || '功能开发中', icon: 'none' });
  }
});
