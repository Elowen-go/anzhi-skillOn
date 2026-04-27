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

export const aiApi = {
  generateDescription: async (params: GenerateDescriptionParams) => {
    return request.post('/ai/generate-description', params)
  }
}
