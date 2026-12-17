import { STORAGE_KEYS } from './config';

export const setStorage = (key: string, value: any): void => {
  try {
    wx.setStorageSync(key, value);
  } catch (e) {
    console.error('Storage set error:', e);
  }
};

export const getStorage = (key: string): any => {
  try {
    return wx.getStorageSync(key);
  } catch (e) {
    console.error('Storage get error:', e);
    return null;
  }
};

export const removeStorage = (key: string): void => {
  try {
    wx.removeStorageSync(key);
  } catch (e) {
    console.error('Storage remove error:', e);
  }
};

export const clearStorage = (): void => {
  try {
    wx.clearStorageSync();
  } catch (e) {
    console.error('Storage clear error:', e);
  }
};

export const setUserToken = (token: string): void => {
  setStorage(STORAGE_KEYS.USER_TOKEN, token);
};

export const getUserToken = (): string | null => {
  return getStorage(STORAGE_KEYS.USER_TOKEN);
};

export const setUserInfo = (userInfo: any): void => {
  setStorage(STORAGE_KEYS.USER_INFO, userInfo);
};

export const getUserInfo = (): any | null => {
  const userInfo = getStorage(STORAGE_KEYS.USER_INFO);
  if (!userInfo) return null;
  if (typeof userInfo === 'string') {
    try {
      return JSON.parse(userInfo);
    } catch (_error) {
      return null;
    }
  }
  return userInfo;
};

export const isLoggedIn = (): boolean => {
  return !!getUserToken();
};

export const logout = (): void => {
  removeStorage(STORAGE_KEYS.USER_TOKEN);
  removeStorage(STORAGE_KEYS.USER_INFO);
};

export const getCurrentUserId = (): string | null => {
  const user = getUserInfo();
  return user?.id ? String(user.id) : null;
};
