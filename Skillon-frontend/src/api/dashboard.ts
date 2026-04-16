import request from './request'

export const dashboardApi = {
  // 获取店铺关键指标
  getMetrics: async (merchantId: string) => {
    return request.get(`/dashboard/metrics/${merchantId}`)
  },
  
  // 获取销售趋势
  getSalesTrend: async (merchantId: string, period: string = 'day') => {
    return request.get(`/dashboard/sales-trend/${merchantId}`, { params: { period } })
  },
  
  // 获取热门服务
  getTopServices: async (merchantId: string, limit: number = 5) => {
    return request.get(`/dashboard/top-services/${merchantId}`, { params: { limit } })
  }
}
