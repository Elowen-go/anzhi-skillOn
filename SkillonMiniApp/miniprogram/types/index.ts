export interface User {
  id: number;
  username: string;
  nickname: string;
  avatar: string;
  phone: string;
  email: string;
  role: number;
  status: number;
  createTime: string;
  updateTime: string;
}

export interface Service {
  id: number;
  title: string;
  description: string;
  price: number;
  originalPrice?: number;
  categoryId: number;
  merchantId: number;
  merchantName?: string;
  images: string;
  status: number;
  viewCount: number;
  salesCount: number;
  rating: number;
  isLimited: boolean;
  stock: number;
  createTime: string;
  updateTime: string;
}

export interface SkillExchange {
  id: number;
  title: string;
  description: string;
  provideSkill: string;
  wantSkill: string;
  userId: number;
  username?: string;
  userAvatar?: string;
  userNickname?: string;
  city: string;
  status: number;
  viewCount: number;
  createTime: string;
  updateTime: string;
}

export interface SkillExchangeApply {
  id: number;
  skillExchangeId: number;
  applicantId: number;
  applyDescription: string;
  status: number;
  createTime: string;
  updateTime: string;
}

export interface Order {
  id: number;
  orderNo: string;
  userId: number;
  serviceId: number;
  serviceName?: string;
  merchantId: number;
  price: number;
  status: number;
  paymentMethod: number;
  paymentTime?: string;
  tradeNo?: string;
  createTime: string;
  updateTime: string;
}

export interface Message {
  id: number;
  senderId: number;
  receiverId: number;
  content: string;
  type: number;
  isRead: number;
  createTime: string;
}

export interface ChatMessage {
  id: number;
  conversationId: number;
  senderId: number;
  content: string;
  isRead: number;
  createTime: string;
}

export interface ChatConversation {
  id: number;
  userId1: number;
  userId2: number;
  lastMessage: string;
  unreadCount: number;
  createTime: string;
  updateTime: string;
}

export interface Coupon {
  id: number;
  code: string;
  name: string;
  type: number;
  discount: number;
  minAmount: number;
  merchantId: number;
  totalCount: number;
  usedCount: number;
  status: number;
  startTime: string;
  endTime: string;
  createTime: string;
  updateTime: string;
}

export interface UserCoupon {
  id: number;
  userId: number;
  couponId: number;
  couponCode: string;
  couponName: string;
  discount: number;
  minAmount: number;
  status: number;
  usedTime?: string;
  orderId?: number;
  createTime: string;
}

export interface Evaluation {
  id: number;
  orderId: number;
  serviceId: number;
  userId: number;
  rating: number;
  content: string;
  images: string;
  merchantReply?: string;
  replyTime?: string;
  createTime: string;
}

export interface Category {
  id: number;
  name: string;
  parentId: number;
  icon: string;
  sortOrder: number;
  status: number;
  createTime: string;
  updateTime: string;
}

export interface Collection {
  id: number;
  userId: number;
  serviceId: number;
  createTime: string;
}

export interface ResponseData<T> {
  code: number;
  message: string;
  data: T;
}

export interface PageResult<T> {
  data: T[];
  total: number;
  page: number;
  size: number;
}