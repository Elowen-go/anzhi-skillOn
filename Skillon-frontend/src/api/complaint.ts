import request from './request'

// 投诉API
export const complaintApi = {
  // 获取商家的投诉列表
  getMerchantComplaints: (params: {
    merchantId: number
    page?: number
    size?: number
    status?: string
    keyword?: string
  }) => {
    return request({
      url: `/api/complaints/merchant/${params.merchantId}`,
      method: 'get'
    })
  },
  
  // 获取用户提交的投诉列表
  getUserComplaints: (userId: number) => {
    return request({
      url: `/api/complaints/user/${userId}`,
      method: 'get'
    })
  },
  
  // 获取用户接收的投诉列表
  getTargetComplaints: (targetUserId: number) => {
    return request({
      url: `/api/complaints/target/${targetUserId}`,
      method: 'get'
    })
  },
  
  // 获取投诉状态列表
  getComplaintsByStatus: (status: number) => {
    return request({
      url: `/api/complaints/status/${status}`,
      method: 'get'
    })
  },
  
  // 获取投诉详情
  getComplaintById: (id: number) => {
    return request({
      url: `/api/complaints/${id}`,
      method: 'get'
    })
  },
  
  // 提交投诉
  submitComplaint: (data: any) => {
    return request({
      url: '/api/complaints',
      method: 'post',
      data
    })
  },
  
  // 处理投诉
  processComplaint: (id: number, status: number, processingNotes: string) => {
    return request({
      url: `/api/complaints/process/${id}`,
      method: 'put',
      params: {
        status,
        processingNotes
      }
    })
  },
  
  // 删除投诉
  deleteComplaint: (id: number) => {
    return request({
      url: `/api/complaints/${id}`,
      method: 'delete'
    })
  }
}
