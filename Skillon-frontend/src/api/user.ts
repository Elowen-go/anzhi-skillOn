import request from './request'
import type { Id } from '../types'

export const userApi = {
  // 根据用户ID获取用户信息
  getUserById: async (userId: Id) => {
    return request.get(`/user/${userId}`)
  },

  // 更新用户个人资料
  updateUserProfile: async (data: any) => {
    return request.put('/user/profile', data)
  },

  // 修改密码
  changePassword: async (oldPassword: string, newPassword: string) => {
    return request.post('/user/change-password', { oldPassword, newPassword })
  },

  // 获取用户总数
  getUserCount: async () => {
    return request.get('/user/count')
  },

  // 获取用户列表（管理端）
  getUserList: async (params: {
    page?: number
    size?: number
    username?: string
    phone?: string
    status?: number
  }) => {
    return request.get('/user/list', { params })
  },

  // 新增用户（管理端）
  addUser: async (data: any) => {
    return request.post('/user', data)
  },

  // 更新用户（管理端）
  updateUser: async (data: any) => {
    return request.put('/user', data)
  },

  // 删除用户（管理端）
  deleteUser: async (id: Id) => {
    return request.delete(`/user/${id}`)
  },

  // 修改用户状态（管理端）
  updateUserStatus: async (id: Id, status: number) => {
    return request.put(`/user/status/${id}/${status}`)
  }
}
