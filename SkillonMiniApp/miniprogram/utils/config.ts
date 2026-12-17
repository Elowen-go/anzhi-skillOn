import { getApiBaseUrl } from './env';

export const BASE_URL = getApiBaseUrl();

export const API_URLS = {
  auth: {
    login: `${BASE_URL}/auth/login`,
    wechat: `${BASE_URL}/auth/wechat`,
    register: `${BASE_URL}/auth/register`,
    logout: `${BASE_URL}/auth/logout`
  },
  service: {
    search: `${BASE_URL}/service/search`,
    detail: `${BASE_URL}/service/`,
    hot: `${BASE_URL}/service/hot`
  },
  skill: {
    create: `${BASE_URL}/skill-exchange`,
    search: `${BASE_URL}/skill-exchange/search`,
    detail: `${BASE_URL}/skill-exchange/`,
    apply: `${BASE_URL}/skill-exchange/apply/`,
    hot: `${BASE_URL}/skill-exchange/hot`,
    cities: `${BASE_URL}/skill-exchange/cities`,
    myApplications: `${BASE_URL}/skill-exchange/my-applications/`
  },
  order: {
    create: `${BASE_URL}/order`,
    list: `${BASE_URL}/order/user/`,
    detail: `${BASE_URL}/order/`,
    byNo: `${BASE_URL}/order/no/`,
    cancel: `${BASE_URL}/order/cancel/`,
    pay: `${BASE_URL}/order/pay/`,
    complete: `${BASE_URL}/order/complete/`
  },
  message: {
    list: `${BASE_URL}/messages/receiver/`,
    unread: `${BASE_URL}/messages/unread/`,
    unreadCount: `${BASE_URL}/messages/unread-count/`,
    markRead: `${BASE_URL}/messages/read/`,
    markAllRead: `${BASE_URL}/messages/read-all/`
  },
  user: {
    info: `${BASE_URL}/user/`,
    update: `${BASE_URL}/user/profile`,
    changePassword: `${BASE_URL}/user/change-password`
  },
  chat: {
    conversations: `${BASE_URL}/chat/conversations/`,
    messages: `${BASE_URL}/chat/messages/`,
    send: `${BASE_URL}/chat/messages`,
    unreadCount: `${BASE_URL}/chat/messages/unread/total/`
  },
  coupon: {
    list: `${BASE_URL}/coupons/merchant/`,
    userCoupons: `${BASE_URL}/user-coupons/user/`
  },
  collection: {
    list: `${BASE_URL}/collections/user/`,
    add: `${BASE_URL}/collections`,
    remove: `${BASE_URL}/collections`,
    check: `${BASE_URL}/collections/check`
  },
  evaluation: {
    create: `${BASE_URL}/evaluations`,
    user: `${BASE_URL}/evaluations/user/`
  },
  category: {
    list: `${BASE_URL}/categories`,
    tree: `${BASE_URL}/categories/tree`
  },
  file: {
    upload: `${BASE_URL}/files/upload`
  }
};

export const STORAGE_KEYS = {
  USER_TOKEN: 'skillon_user_token',
  USER_INFO: 'skillon_user_info',
  LOGIN_STATE: 'skillon_login_state',
  PENDING_ROUTE: 'skillon_pending_route'
};

export const ORDER_STATUS_MAP: Record<number, string> = {
  0: '待支付',
  1: '已支付',
  2: '待接单',
  3: '待服务',
  4: '服务中',
  5: '待确认',
  6: '已完成',
  7: '售后中',
  8: '已退款',
  9: '已取消'
};

export const ORDER_STATUS_COLOR: Record<number, string> = {
  0: '#ff7d00',
  1: '#13b98e',
  2: '#1677ff',
  3: '#1677ff',
  4: '#e6a23c',
  5: '#ff7d00',
  6: '#52c41a',
  7: '#f56c6c',
  8: '#909399',
  9: '#999999'
};

export const SKILL_EXCHANGE_STATUS_MAP: Record<number, string> = {
  0: '待审核',
  1: '进行中',
  2: '已完成',
  3: '已取消'
};

export const SKILL_APPLY_STATUS_MAP: Record<number, string> = {
  0: '待处理',
  1: '已接受',
  2: '已拒绝'
};
