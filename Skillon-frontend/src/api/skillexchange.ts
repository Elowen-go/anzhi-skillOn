import request from './request'
import type { Id } from '../types'

interface SkillExchange {
  id: Id
  title: string
  iCan: string
  iWant: string
  categoryId: Id
  city: string
  learnType: string
  description: string
  tags: string
  userId: Id
  status: number
  viewCount: number
  applyCount: number
  coverImage?: string
  createTime: string
  updateTime: string
  // 其他技能交换信息
}

export const skillExchangeApi = {
  // 获取技能交换列表
  getSkillExchanges: async (params?: {
    page?: number
    size?: number
    keyword?: string
    categoryId?: Id
    city?: string
  }) => {
    return request.get('/skill-exchange/search', { params })
  },
  
  // 获取技能交换详情
  getSkillExchangeDetail: async (id: Id) => {
    return request.get(`/skill-exchange/${id}`)
  },
  
  // 创建技能交换
  createSkillExchange: async (data: Partial<SkillExchange>) => {
    return request.post('/skill-exchange', data)
  },
  
  // 更新技能交换
  updateSkillExchange: async (id: Id, data: Partial<SkillExchange>) => {
    return request.put(`/skill-exchange/${id}`, data)
  },
  
  // 删除技能交换
  deleteSkillExchange: async (id: Id) => {
    return request.delete(`/skill-exchange/${id}`)
  },
  
  // 申请技能交换
  applySkillExchange: async (id: Id, applyDescription: string = '') => {
    // 从localStorage获取用户ID，实际项目中应该从用户信息中获取
    const userId = localStorage.getItem('userId')
    if (!userId) {
      throw new Error('用户未登录')
    }
    return request.post(`/skill-exchange/apply/${id}?applicantId=${userId}&applyDescription=${encodeURIComponent(applyDescription)}`)
  },
  
  // 撤回技能交换申请
  withdrawApplication: async (applicationId: Id) => {
    return request.post(`/skill-exchange/application/withdraw/${applicationId}`)
  },
  
  // 获取技能交换申请列表
  getSkillExchangeApplications: async (skillExchangeId: Id) => {
    return request.get(`/skill-exchange/applications/${skillExchangeId}`)
  },
  
  // 接受申请
  acceptApplication: async (applicationId: Id) => {
    return request.post(`/skill-exchange/application/accept/${applicationId}`)
  },
  
  // 拒绝申请
  rejectApplication: async (applicationId: Id) => {
    return request.post(`/skill-exchange/application/reject/${applicationId}`)
  },
  
  // 根据用户ID获取技能交换列表
  getSkillExchangesByUserId: async (userId: Id) => {
    return request.get(`/skill-exchange/user/${userId}`)
  },
  
  // 获取用户作为申请者提交的技能交换申请
  getMyApplications: async (applicantId: Id) => {
    return request.get(`/skill-exchange/my-applications/${applicantId}`)
  },
  
  // 技能匹配
  matchSkillExchanges: async (userId: Id, userSkills: string = '', userCity: string = '') => {
    return request.get(`/skill-exchange/match?userId=${userId}&userSkills=${encodeURIComponent(userSkills)}&userCity=${encodeURIComponent(userCity)}`)
  },
  
  // 完成技能交换
  completeSkillExchange: async (skillExchangeId: Id) => {
    // 从localStorage获取用户ID，实际项目中应该从用户信息中获取
    const userId = localStorage.getItem('userId')
    if (!userId) {
      throw new Error('用户未登录')
    }
    return request.post(`/skill-exchange/complete/${skillExchangeId}?userId=${userId}`)
  },
  
  // 评价技能交换
  evaluateSkillExchange: async (skillExchangeId: Id, evaluatorId: Id, evaluateeId: Id, rating: number, comment: string = '') => {
    return request.post(`/skill-exchange/evaluate/${skillExchangeId}?evaluatorId=${evaluatorId}&evaluateeId=${evaluateeId}&rating=${rating}&comment=${encodeURIComponent(comment)}`)
  },
  
  // 检查是否已评价
  hasEvaluated: async (skillExchangeId: Id, userId: Id) => {
    return request.get(`/skill-exchange/has-evaluated/${skillExchangeId}?userId=${userId}`)
  },

  // ====================== 管理员接口 ======================

  /**
   * 管理员获取所有技能交换
   * @param params 参数
   * @returns 技能交换列表
   */
  adminGetAllSkillExchanges: async (params?: {
    keyword?: string
    status?: number
    page?: number
    size?: number
  }) => {
    return request.get('/skill-exchange/admin/all', { params })
  },

  /**
   * 管理员获取所有申请
   * @param params 参数
   * @returns 申请列表
   */
  adminGetAllApplications: async (params?: {
    keyword?: string
    status?: number
    page?: number
    size?: number
  }) => {
    return request.get('/skill-exchange/admin/applications', { params })
  },

  /**
   * 管理员删除技能交换
   * @param skillExchangeId 技能交换ID
   * @returns 是否成功
   */
  adminDeleteSkillExchange: async (skillExchangeId: Id) => {
    return request.delete(`/skill-exchange/admin/${skillExchangeId}`)
  },

  /**
   * 管理员更新技能交换状态
   * @param skillExchangeId 技能交换ID
   * @param status 状态
   * @returns 是否成功
   */
  adminUpdateSkillExchangeStatus: async (skillExchangeId: Id, status: number) => {
    return request.put(`/skill-exchange/admin/${skillExchangeId}/status?status=${status}`)
  },

  /**
   * 管理员接受申请
   * @param applicationId 申请ID
   * @returns 是否成功
   */
  adminAcceptApplication: async (applicationId: Id) => {
    return request.put(`/skill-exchange/admin/application/${applicationId}/accept`)
  },

  /**
   * 管理员拒绝申请
   * @param applicationId 申请ID
   * @returns 是否成功
   */
  adminRejectApplication: async (applicationId: Id) => {
    return request.put(`/skill-exchange/admin/application/${applicationId}/reject`)
  },
  
  // 获取热门技能交换TOP N
  getHotSkillExchanges: async (params?: { topN?: number }) => {
    return request.get('/skill-exchange/hot', { params })
  }
}
