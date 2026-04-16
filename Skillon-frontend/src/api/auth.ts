import request from './request'

interface LoginRequest {
  username: string
  password: string
}

interface RegisterRequest {
  username: string
  password: string
  email: string
  phone: string
  role: number
}

interface LoginResponse {
  data: {
    code: number
    message: string
    data: {
      token: string
      user: {
        id: string | number
        username: string
        nickname?: string
        email: string
        phone: string
        role: number
        avatar?: string
        // 其他用户信息
      }
    }
  }
  status: number
  statusText: string
  headers: any
  config: any
}

export const authApi = {
  // 登录
  login: async (data: LoginRequest): Promise<LoginResponse> => {
    return request.post<LoginResponse>('/auth/login', data)
  },
  
  // 注册
  register: async (data: RegisterRequest) => {
    return request.post('/auth/register', data)
  }
}