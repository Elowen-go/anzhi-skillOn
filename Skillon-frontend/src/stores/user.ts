import { defineStore } from 'pinia'
import { authApi } from '../api/auth'
import { ElMessage } from 'element-plus'

interface User {
  id: number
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
        
        // 打印完整的登录响应，用于调试
        console.log('完整的登录响应:', response)
        
        // 从正确的位置获取用户信息
        const responseBody = response
        console.log('从响应中获取的responseBody:', responseBody)
        
        // 检查响应结构
        if (!responseBody || !responseBody.data) {
          throw new Error('登录响应中没有用户数据')
        }
        
        // 获取实际的用户数据和token
        const userData = (responseBody.data as any).user
        const token = (responseBody.data as any).token
        console.log('用户数据:', userData)
        console.log('token:', token)
        
        if (!userData || !token) {
          throw new Error('登录响应中没有用户数据或token')
        }
        
        // 正确处理用户ID的类型转换
        const userId = userData.id
        const parsedUserId = typeof userId === 'string' ? parseInt(userId) : userId
        console.log('用户ID:', parsedUserId)
        
        // 确保role不为null，默认为0（普通用户）
        const userRole = userData.role !== undefined ? userData.role : 0
        console.log('用户角色:', userRole)
        
        this.user = {
          id: parsedUserId,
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
        localStorage.setItem('userId', parsedUserId?.toString() || '')
        localStorage.setItem('username', userData.username || '')
        localStorage.setItem('nickname', userData.nickname || '')
        localStorage.setItem('email', userData.email || '')
        localStorage.setItem('phone', userData.phone || '')
        localStorage.setItem('role', userRole?.toString() || '0')
        localStorage.setItem('avatar', userData.avatar || '')
        
        // 打印登录后用户状态，用于调试
        console.log('登录后用户状态:', {
          isLoggedIn: this.isLoggedIn,
          userId: this.user?.id,
          username: this.user?.username,
          role: this.user?.role
        })
        
        return response
      } catch (error) {
        console.error('登录错误:', error)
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
      const token = localStorage.getItem('token')
      const userId = localStorage.getItem('userId')
      const username = localStorage.getItem('username')
      const email = localStorage.getItem('email')
      const phone = localStorage.getItem('phone')
      const role = localStorage.getItem('role')
      const avatar = localStorage.getItem('avatar')
      
      // 打印localStorage数据，用于调试
      console.log('localStorage数据:', {
        token,
        userId,
        username,
        email,
        phone,
        role,
        avatar
      })
      
      if (token && userId) {
        const parsedUserId = parseInt(userId)
        const parsedRole = parseInt(role || '1')
        const nickname = localStorage.getItem('nickname')
        
        if (!isNaN(parsedUserId) && !isNaN(parsedRole)) {
          this.token = token
          this.user = {
            id: parsedUserId,
            username: username || '',
            nickname: nickname || undefined,
            email: email || '',
            phone: phone || '',
            role: parsedRole,
            avatar: avatar || undefined
          }
          this.isLoggedIn = true
          
          // 打印恢复后的用户状态，用于调试
          console.log('恢复后的用户状态:', {
            isLoggedIn: this.isLoggedIn,
            userId: this.user?.id,
            username: this.user?.username,
            nickname: this.user?.nickname,
            avatar: this.user?.avatar
          })
        }
      } else {
        // 打印未恢复用户状态的原因，用于调试
        console.log('未恢复用户状态的原因:', {
          token: !!token,
          userId: !!userId
        })
      }
    }
  }
})