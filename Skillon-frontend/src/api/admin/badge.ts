
import request from '../request'

interface BadgeForm {
  id?: number | null
  name: string
  description: string
  iconActive: string
  iconInactive: string
  conditionType: string
  conditionValue: number
  sort: number
  isActive: number
}

/**
 * 获取所有徽章
 */
export function getAllBadges() {
  return request({
    url: '/api/badge/admin/all',
    method: 'get'
  })
}

/**
 * 创建徽章
 */
export function createBadge(data: BadgeForm) {
  return request({
    url: '/api/badge/admin/create',
    method: 'post',
    data
  })
}

/**
 * 更新徽章
 */
export function updateBadge(data: BadgeForm) {
  return request({
    url: '/api/badge/admin/update',
    method: 'put',
    data
  })
}

/**
 * 删除徽章
 */
export function deleteBadge(badgeId: number) {
  return request({
    url: `/api/badge/admin/delete/${badgeId}`,
    method: 'delete'
  })
}

/**
 * 手动给用户发放徽章
 */
export function awardBadgeToUser(userId: number, badgeId: number) {
  return request({
    url: '/api/badge/admin/award',
    method: 'post',
    params: {
      userId,
      badgeId
    }
  })
}
