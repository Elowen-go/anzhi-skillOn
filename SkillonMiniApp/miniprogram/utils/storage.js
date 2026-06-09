import { STORAGE_KEYS } from './config';
export const setStorage = (key, value) => {
 try {
 wx.setStorageSync(key, value);
 }
 catch (e) {
 console.error('Storage set error:', e);
 }
};
export const getStorage = (key) => {
 try {
 return wx.getStorageSync(key);
 }
 catch (e) {
 console.error('Storage get error:', e);
 return null;
 }
};
export const removeStorage = (key) => {
 try {
 wx.removeStorageSync(key);
 }
 catch (e) {
 console.error('Storage remove error:', e);
 }
};
export const clearStorage = () => {
 try {
 wx.clearStorageSync();
 }
 catch (e) {
 console.error('Storage clear error:', e);
 }
};
export const setUserToken = (token) => {
 setStorage(STORAGE_KEYS.USER_TOKEN, token);
};
export const getUserToken = () => {
 return getStorage(STORAGE_KEYS.USER_TOKEN);
};
export const setUserInfo = (userInfo) => {
 setStorage(STORAGE_KEYS.USER_INFO, JSON.stringify(userInfo));
};
export const getUserInfo = () => {
 const userInfo = getStorage(STORAGE_KEYS.USER_INFO);
 return userInfo ? JSON.parse(userInfo) : null;
};
export const isLoggedIn = () => {
 return !!getUserToken();
};
export const logout = () => {
 removeStorage(STORAGE_KEYS.USER_TOKEN);
 removeStorage(STORAGE_KEYS.USER_INFO);
};