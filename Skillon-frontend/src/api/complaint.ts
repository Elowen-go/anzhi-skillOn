import request from './request'
import type { Id } from '../types'

// 投诉API
export const complaintApi = {
  // 获取商家的投诉列表
  getMerchantComplaints: (params: {
    merchantId: Id
    page?: number
    size?: number
    status?: string
    keyword?: string
  }) => {
    return request({
      url: `/complaints/merchant/${params.merchantId}`,
      method: 'get'
    })
  },
  
  // 获取用户提交的投诉列表
  getUserComplaints: (userId: Id) => {
    return request({
      url: `/complaints/user/${userId}`,
      method: 'get'
    })
  },
  
  // 获取用户接收的投诉列表
  getTargetComplaints: (targetUserId: Id) => {
    return request({
      url: `/complaints/target/${targetUserId}`,
      method: 'get'
    })
  },
  
  // 获取投诉状态列表
  getComplaintsByStatus: (status: number) => {
    return request({
      url: `/complaints/status/${status}`,
      method: 'get'
    })
  },
  
  // 获取投诉详情
  getComplaintById: (id: Id) => {
    return request({
      url: `/complaints/${id}`,
      method: 'get'
    })
  },
  
  // 提交投诉
  submitComplaint: (data: any) => {
    return request({
      url: '/complaints',
      method: 'post',
      data
    })
  },
  
  // 处理投诉
  processComplaint: (id: Id, status: number, processingNotes: string) => {
    return request({
      url: `/complaints/process/${id}`,
      method: 'put',
      params: {
        status,
        processingNotes
      }
    })
  },
  
  // 删除投诉
  deleteComplaint: (id: Id) => {
    return request({
      url: `/complaints/${id}`,
      method: 'delete'
    })
  },
  
  // 获取所有投诉列表（管理端）
  getAllComplaints: (params: {
    page?: number
    size?: number
    status?: number
    complaintType?: number
    keyword?: string
  }) => {
    return request({
      url: '/complaints/all',
      method: 'get',
      params
    })
  },
  
  // 获取待处理投诉数量
  getPendingComplaintCount: () => {
    return request({
      url: '/complaints/pending/count',
      method: 'get'
    })
  },
  
  // 按投诉类型获取投诉列表
  getComplaintsByType: (complaintType: number) => {
    return request({
      url: `/complaints/type/${complaintType}`,
      method: 'get'
    })
  }
}
