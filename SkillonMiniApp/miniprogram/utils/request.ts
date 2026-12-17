import { STORAGE_KEYS } from './config';
import { logout } from './storage';

export type HttpMethod = 'GET' | 'POST' | 'PUT' | 'DELETE';

interface RequestOptions {
  url: string;
  method?: HttpMethod;
  data?: Record<string, unknown> | unknown[];
  header?: Record<string, string>;
  loading?: boolean;
  showError?: boolean;
}

export interface ApiPage<T> {
  records: T[];
  total: number;
  current: number;
  size: number;
  pages?: number;
}

export class ApiError extends Error {
  statusCode: number;
  code?: number;
  payload?: unknown;

  constructor(message: string, statusCode = 0, code?: number, payload?: unknown) {
    super(message);
    this.name = 'ApiError';
    this.statusCode = statusCode;
    this.code = code;
    this.payload = payload;
  }
}

let loginRedirecting = false;
let pendingLoadingRequests = 0;
let requestLoadingVisible = false;

const startRequestLoading = (): void => {
  pendingLoadingRequests += 1;
  if (requestLoadingVisible) return;
  wx.showLoading({ title: '加载中...', mask: true });
  requestLoadingVisible = true;
};

const hideRequestLoading = (): void => {
  if (!requestLoadingVisible) return;
  requestLoadingVisible = false;
  wx.hideLoading();
};

const finishRequestLoading = (): void => {
  pendingLoadingRequests -= 1;
  if (pendingLoadingRequests === 0) hideRequestLoading();
};

const redirectToLogin = (): void => {
  logout();
  if (loginRedirecting) return;
  loginRedirecting = true;
  const pages = getCurrentPages();
  const current = pages[pages.length - 1];
  const currentRoute = current ? `/${current.route}` : '';
  if (currentRoute && currentRoute !== '/pages/auth/login') {
    wx.setStorageSync(STORAGE_KEYS.PENDING_ROUTE, currentRoute);
    wx.navigateTo({
      url: '/pages/auth/login',
      complete: () => setTimeout(() => { loginRedirecting = false; }, 500)
    });
  } else {
    loginRedirecting = false;
  }
};
const showRequestError = (message: string): void => {
  // A toast replaces WeChat's loading overlay; close it before showing the toast.
  hideRequestLoading();
  wx.showToast({ title: message, icon: 'none', duration: 2200 });
};

export const request = <T = unknown>(options: RequestOptions): Promise<T> => {
  const {
    url,
    method = 'GET',
    data = {},
    header = {},
    loading = true,
    showError = true
  } = options;

  return new Promise((resolve, reject) => {
    if (loading) startRequestLoading();
    let finished = false;
    const finish = (): void => {
      if (!loading || finished) return;
      finished = true;
      finishRequestLoading();
    };

    const token = wx.getStorageSync(STORAGE_KEYS.USER_TOKEN) as string;
    const defaultHeader: Record<string, string> = { 'Content-Type': 'application/json' };
    if (token) defaultHeader.Authorization = `Bearer ${token}`;

    try {
      wx.request({
        url,
        method,
        data,
        timeout: 30000,
        header: { ...defaultHeader, ...header },
        success: (res) => {
          finish();
          const body = res.data as { code?: number; message?: string; data?: T } | undefined;
          if (res.statusCode === 401 || res.statusCode === 403 && !token) {
            if (showError) showRequestError('登录状态已失效，请重新登录');
            redirectToLogin();
            reject(new ApiError(body?.message || '未登录', res.statusCode, body?.code, body));
            return;
          }
          if (res.statusCode < 200 || res.statusCode >= 300) {
            const message = body?.message || (res.statusCode === 403 ? '没有操作权限' : '网络请求失败');
            if (showError) showRequestError(message);
            reject(new ApiError(message, res.statusCode, body?.code, body));
            return;
          }
          if (!body || (body.code !== 0 && body.code !== 200)) {
            const message = body?.message || '请求失败';
            if (showError) showRequestError(message);
            reject(new ApiError(message, res.statusCode, body?.code, body));
            return;
          }
          resolve(body.data as T);
        },
        fail: (error) => {
          finish();
          if (showError) showRequestError('网络连接失败，请稍后重试');
          reject(new ApiError(error.errMsg || '网络连接失败', 0, undefined, error));
        },
        complete: finish
      });
    } catch (error) {
      finish();
      reject(error);
    }
  });
};

export const get = <T = unknown>(url: string, data?: Record<string, unknown>, loading?: boolean): Promise<T> =>
  request<T>({ url, method: 'GET', data, loading });

export const post = <T = unknown>(url: string, data?: Record<string, unknown>, loading?: boolean): Promise<T> =>
  request<T>({ url, method: 'POST', data, loading });

export const put = <T = unknown>(url: string, data?: Record<string, unknown>, loading?: boolean): Promise<T> =>
  request<T>({ url, method: 'PUT', data, loading });

export const del = <T = unknown>(url: string, data?: Record<string, unknown>, loading?: boolean): Promise<T> =>
  request<T>({ url, method: 'DELETE', data, loading });

export const normalizePage = <T>(value: unknown): ApiPage<T> => {
  if (Array.isArray(value)) {
    return { records: value as T[], total: value.length, current: 1, size: value.length };
  }
  const page = (value || {}) as Record<string, unknown>;
  const records = (page.records || page.data || page.list || []) as T[];
  return {
    records: Array.isArray(records) ? records : [],
    total: Number(page.total ?? records.length),
    current: Number(page.current ?? page.page ?? 1),
    size: Number(page.size ?? records.length),
    pages: page.pages === undefined ? undefined : Number(page.pages)
  };
};
