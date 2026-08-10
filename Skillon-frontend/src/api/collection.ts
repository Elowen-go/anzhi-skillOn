import request from './request'

export const collectionApi = {
  // 添加收藏
  addCollection: async (userId: string | number, serviceId: string | number) => {
    return request.post('/collections', null, { params: { userId, serviceId } })
  },
  
  // 删除收藏
  removeCollection: async (userId: number | string, serviceId: string | number) => {
    return request.delete('/collections', { params: { userId, serviceId } })
  },
  
  // 检查是否收藏
  checkCollection: async (userId: number | string, serviceId: string | number) => {
    return request.get('/collections/check', { params: { userId, serviceId } })
  },
  
  // 获取用户收藏列表
  getUserCollections: async (userId: number | string) => {
    return request.get(`/collections/user/${userId}`)
  }
}
