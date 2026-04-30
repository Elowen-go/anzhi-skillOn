
import request from '@/utils/request'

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
export function createBadge(data) {
  return request({
    url: '/api/badge/admin/create',
    method: 'post',
    data
  })
}

/**
 * 更新徽章
 */
export function updateBadge(data) {
  return request({
    url: '/api/badge/admin/update',
    method: 'put',
    data
  })
}

/**
 * 删除徽章
 */
export function deleteBadge(badgeId) {
  return request({
    url: `/api/badge/admin/delete/${badgeId}`,
    method: 'delete'
  })
}

/**
 * 手动给用户发放徽章
 */
export function awardBadgeToUser(userId, badgeId) {
  return request({
    url: '/api/badge/admin/award',
    method: 'post',
    params: {
      userId,
      badgeId
    }
  })
}
