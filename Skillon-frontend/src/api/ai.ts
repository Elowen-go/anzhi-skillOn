import request from './request'

export interface GenerateDescriptionParams {
  canProvide: string
  wantLearn: string
  categoryId?: number
  city?: string
  learnType?: number
  style?: 'concise' | 'detailed' | 'professional'
}

export interface GenerateDescriptionResult {
  description: string
}

export interface AIChatMessageVO {
  role: 'user' | 'assistant'
  content: string
  createTime: string
}

export interface AIChatSessionVO {
  sessionId: number
  messages: AIChatMessageVO[]
  createTime: string
}

export interface AIChatSessionParams {
  sessionId?: number
  userId?: string | number
}

export interface AIChatSendParams {
  sessionId: number
  userId?: string | number
  message: string
}

export const aiApi = {
  generateDescription: async (params: GenerateDescriptionParams) => {
    return request.post('/ai/generate-description', params)
  },
  createOrGetSession: async (params: AIChatSessionParams) => {
    return request.post('/ai/chat/session', params)
  },
  sendMessage: async (params: AIChatSendParams) => {
    return request.post('/ai/chat/send', params)
  }
}
