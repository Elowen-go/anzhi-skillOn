import request from './request'

export interface Message {
  id: string | number
  senderId: string | number
  senderName?: string
  senderAvatar?: string
  receiverId: string | number
  receiverName?: string
  content: string
  type: number
  typeName?: string
  status: number
  createTime: string
}

export interface MessageResponse {
  records: Message[]
  total: number
  size: number
  current: number
  pages: number
}

export const messageApi = {
  // 发送消息
  sendMessage: async (message: {
    senderId: string | number
    receiverId: string | number
    content: string
    type: number
  }) => {
    return request.post('/messages', message)
  },

  // 获取接收者的消息列表（分页）
  getMessagesByReceiverId: async (
    receiverId: string | number,
    page: number = 1,
    size: number = 10,
    type?: number
  ) => {
    const params = new URLSearchParams()
    params.append('page', page.toString())
    params.append('size', size.toString())
    if (type) params.append('type', type.toString())
    return request.get(`/messages/receiver/${receiverId}?${params.toString()}`)
  },

  // 获取接收者的未读消息列表
  getUnreadMessages: async (receiverId: string | number) => {
    return request.get(`/messages/unread/${receiverId}`)
  },

  // 获取未读消息数量
  getUnreadCount: async (receiverId: string | number) => {
    return request.get(`/messages/unread-count/${receiverId}`)
  },

  // 发送系统消息
  sendSystemMessage: async (
    receiverId: string | number,
    content: string,
    type: number = 1
  ) => {
    return request.post(`/messages/system/${receiverId}?content=${encodeURIComponent(content)}&type=${type}`)
  },

  // 标记消息为已读
  markAsRead: async (messageId: string | number) => {
    return request.put(`/messages/read/${messageId}`)
  },

  // 标记接收者所有消息为已读
  markAllAsRead: async (receiverId: string | number) => {
    return request.put(`/messages/read-all/${receiverId}`)
  },

  // 获取消息详情
  getMessageById: async (messageId: string | number) => {
    return request.get(`/messages/${messageId}`)
  },

  // 删除消息
  deleteMessage: async (messageId: string | number, userId: string | number) => {
    return request.delete(`/messages/${messageId}?userId=${userId}`)
  }
}
