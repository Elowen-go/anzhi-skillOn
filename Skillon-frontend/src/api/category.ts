import request from './request'

export const categoryApi = {
  // 获取所有分类
  getAllCategories: async (name?: string) => {
    return request.get('/categories', { params: { name } })
  },
  
  // 获取分类详情
  getCategoryById: async (id: number) => {
    return request.get(`/categories/${id}`)
  },
  
  // 创建分类
  createCategory: async (data: any) => {
    return request.post('/categories', data)
  },
  
  // 更新分类
  updateCategory: async (id: number, data: any) => {
    return request.put(`/categories/${id}`, data)
  },
  
  // 删除分类
  deleteCategory: async (id: number) => {
    return request.delete(`/categories/${id}`)
  }
}
