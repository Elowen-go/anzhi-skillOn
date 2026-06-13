import { defineStore } from 'pinia'
import { authApi } from '../api/auth'
import { ElMessage } from 'element-plus'

interface User {
  id: number | string
  username: string
  nickname?: string
  email: string
  phone: string
  role: number
  avatar?: string
}

interface UserState {
  user: User | null
  token: string | null
  isLoggedIn: boolean
}

export const useUserStore = defineStore('user', {
  state: (): UserState => ({
    user: null,
    token: null,
    isLoggedIn: false
  }),
  
  getters: {
    userId: (state) => state.user?.id || null,
    username: (state) => state.user?.username || '',
    userRole: (state) => state.user?.role || 1
  },
  
  actions: {
    async login(username: string, password: string) {
      try {
        const response = await authApi.login({ username, password })
        
        
        // 从正确的位置获取用户信息
        const responseBody = response
        
        // 检查响应结构
        if (!responseBody || !responseBody.data) {
          throw new Error('登录响应中没有用户数据')
        }
        
        // 获取实际的用户数据和token
        const userData = (responseBody.data as any).user
        const token = (responseBody.data as any).token
        
        if (!userData || !token) {
          throw new Error('登录响应中没有用户数据或token')
        }
        
        // 后端已用 @JsonSerialize(using = ToStringSerializer.class) 将 ID 序列化为字符串
        // 直接使用字符串 ID，避免 parseInt 导致大数精度丢失
        const userId = userData.id
        
        // 确保role不为null，默认为0（普通用户）
        const userRole = userData.role !== undefined ? userData.role : 0
        
        this.user = {
          id: userId,
          username: userData.username,
          nickname: userData.nickname,
          email: userData.email,
          phone: userData.phone,
          role: userRole,
          avatar: userData.avatar
        }
        this.token = token
        this.isLoggedIn = true
        
        // 同时存储到localStorage，以便页面刷新后仍然保持登录状态
        localStorage.setItem('token', token)
        localStorage.setItem('userId', String(userId))
        localStorage.setItem('username', userData.username || '')
        localStorage.setItem('nickname', userData.nickname || '')
        localStorage.setItem('email', userData.email || '')
        localStorage.setItem('phone', userData.phone || '')
        localStorage.setItem('role', userRole?.toString() || '0')
        localStorage.setItem('avatar', userData.avatar || '')

        
        return response
      } catch (error) {
        ElMessage.error('登录失败，请检查用户名和密码')
        throw error
      }
    },
    
    logout() {
      this.user = null
      this.token = null
      this.isLoggedIn = false
      
      // 清除localStorage中的用户信息
      localStorage.removeItem('token')
      localStorage.removeItem('userId')
      localStorage.removeItem('username')
      localStorage.removeItem('nickname')
      localStorage.removeItem('email')
      localStorage.removeItem('phone')
      localStorage.removeItem('role')
    },
    
    // 从localStorage恢复用户状态
    restoreState() {
      try {
        const token = localStorage.getItem('token')
        const userId = localStorage.getItem('userId')
        const username = localStorage.getItem('username')
        const email = localStorage.getItem('email')
        const phone = localStorage.getItem('phone')
        const role = localStorage.getItem('role')
        const avatar = localStorage.getItem('avatar')
        const nickname = localStorage.getItem('nickname')
        
        if (token && userId) {
          // 不从 localStorage 恢复时使用 parseInt 转换
          // 直接保留字符串格式，避免大数精度丢失
          this.token = token
          this.user = {
            id: userId,
            username: username || '',
            nickname: nickname || undefined,
            email: email || '',
            phone: phone || '',
            role: parseInt(role || '1'),
            avatar: avatar || undefined
          }
          this.isLoggedIn = true
          console.log('✅ 用户状态已恢复')
        }
      } catch (error) {
        console.error('❌ 恢复用户状态失败:', error)
        // 发生错误时清除可能有问题的localStorage数据
        this.logout()
      }
    }
  }
})
