import { STORAGE_KEYS } from './config';
import { getCurrentUserId, isLoggedIn } from './storage';

export const requireLogin = (redirectUrl?: string): boolean => {
  if (isLoggedIn() && getCurrentUserId()) return true;

  if (redirectUrl) {
    wx.setStorageSync(STORAGE_KEYS.PENDING_ROUTE, redirectUrl);
  }
  wx.navigateTo({ url: '/pages/auth/login' });
  return false;
};

export const consumePendingRoute = (): string => {
  const route = wx.getStorageSync(STORAGE_KEYS.PENDING_ROUTE) as string;
  wx.removeStorageSync(STORAGE_KEYS.PENDING_ROUTE);
  return route || '/pages/profile/index';
};

export const navigateAfterLogin = (): void => {
  const target = consumePendingRoute();
  const tabPages = [
    '/pages/index/index',
    '/pages/services/list',
    '/pages/messages/index',
    '/pages/profile/index'
  ];
  const path = target.split('?')[0];
  if (tabPages.includes(path)) wx.switchTab({ url: path });
  else wx.redirectTo({ url: target });
};

