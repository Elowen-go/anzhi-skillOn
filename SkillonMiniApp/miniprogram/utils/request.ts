import { STORAGE_KEYS } from './config';

interface RequestOptions {
  url: string;
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE';
  data?: Record<string, any>;
  header?: Record<string, string>;
  loading?: boolean;
}

export const request = (options: RequestOptions): Promise<any> => {
  const { url, method = 'GET', data = {}, header = {}, loading = true } = options;

  return new Promise((resolve, reject) => {
    if (loading) {
      wx.showLoading({
        title: '加载中...',
        mask: true
      });
    }

    const token = wx.getStorageSync(STORAGE_KEYS.USER_TOKEN);
    const defaultHeader: Record<string, string> = {
      'Content-Type': 'application/json'
    };

    if (token) {
      defaultHeader['Authorization'] = `Bearer ${token}`;
    }

    wx.request({
      url,
      method,
      data,
      header: { ...defaultHeader, ...header },
      success: (res) => {
        if (loading) {
          wx.hideLoading();
        }

        if (res.statusCode === 200) {
          const response = res.data;
          if (response.code === 0 || response.code === 200) {
            resolve(response.data);
          } else {
            wx.showToast({
              title: response.message || '请求失败',
              icon: 'none'
            });
            reject(response);
          }
        } else if (res.statusCode === 401) {
          wx.showToast({
            title: '登录已过期，请重新登录',
            icon: 'none'
          });
          wx.removeStorageSync(STORAGE_KEYS.USER_TOKEN);
          wx.removeStorageSync(STORAGE_KEYS.USER_INFO);
          reject(res);
        } else {
          wx.showToast({
            title: '网络错误',
            icon: 'none'
          });
          reject(res);
        }
      },
      fail: (err) => {
        if (loading) {
          wx.hideLoading();
        }
        wx.showToast({
          title: '网络请求失败',
          icon: 'none'
        });
        reject(err);
      }
    });
  });
};

export const get = (url: string, data?: Record<string, any>, loading?: boolean): Promise<any> => {
  return request({ url, method: 'GET', data, loading });
};

export const post = (url: string, data?: Record<string, any>, loading?: boolean): Promise<any> => {
  return request({ url, method: 'POST', data, loading });
};

export const put = (url: string, data?: Record<string, any>, loading?: boolean): Promise<any> => {
  return request({ url, method: 'PUT', data, loading });
};

export const del = (url: string, data?: Record<string, any>, loading?: boolean): Promise<any> => {
  return request({ url, method: 'DELETE', data, loading });
};