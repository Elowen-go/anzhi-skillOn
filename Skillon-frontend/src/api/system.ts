import request from './request'

export const systemApi = {
  getBasicConfig() {
    return request.get('/system/basic')
  },
  getEmailConfig() {
    return request.get('/system/email')
  },
  getPaymentConfig() {
    return request.get('/system/payment')
  },
  updateBasicConfig(data: Record<string, string>) {
    return request.post('/system/basic', data)
  },
  updateEmailConfig(data: Record<string, string>) {
    return request.post('/system/email', data)
  },
  updatePaymentConfig(data: Record<string, string>) {
    return request.post('/system/payment', data)
  },
  getLogs(page: number = 1, size: number = 10) {
    return request.get(`/system/logs?page=${page}&size=${size}`)
  },
  getSystemInfo() {
    return request.get('/system/info')
  }
}
