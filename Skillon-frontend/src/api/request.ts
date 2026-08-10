import axios from 'axios'
import type { AxiosRequestConfig, AxiosInstance } from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

type RequestMethod = <T = any>(config: AxiosRequestConfig) => Promise<T>

type RequestGetMethod = <T = any>(url: string, config?: AxiosRequestConfig) => Promise<T>

type RequestPostMethod = <T = any>(url: string, data?: any, config?: AxiosRequestConfig) => Promise<T>

type RequestPutMethod = <T = any>(url: string, data?: any, config?: AxiosRequestConfig) => Promise<T>

type RequestDeleteMethod = <T = any>(url: string, config?: AxiosRequestConfig) => Promise<T>

interface CustomAxiosInstance extends Omit<AxiosInstance, 'request' | 'get' | 'post' | 'put' | 'delete'> {
  (config: AxiosRequestConfig): Promise<any>
  request: RequestMethod
  get: RequestGetMethod
  post: RequestPostMethod
  put: RequestPutMethod
  delete: RequestDeleteMethod
}

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 30000 // 默认 30 秒超时
}) as CustomAxiosInstance

let loginPromptVisible = false

const isAuthPage = () => ['/login', '/register'].includes(window.location.pathname)

const promptLogin = () => {
  if (loginPromptVisible || isAuthPage()) {
    return
  }

  loginPromptVisible = true
  void ElMessageBox.confirm(
    '该功能需要登录后使用，登录后即可继续当前操作。',
    '请先登录',
    {
      confirmButtonText: '去登录',
      cancelButtonText: '暂不登录',
      type: 'info',
      customClass: 'skillon-login-dialog'
    }
  )
    .then(() => {
      const redirect = `${window.location.pathname}${window.location.search}${window.location.hash}`
      window.location.href = `/login?redirect=${encodeURIComponent(redirect)}`
    })
    .catch(() => undefined)
    .finally(() => {
      loginPromptVisible = false
    })
}

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    // 如果响应类型是blob，直接返回response.data
    if (response.config.responseType === 'blob') {
      return response.data
    }
    if (response.data.code !== 200) {
      // 处理后端返回的错误
      ElMessage.error(response.data.message || '请求失败')
      return Promise.reject(response.data)
    }
    return response.data
  },
  (error) => {
    // 处理HTTP错误
    if (error.response) {
      switch (error.response.status) {
        case 401:
          // 令牌失效时清理本地登录凭据，再由统一提示引导重新登录
          localStorage.removeItem('token')
          localStorage.removeItem('userId')
          localStorage.removeItem('role')
          if (isAuthPage()) {
            ElMessage.error('登录状态已失效，请重新登录')
          } else {
            promptLogin()
          }
          break
        case 403:
          if (localStorage.getItem('token')) {
            ElMessage.error('当前账号没有权限执行此操作')
          } else {
            promptLogin()
          }
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 500:
          ElMessage.error('服务器内部错误，请稍后重试')
          break
        default:
          ElMessage.error(error.response.data?.message || '请求失败')
      }
    } else if (error.request) {
      // 请求已发出但没有收到响应
      ElMessage.error('网络连接失败，请检查网络')
    } else {
      // 请求配置出错
      ElMessage.error(error.message || '请求失败')
    }
    return Promise.reject(error)
  }
)

export default request
