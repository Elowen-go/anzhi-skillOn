import request from './request'

export const messageApi = {
  // 发送消息
  sendMessage: async (message: {
    senderId: string
    receiverId: string
    content: string
    type: number
  }) => {
    return request.post('/api/messages', message)
  },
  
  // 获取接收者的消息列表
  getMessagesByReceiverId: async (receiverId: string) => {
    return request.get(`/api/messages/receiver/${receiverId}`)
  },
  
  // 获取接收者的未读消息列表
  getUnreadMessages: async (receiverId: string) => {
    return request.get(`/api/messages/unread/${receiverId}`)
  },
  
  // 标记消息为已读
  markAsRead: async (messageId: string) => {
    return request.put(`/api/messages/read/${messageId}`)
  },
  
  // 标记接收者所有消息为已读
  markAllAsRead: async (receiverId: string) => {
    return request.put(`/api/messages/read-all/${receiverId}`)
  },
  
  // 获取消息详情
  getMessageById: async (messageId: string) => {
    return request.get(`/api/messages/${messageId}`)
  },
  
  // 删除消息
  deleteMessage: async (messageId: string) => {
    return request.delete(`/api/messages/${messageId}`)
  }
}
