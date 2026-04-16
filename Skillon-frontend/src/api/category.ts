import request from './request'

export const categoryApi = {
  // 获取所有分类
  getAllCategories: async () => {
    return request.get('/categories')
  },
  
  // 获取分类详情
  getCategoryById: async (id: number) => {
    return request.get(`/categories/${id}`)
  }
}
