
import request from './request'

export const badgeApi = {
  getUserBadgeWall: (userId: number) => request.get(`/badge/wall/${userId}`),

  getUserObtainedBadges: (userId: number) => request.get(`/badge/user/${userId}`),

  checkAndAwardBadges: (userId: number) => request.post(`/badge/check/${userId}`)
}
