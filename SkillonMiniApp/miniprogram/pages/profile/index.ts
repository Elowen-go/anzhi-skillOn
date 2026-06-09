import { getUserInfo, isLoggedIn } from '../../utils/storage';

Page({
  data: {
    userInfo: {},
    isLoggedIn: false,
    menuList: [
      { id: 1, icon: '📋', label: '我的订单', url: '/pages/orders/list', badge: '2' },
      { id: 2, icon: '🤝', label: '技能交换', url: '/pages/skill/list' },
      { id: 3, icon: '❤️', label: '我的收藏', url: '/pages/profile/collections' },
      { id: 4, icon: '🎫', label: '优惠券', url: '/pages/coupons/list', badge: '3' },
      { id: 5, icon: '💬', label: '消息中心', url: '/pages/messages/index', badge: '3' }
    ],
    serviceMenuList: [
      { id: 6, icon: '💼', label: '成为商家', url: '/pages/profile/become-merchant' },
      { id: 7, icon: '📝', label: '发布服务', url: '/pages/services/create' },
      { id: 8, icon: '🌟', label: '发布技能', url: '/pages/skill/create' }
    ],
    settingMenuList: [
      { id: 9, icon: '⚙️', label: '设置', url: '/pages/profile/settings' },
      { id: 10, icon: '📞', label: '联系客服', url: '/pages/profile/contact' },
      { id: 11, icon: 'ℹ️', label: '关于我们', url: '/pages/profile/about' }
    ]
  },

  onLoad() {
    this.checkLogin();
  },

  onShow() {
    this.checkLogin();
  },

  checkLogin() {
    const loggedIn = isLoggedIn();
    const user = getUserInfo();
    this.setData({ isLoggedIn: loggedIn, userInfo: user || {} });
  },

  goToLogin() {
    wx.showToast({ title: '登录功能开发中', icon: 'none' });
  },

  goToPage(e: any) {
    const url = e.currentTarget.dataset.url;
    
    if (url === '/pages/orders/list' || url === '/pages/skill/list') {
      wx.switchTab({ url });
    } else {
      wx.navigateTo({ url });
    }
  }
});