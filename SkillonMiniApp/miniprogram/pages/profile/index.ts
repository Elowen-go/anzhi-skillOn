import { getOrders } from '../../api/order';
import { getUser } from '../../api/user';
import { getUserCoupons } from '../../api/coupon';
import { getMessages } from '../../api/message';
import { getCurrentUserId, getUserInfo, isLoggedIn, logout } from '../../utils/storage';
import { requireLogin } from '../../utils/auth';
import { resolveAssetUrl } from '../../utils/url';
import type { User } from '../../types';

const getDisplayName = (user?: Partial<User> | null): string => String(user?.nickname || user?.username || '技能用户').trim() || '技能用户';
const getAvatarUrl = (avatar?: string | null): string => {
  const value = String(avatar || '').trim();
  return value ? resolveAssetUrl(value) : '';
};
const getAvatarInitial = (name: string): string => name.trim().slice(0, 1) || 'S';

Page({
  data: {
    userInfo: null as User | null, isLoggedIn: false, headerTopPadding: 78, avatarUrl: '', avatarInitial: 'S', displayName: '点击登录', creditScore: 0,
    followingCount: 0, followerCount: 0, couponCount: 0, orderCount: 0, unreadCount: 0, skillTags: [] as string[],
    shortcutList: [{ action: 'liked', icon: '♥', label: '我喜欢的', color: 'pink' }, { action: 'favorites', icon: '★', label: '我的收藏', color: 'yellow' }, { action: 'history', icon: '●', label: '浏览足迹', color: 'green' }, { action: 'matching', icon: '⌁', label: '技能匹配', color: 'blue' }]
  },
  onLoad() { this.setSafeArea(); this.checkLogin(); },
  onShow() { wx.hideTabBar({ animation: false }); this.checkLogin(); },
  setSafeArea() { const systemInfo = wx.getSystemInfoSync(); const menuButton = wx.getMenuButtonBoundingClientRect(); this.setData({ headerTopPadding: Math.max((systemInfo.statusBarHeight || 24) + 52, menuButton.bottom + 18) }); },
  async checkLogin() {
    const loggedIn = isLoggedIn();
    const cached = getUserInfo() || {};
    if (!loggedIn) { this.setData({ isLoggedIn: false, userInfo: null, avatarUrl: '', avatarInitial: 'S', displayName: '点击登录', creditScore: 0, couponCount: 0, orderCount: 0, unreadCount: 0 }); return; }
    try { const user = await getUser(String(cached.id)); const displayName = getDisplayName(user); this.setData({ isLoggedIn: true, userInfo: user, avatarUrl: getAvatarUrl(user.avatar), avatarInitial: getAvatarInitial(displayName), displayName, creditScore: user.creditScore || 0, skillTags: user.city ? [user.city] : [] }); }
    catch (_error) { const displayName = getDisplayName(cached); this.setData({ isLoggedIn: true, userInfo: cached, avatarUrl: getAvatarUrl(cached.avatar), avatarInitial: getAvatarInitial(displayName), displayName, creditScore: Number(cached.creditScore || 0) }); }
    const userId = getCurrentUserId();
    if (!userId) return;
    const [orders, coupons, messages] = await Promise.allSettled([getOrders(userId, { page: 1, size: 1 }), getUserCoupons(userId), getMessages(userId)]);
    this.setData({
      orderCount: orders.status === 'fulfilled' ? orders.value.total : 0,
      couponCount: coupons.status === 'fulfilled' ? coupons.value.filter(item => item.status === 0).length : 0,
      unreadCount: messages.status === 'fulfilled' ? messages.value.records.filter(item => item.isRead === 0).length : 0
    });
  },
  editProfile() { if (requireLogin('/pages/profile/edit')) wx.navigateTo({ url: '/pages/profile/edit' }); },
  shareProfile() { wx.showShareMenu({ withShareTicket: true }); wx.showToast({ title: '可通过右上角分享', icon: 'none' }); },
  onAvatarError() { this.setData({ avatarUrl: '' }); },
  openSkillPublisher(e: WechatMiniprogram.TouchEvent) {
    if (!requireLogin('/pages/profile/index')) return;
    const mode = e.currentTarget.dataset.mode === 'demand' ? 'demand' : 'exchange';
    wx.navigateTo({ url: `/pages/skill/create?mode=${mode}` });
  },
  openMessages() {
    if (requireLogin('/pages/messages/index')) {
      wx.switchTab({ url: '/pages/messages/index' });
    }
  },
  logout() { wx.showModal({ title: '退出登录', content: '退出后需要重新登录才能使用订单和交换功能', success: ({ confirm }) => { if (confirm) { logout(); this.checkLogin(); } } }); },
  handleAction(e: WechatMiniprogram.TouchEvent) {
    const action = e.currentTarget.dataset.action as string;
    if (!isLoggedIn() && action !== 'history') { requireLogin('/pages/profile/index'); return; }
    const routes: Record<string, string> = { wallet: '/pages/coupons/list', orders: '/pages/orders/list', matching: '/pages/skill/list?mode=match', favorites: '/pages/profile/collections', liked: '/pages/profile/collections', evaluation: '/pages/profile/evaluations', history: '/pages/profile/history' };
    if (routes[action]) { wx.navigateTo({ url: routes[action] }); return; }
    if (action === 'service') { wx.showModal({ title: '客服入口', content: '请通过消息中心联系服务方；平台客服能力将在微信后台配置后开放。', showCancel: false }); return; }
    if (action === 'settings') { wx.navigateTo({ url: '/pages/profile/settings' }); return; }
    wx.showToast({ title: '该功能正在完善', icon: 'none' });
  }
});
