
import request from './request'

export const badgeApi = {
  getUserBadgeWall: (userId: number | string) => request.get(`/badge/wall/${userId}`),

  getUserObtainedBadges: (userId: number | string) => request.get(`/badge/user/${userId}`),

  checkAndAwardBadges: (userId: number | string) => request.post(`/badge/check/${userId}`)
}
