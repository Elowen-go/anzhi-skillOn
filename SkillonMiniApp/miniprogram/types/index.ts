export interface User {
  id: string;
  username: string;
  nickname: string;
  avatar: string;
  phone: string;
  email: string;
  role: number;
  status: number;
  createTime: string;
  updateTime: string;
  bio?: string;
  city?: string;
  creditScore?: number;
  exchangeCount?: number;
  rating?: number;
}

export interface AuthSession {
  token: string;
  user: User;
}

export interface Service {
  id: string | number;
  title: string;
  description: string;
  price: number;
  originalPrice?: number;
  categoryId: number;
  merchantId: string | number;
  merchantName?: string;
  merchantAvatar?: string;
  merchantUserId?: string | number;
  images?: string;
  coverImage?: string;
  detailImages?: string;
  status: number;
  viewCount: number;
  salesCount: number;
  orderCount?: number;
  rating: number;
  isLimited: boolean;
  stock: number;
  createTime: string;
  updateTime: string;
}

export interface SkillExchange {
  id: string | number;
  title: string;
  description: string;
  iCan: string;
  iWant: string;
  provideSkill?: string;
  wantSkill?: string;
  userId: string | number;
  username?: string;
  userAvatar?: string;
  userNickname?: string;
  userDisplayName?: string;
  userInitial?: string;
  city: string;
  status: number;
  viewCount: number;
  createTime: string;
  updateTime: string;
  categoryId?: string | number;
  categoryName?: string;
  tags?: string;
  learnType?: number;
  applyCount?: number;
  coverImage?: string;
}

export interface SkillExchangeApply {
  id: string | number;
  skillExchangeId: string | number;
  applicantId: string | number;
  applyDescription: string;
  status: number;
  createTime: string;
  updateTime: string;
}

export interface SkillExchangeMatch {
  skillExchange: SkillExchange;
  matchScore: number;
  matchReason: string;
  skillMatchReason?: string;
  locationMatchReason?: string;
  categoryMatchReason?: string;
  skillMatch?: boolean;
  locationMatch?: boolean;
  categoryMatch?: boolean;
  sourceSkillExchangeId?: string | number;
  sourceSkillTitle?: string;
  sourceICan?: string;
  sourceIWant?: string;
}

export interface Order {
  id: string | number;
  orderNo: string;
  userId: string | number;
  serviceId: string | number;
  serviceName?: string;
  merchantId: string | number;
  price: number;
  status: number;
  paymentMethod: number;
  paymentTime?: string;
  tradeNo?: string;
  createTime: string;
  updateTime: string;
  serviceTime?: string;
  serviceMethod?: number;
  serviceAddress?: string;
  contactName?: string;
  contactPhone?: string;
  remark?: string;
  userCouponId?: string | number;
  originalPrice?: number;
  discountAmount?: number;
  isEvaluated?: number;
}

  export interface Message {
    id: string | number;
    senderId: string | number;
    receiverId: string | number;
  content: string;
  type: number;
  isRead: number;
  createTime: string;
}

export interface ChatMessage {
  id: number;
  conversationId: number;
  senderId: number;
  receiverId?: number;
  content: string;
  type: number;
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

export interface CategoryTreeNode {
  id: number;
  name: string;
  parentId: number;
  level: number;
  sort: number;
  children: CategoryTreeNode[];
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
  records: T[];
  total: number;
  page: number;
  size: number;
}
