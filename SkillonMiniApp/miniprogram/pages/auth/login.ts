import { API_URLS } from '../../utils/config';
import { post } from '../../utils/request';
import { setUserInfo, setUserToken } from '../../utils/storage';
import { navigateAfterLogin } from '../../utils/auth';
import type { AuthSession } from '../../types';

Page({
  data: {
    headerTopPadding: 52,
    mode: 'wechat',
    username: '',
    password: '',
    submitting: false
  },

  onLoad() {
    const system = wx.getSystemInfoSync();
    const menu = wx.getMenuButtonBoundingClientRect();
    this.setData({
      headerTopPadding: Math.max((system.statusBarHeight || 24) + 8, menu.top)
    });
  },

  goBack() {
    wx.navigateBack({ fail: () => wx.switchTab({ url: '/pages/index/index' }) });
  },

  switchMode(e: WechatMiniprogram.TouchEvent) {
    this.setData({ mode: e.currentTarget.dataset.mode });
  },

  onUsernameInput(e: WechatMiniprogram.Input) {
    this.setData({ username: e.detail.value });
  },

  onPasswordInput(e: WechatMiniprogram.Input) {
    this.setData({ password: e.detail.value });
  },

  saveSession(session: AuthSession) {
    setUserToken(session.token);
    setUserInfo(session.user);
    wx.showToast({ title: '登录成功', icon: 'success' });
    setTimeout(navigateAfterLogin, 500);
  },

  loginWithWechat() {
    if (this.data.submitting) return;
    this.setData({ submitting: true });
    wx.login({
      success: async ({ code }) => {
        if (!code) {
          wx.showToast({ title: '未能获取微信登录凭证', icon: 'none' });
          this.setData({ submitting: false });
          return;
        }
        try {
          const session = await post<AuthSession>(API_URLS.auth.wechat, { code });
          this.saveSession(session);
        } catch (_error) {
          // The request layer displays the backend error.
        } finally {
          this.setData({ submitting: false });
        }
      },
      fail: () => {
        this.setData({ submitting: false });
        wx.showToast({ title: '微信授权失败，请重试', icon: 'none' });
      }
    });
  },

  async loginWithAccount() {
    if (this.data.submitting) return;
    const username = this.data.username.trim();
    if (!username || !this.data.password) {
      wx.showToast({ title: '请输入账号和密码', icon: 'none' });
      return;
    }
    this.setData({ submitting: true });
    try {
      const session = await post<AuthSession>(API_URLS.auth.login, {
        username,
        password: this.data.password
      });
      this.saveSession(session);
    } catch (_error) {
      // The request layer displays the backend error.
    } finally {
      this.setData({ submitting: false });
    }
  }
});
