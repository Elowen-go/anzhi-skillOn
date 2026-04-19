import request from './request'

export const chatApi = {
  // 创建聊天会话
  createConversation: async (userId1: string | number, userId2: string | number) => {
    return request.post(`/chat/conversations?userId1=${userId1}&userId2=${userId2}`)
  },
  
  // 获取用户的聊天会话列表
  getConversations: async (userId: string | number) => {
    return request.get(`/chat/conversations/${userId}`)
  },
  
  // 发送消息
  sendMessage: async (message: any) => {
    return request.post('/chat/messages', message)
  },
  
  // 获取聊天消息
  getMessages: async (conversationId: string | number) => {
    return request.get(`/chat/messages/${conversationId}`)
  },
  
  // 标记消息为已读
  markAsRead: async (messageId: string | number) => {
    return request.put(`/chat/messages/read/${messageId}`)
  },
  
  // 获取未读消息数量
  getUnreadCount: async (conversationId: string | number, userId: string | number) => {
    return request.get(`/chat/messages/unread/${conversationId}/${userId}`)
  },
  
  // 获取总未读消息数量
  getTotalUnreadCount: async (userId: string | number) => {
    return request.get(`/chat/messages/unread/total/${userId}`)
  },
  
  // 上传图片
  uploadImage: async (file: any) => {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/api/files/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }
}