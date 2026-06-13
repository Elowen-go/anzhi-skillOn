import request from './request'

interface Service {
  id: number
  title: string
  description: string
  price: number
  category: string
  status: string
  merchantId: number
  stock: number
  isLimited: boolean
  createdAt: string
  updatedAt: string
  // 其他服务信息
}

export const serviceApi = {
  // 获取服务列表
  getServices: async (params?: {
    page?: number
    size?: number
    category?: string
    status?: string
    keyword?: string
  }) => {
    return request.get('/service/search', { params })
  },
  
  // 获取商家的服务列表（只返回审核通过的）
  getServicesByMerchantId: async (merchantId: number, params?: {
    keyword?: string
    status?: string
  }) => {
    return request.get(`/service/merchant/${merchantId}`, { params })
  },
  
  // 获取商家的所有服务列表（包括各种状态）
  getAllServicesByMerchantId: async (merchantId: number, params?: {
    keyword?: string
    status?: string
  }) => {
    return request.get(`/service/merchant/${merchantId}/all`, { params })
  },
  
  // 获取所有服务列表（包括各种状态）
  getAllServices: async (params?: {
    keyword?: string
    status?: string | number
  }) => {
    return request.get(`/service/all`, { params })
  },
  
  // 获取服务详情
  getServiceDetail: async (id: string | number) => {
    return request.get(`/service/${id}`)
  },
  
  // 创建服务
  createService: async (data: Partial<Service>) => {
    return request.post('/service', data)
  },
  
  // 更新服务
  updateService: async (id: number, data: Partial<Service>) => {
    return request.put(`/service/${id}`, data)
  },
  
  // 删除服务
  deleteService: async (id: number) => {
    return request.delete(`/service/${id}`)
  },
  
  // 上架/下架服务
  updateServiceStatus: async (id: number, status: string) => {
    return request.put(`/service/status/${id}`, null, { params: { status: status === 'active' ? 1 : 0 } })
  },
  
  // 更新服务库存
  updateServiceStock: async (id: number, stock: number) => {
    return request.put(`/service/stock/${id}`, { stock })
  },
  
  // 批量更新服务状态
  batchUpdateStatus: async (ids: number[], status: number) => {
    return request.put(`/service/batch/status`, ids, { params: { status } })
  },
  
  // 批量删除服务
  batchDelete: async (ids: number[]) => {
    return request.delete(`/service/batch`, { data: ids })
  },
  
  // 根据用户ID获取服务列表
  getServicesByUserId: async (userId: number | string) => {
    return request.get(`/service/user/${userId}`)
  },

  // 审核通过服务
  approveService: async (id: number) => {
    return request.put(`/service/audit/${id}/approve`)
  },

  // 审核拒绝服务
  rejectService: async (id: number, reason: string) => {
    return request.put(`/service/audit/${id}/reject`, null, { params: { reason } })
  },
  
  // 获取热门服务TOP N
  getHotServices: async (params?: { topN?: number }) => {
    return request.get('/service/hot', { params })
  }
}