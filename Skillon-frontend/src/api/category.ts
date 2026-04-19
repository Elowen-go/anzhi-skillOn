import request from './request'

export interface Category {
  id: number
  name: string
  parentId?: number
  level?: number
  sort?: number
  children?: Category[]
}

export const categoryApi = {
  /**
   * 获取所有分类
   */
  getAllCategories: async (name?: string) => {
    return request.get('/categories', { params: { name } })
  },

  /**
   * 获取树形结构分类
   */
  getCategoryTree: async () => {
    return request.get('/categories/tree')
  },

  /**
   * 获取分类详情
   */
  getCategoryById: async (id: number) => {
    return request.get(`/categories/${id}`)
  },

  /**
   * 创建分类
   */
  createCategory: async (category: Omit<Category, 'id'>) => {
    return request.post('/categories', category)
  },

  /**
   * 更新分类
   */
  updateCategory: async (id: number, category: Partial<Category>) => {
    return request.put(`/categories/${id}`, category)
  },

  /**
   * 删除分类
   */
  deleteCategory: async (id: number) => {
    return request.delete(`/categories/${id}`)
  }
}
