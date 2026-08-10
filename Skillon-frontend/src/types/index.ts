// 订单类型
export type Id = string | number

export interface Order {
  id: Id;
  orderNo: string;
  userId: Id;
  merchantId: Id;
  serviceId: Id;
  serviceName: string;
  price: number;
  originalPrice?: number;
  discountAmount?: number;
  userCouponId?: Id;
  status: number;
  paymentMethod?: number;
  paymentTime?: string;
  serviceTime?: string;
  applyCompleteTime?: string;
  isEvaluated?: boolean;
  serviceMethod?: number;
  serviceAddress?: string;
  contactName?: string;
  contactPhone?: string;
  remark?: string;
  refundReason?: string;
  createTime: string;
  updateTime: string;
}

// 服务类型
export interface Service {
  id: Id;
  merchantId: Id;
  title: string;
  categoryId: Id;
  tags: string;
  price: number;
  duration: number;
  description: string;
  coverImage: string;
  detailImages: string;
  status: number;
  viewCount: number;
  orderCount: number;
  rating: number;
  stock?: number;
  isLimited?: boolean;
  createTime: string;
  updateTime: string;
}

// 商家类型
export interface Merchant {
  id: Id;
  userId: Id;
  merchantName: string;
  contactName: string;
  contactPhone: string;
  contactEmail: string;
  businessLicense: string;
  description: string;
  status: number;
  businessHours?: string;
  announcement?: string;
  address?: string;
  logo?: string;
  createTime: string;
  updateTime: string;
}

// 用户类型
export interface User {
  id: Id;
  username: string;
  email: string;
  phone: string;
  avatar: string;
  nickname: string;
  bio: string;
  city: string;
  role: number;
  status: number;
  creditScore: number;
  exchangeCount: number;
  rating: number;
  createTime: string;
  updateTime: string;
}

// 技能交换类型
export interface SkillExchange {
  id: Id;
  userId: Id;
  title: string;
  iCan: string;
  iWant: string;
  categoryId: Id;
  tags: string;
  city: string;
  description: string;
  learnType: number;
  status: number;
  viewCount: number;
  applyCount: number;
  completedTime?: string;
  evaluationStatus: number;
  initiatorCompleted: boolean;
  applicantCompleted: boolean;
  initiatorEvaluated: boolean;
  applicantEvaluated: boolean;
  createTime: string;
  updateTime: string;
}

// 评价类型
export interface Evaluation {
  id: Id;
  orderId: Id;
  userId: Id;
  serviceId: Id;
  rating: number;
  content: string;
  images: string;
  merchantReply?: string;
  replyTime?: string;
  createTime: string;
}

// 技能交换评价类型
export interface SkillExchangeEvaluation {
  id: Id;
  skillExchangeId: Id;
  evaluatorId: Id;
  evaluateeId: Id;
  rating: number;
  comment: string;
  createTime: string;
}

// 提现申请类型
export interface WithdrawalApply {
  id: Id;
  merchantId: Id;
  amount: number;
  status: number; // 0-待处理，1-处理中，2-已完成，3-已拒绝
  bankName: string;
  bankAccount: string;
  accountName: string;
  remark?: string;
  processingNotes?: string;
  createTime: string;
  updateTime: string;
}

// 提现账户类型
export interface WithdrawalAccount {
  id: Id;
  merchantId: Id;
  accountType?: number;
  accountName: string;
  accountNumber: string;
  bankName: string;
  isDefault?: boolean;
  status?: number;
  createTime?: string;
  updateTime?: string;
}

// 财务统计类型
export interface FinanceStats {
  totalIncome?: number;
  totalWithdrawal?: number;
  totalRefund?: number;
  netIncome?: number;
  balance?: number;
  frozenAmount?: number;
  incomeTrend?: Array<{ time: string; income: number }>;
}
