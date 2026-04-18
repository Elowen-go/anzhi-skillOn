import request from './request'

export const userApi = {
  // 根据用户ID获取用户信息
  getUserById: async (userId: string | number) => {
    return request.get(`/user/${userId}`)
  },
  
  // 更新用户个人资料
  updateUserProfile: async (data: any) => {
    return request.put('/user/profile', data)
  },
  
  // 获取用户总数
  getUserCount: async () => {
    return request.get('/user/count')
  }
}
