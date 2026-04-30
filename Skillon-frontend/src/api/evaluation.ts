import request from './request'

export const evaluationApi = {
  // 创建评价
  createEvaluation: async (data: {
    orderId: string
    userId: string
    serviceId: string
    rating: number
    content: string
    images?: string
  }) => {
    return request.post('/api/evaluations', data)
  },

  // 获取商家的评价列表
  getMerchantEvaluations: async (merchantId: string) => {
    return request.get(`/api/evaluations/merchant/${merchantId}`)
  },

  // 获取服务的评价列表
  getServiceEvaluations: async (serviceId: string, page: number = 1, size: number = 10) => {
    return request.get(`/api/evaluations/service/${serviceId}`, { params: { page, size } })
  },

  // 回复评价
  replyToEvaluation: async (evaluationId: string, reply: string) => {
    return request.put(`/api/evaluations/reply/${evaluationId}`, { reply })
  },

  // 获取商家的平均评分
  getMerchantAverageRating: async (merchantId: string) => {
    return request.get(`/api/evaluations/merchant/${merchantId}/average-rating`)
  },

  // 获取评价趋势
  getEvaluationTrend: async (merchantId: string, period: string) => {
    return request.get(`/api/evaluations/merchant/${merchantId}/trend`, { params: { period } })
  },

  // 获取服务评价对比
  getServiceEvaluationComparison: async (merchantId: string) => {
    return request.get(`/api/evaluations/merchant/${merchantId}/service-comparison`)
  },

  // 获取评价关键词
  getEvaluationKeywords: async (merchantId: string, limit: number) => {
    return request.get(`/api/evaluations/merchant/${merchantId}/keywords`, { params: { limit } })
  },

  // 获取用户的评价列表（包含订单评价和技能交换评价）
  getUserEvaluations: async (userId: string) => {
    return request.get(`/api/evaluations/user/${userId}`)
  },

  // 获取所有评价列表（管理员使用）
  getAllEvaluations: async (page: number = 1, size: number = 10, rating?: number) => {
    const params: any = { page, size }
    if (rating !== undefined) {
      params.rating = rating
    }
    return request.get('/api/evaluations/all', { params })
  },

  // 删除评价（管理员使用）
  deleteEvaluation: async (id: string) => {
    return request.delete(`/api/evaluations/${id}`)
  },

  // 获取服务的评分分布（1-5星各多少个）
  getServiceRatingDistribution: async (serviceId: string) => {
    return request.get(`/api/evaluations/service/${serviceId}/rating-distribution`)
  },

  // 获取商家的评分分布（1-5星各多少个）
  getMerchantRatingDistribution: async (merchantId: string) => {
    return request.get(`/api/evaluations/merchant/${merchantId}/rating-distribution`)
  }
}