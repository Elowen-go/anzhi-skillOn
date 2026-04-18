import request from './request'

export const statisticsApi = {
  /**
   * 获取基础统计数据
   */
  getBasicStats() {
    return request.get('/statistics/basic')
  },

  /**
   * 获取技能交换统计
   */
  getSkillExchangeStats() {
    return request.get('/statistics/skill-exchange')
  },

  /**
   * 获取订单趋势
   * @param days 天数
   */
  getOrderTrend(days: number = 7) {
    return request.get(`/statistics/order-trend?days=${days}`)
  },

  /**
   * 获取收入趋势
   * @param days 天数
   */
  getRevenueTrend(days: number = 7) {
    return request.get(`/statistics/revenue-trend?days=${days}`)
  },

  /**
   * 获取技能交换状态分布
   */
  getSkillExchangeStatusDistribution() {
    return request.get('/statistics/skill-exchange-status')
  },

  /**
   * 获取热门城市
   * @param limit 限制数量
   */
  getTopCities(limit: number = 10) {
    return request.get(`/statistics/top-cities?limit=${limit}`)
  }
}
