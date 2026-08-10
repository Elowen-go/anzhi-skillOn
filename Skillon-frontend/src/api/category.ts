import request from './request'
import type { Id } from '../types'

export interface Category {
  id: Id
  name: string
  parentId?: Id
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
  getCategoryById: async (id: Id) => {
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
  updateCategory: async (id: Id, category: Partial<Category>) => {
    return request.put(`/categories/${id}`, category)
  },

  /**
   * 删除分类
   */
  deleteCategory: async (id: Id) => {
    return request.delete(`/categories/${id}`)
  }
}
